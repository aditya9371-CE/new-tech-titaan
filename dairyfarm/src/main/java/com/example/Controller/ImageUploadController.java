package com.example.Controller;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ImageUploadController {

    private static final long MAX_FILE_BYTES = 10L * 1024L * 1024L; // 10 MB
    private static final long CACHE_TTL_MS = 5L * 60L * 1000L; // 5 minutes
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "webp"
    );

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private static final String DEFAULT_CLOUD_NAME = "bxg4iebl";
    private static final String DEFAULT_UPLOAD_PRESET = "dairy_unsigned";

    private record CacheEntry(UploadResult result, long cachedAtMs) {
        boolean isFresh() {
            return result != null && result.ok() && (System.currentTimeMillis() - cachedAtMs) <= CACHE_TTL_MS;
        }
    }

    private static final Map<String, CacheEntry> UPLOAD_CACHE = new ConcurrentHashMap<>();

    private final String cloudName;
    private final String uploadPreset;

    public record UploadResult(
            boolean ok,
            String secureUrl,
            String publicId,
            String message
    ) {
        public static UploadResult fail(String message) {
            return new UploadResult(false, null, null, message);
        }
    }

    public ImageUploadController() {
        this(
                resolveConfig("CLOUDINARY_CLOUD_NAME", "cloudinary.cloud.name", DEFAULT_CLOUD_NAME),
                resolveConfig("CLOUDINARY_UPLOAD_PRESET", "cloudinary.upload.preset", DEFAULT_UPLOAD_PRESET)
        );
    }

    public ImageUploadController(String cloudName, String uploadPreset) {
        this.cloudName = cloudName == null ? "" : cloudName.trim();
        this.uploadPreset = uploadPreset == null ? "" : uploadPreset.trim();
    }

    public UploadResult uploadProfileAvatar(File file, String uid) {
        String safeUid = sanitizeUid(uid);
        return uploadImage(file, "dairy_farm/profiles/" + safeUid, null, false, true);
    }

    public UploadResult uploadAdminProfileAvatar(File file, String uid) {
        String safeUid = sanitizeUid(uid);
        return uploadImage(file, "dairy_farm/admins/" + safeUid, null, false, true);
    }

    public UploadResult uploadTransportProfileAvatar(File file, String uid) {
        String safeUid = sanitizeUid(uid);
        return uploadImage(file, "dairy_farm/transport/" + safeUid, null, false, true);
    }

    public UploadResult uploadImage(File file, String folder) {
        return uploadImage(file, folder, null, false, false);
    }

    public UploadResult uploadImage(File file, String folder, boolean forceUpload) {
        return uploadImage(file, folder, null, false, forceUpload);
    }

    public UploadResult uploadImage(
            File file,
            String folder,
            String publicId,
            boolean overwrite,
            boolean forceUpload
    ) {
        if (file == null || !file.exists() || !file.isFile()) {
            return UploadResult.fail("Please select a valid image file.");
        }

        long fileSize = file.length();
        if (fileSize == 0 || fileSize > MAX_FILE_BYTES) {
            return UploadResult.fail("Image size must be less than 10 MB.");
        }

        String ext = getExtension(file.getName());
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            return UploadResult.fail("Only JPG, JPEG, PNG, or WEBP files are allowed.");
        }

        if (cloudName.isEmpty() || cloudName.startsWith("YOUR_")
                || uploadPreset.isEmpty() || uploadPreset.startsWith("YOUR_")) {
            return UploadResult.fail("Cloudinary cloud_name or upload_preset is not configured.");
        }

        String cleanFolder = sanitizeFolder(folder);
        String cleanPublicId = sanitizePublicId(publicId);
        String cacheKey = buildCacheKey(file, fileSize, cleanFolder, cleanPublicId);

        if (!forceUpload) {
            CacheEntry cached = UPLOAD_CACHE.get(cacheKey);
            if (cached != null && cached.isFresh()) {
                return cached.result();
            }
        }

        try {
            byte[] fileBytes = Files.readAllBytes(file.toPath());
            String endpoint = "https://api.cloudinary.com/v1_1/" + cloudName + "/image/upload";

            UploadResult result = sendWithRetry(
                    file.getName(), ext, fileBytes, cleanFolder, cleanPublicId, overwrite, endpoint
            );
            if (result.ok()) {
                UPLOAD_CACHE.put(cacheKey, new CacheEntry(result, System.currentTimeMillis()));
            }
            return result;
        } catch (IOException e) {
            return UploadResult.fail("Failed to read image file: " + e.getMessage());
        }
    }

    private UploadResult sendWithRetry(
            String fileName,
            String ext,
            byte[] fileBytes,
            String folder,
            String publicId,
            boolean overwrite,
            String endpoint
    ) {
        int maxAttempts = 2;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                String boundary = "----DairyFarmBoundary" + UUID.randomUUID().toString().replace("-", "");
                byte[] body = buildMultipartBody(
                        fileName, ext, fileBytes, folder, publicId, overwrite, boundary, uploadPreset
                );

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(endpoint))
                        .timeout(Duration.ofSeconds(60))
                        .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                        .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                        .build();

                HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
                int status = response.statusCode();

                if (status >= 500 && attempt < maxAttempts) {
                    continue;
                }

                if (status < 200 || status >= 300) {
                    return UploadResult.fail(
                            "Cloudinary upload failed (HTTP " + status + "): " + response.body()
                    );
                }

                JSONObject json = new JSONObject(response.body());
                String secureUrl = json.optString("secure_url", "");
                String returnedPublicId = json.optString("public_id", "");

                if (secureUrl.isBlank()) {
                    return UploadResult.fail("secure_url was not found in the Cloudinary response.");
                }

                return new UploadResult(true, secureUrl, returnedPublicId, "Uploaded");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return UploadResult.fail("Upload interrupted.");
            } catch (IOException e) {
                if (attempt < maxAttempts) {
                    continue;
                }
                return UploadResult.fail("Network error while uploading: " + e.getMessage());
            } catch (Exception e) {
                return UploadResult.fail("Error while reading response: " + e.getMessage());
            }
        }
        return UploadResult.fail("Upload failed.");
    }

    private static byte[] buildMultipartBody(
            String fileName,
            String ext,
            byte[] fileBytes,
            String folder,
            String publicId,
            boolean overwrite,
            String boundary,
            String uploadPreset
    ) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        String crlf = "\r\n";

        writeFormField(out, boundary, "upload_preset", uploadPreset, crlf);

        if (folder != null && !folder.isBlank()) {
            writeFormField(out, boundary, "folder", folder, crlf);
        }

        if (publicId != null && !publicId.isBlank()) {
            writeFormField(out, boundary, "public_id", publicId, crlf);
            if (overwrite) {
                writeFormField(out, boundary, "overwrite", "true", crlf);
            }
        }

        String mimeType = switch (ext) {
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            default -> "image/jpeg";
        };

        out.write(("--" + boundary + crlf).getBytes(StandardCharsets.UTF_8));
        out.write((
                "Content-Disposition: form-data; name=\"file\"; filename=\"" + sanitizeFileName(fileName) + "\"" + crlf +
                "Content-Type: " + mimeType + crlf + crlf
        ).getBytes(StandardCharsets.UTF_8));
        out.write(fileBytes);
        out.write(crlf.getBytes(StandardCharsets.UTF_8));

        out.write(("--" + boundary + "--" + crlf).getBytes(StandardCharsets.UTF_8));
        return out.toByteArray();
    }

    private static void writeFormField(
            ByteArrayOutputStream out,
            String boundary,
            String name,
            String value,
            String crlf
    ) throws IOException {
        out.write(("--" + boundary + crlf).getBytes(StandardCharsets.UTF_8));
        out.write(("Content-Disposition: form-data; name=\"" + name + "\"" + crlf + crlf).getBytes(StandardCharsets.UTF_8));
        out.write(value.getBytes(StandardCharsets.UTF_8));
        out.write(crlf.getBytes(StandardCharsets.UTF_8));
    }

    private static String sanitizeUid(String uid) {
        return (uid == null || uid.isBlank())
                ? "guest"
                : uid.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private static String buildCacheKey(File file, long size, String folder, String publicId) {
        return file.getAbsolutePath() + "|" + size + "|" + file.lastModified() + "|" + folder + "|" + publicId;
    }

    private static String sanitizeFolder(String folder) {
        if (folder == null || folder.isBlank()) return "";
        return folder.trim()
                .replace("\\", "/")
                .replaceAll("\\.\\.+", "")
                .replaceAll("^/+|/+$", "");
    }

    private static String sanitizePublicId(String publicId) {
        if (publicId == null || publicId.isBlank()) return "";
        return publicId.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private static String getExtension(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) return "";
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static String sanitizeFileName(String name) {
        return name.replaceAll("[\"\\\\r\\n]", "_");
    }

    private static String resolveConfig(String envKey, String propKey, String fallback) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) return envVal.trim();

        String propVal = System.getProperty(propKey);
        if (propVal != null && !propVal.isBlank()) return propVal.trim();

        return fallback;
    }
}