package com.example.config;

import java.util.HashMap;
import java.util.Map;

import com.cloudinary.Cloudinary;

public class CloudinaryConfig {
    private static Cloudinary cloudinary;

    public static Cloudinary getCloudinary() {
        if (cloudinary == null) {
            String cloudName = envOrDefault("CLOUDINARY_CLOUD_NAME", "bxg4iebl");
            String apiKey = envOrDefault("CLOUDINARY_API_KEY", "974516914913121");
            String apiSecret = envOrDefault("CLOUDINARY_API_SECRET", "5Jng8wA739IKOqsl1OKtNRdtw4M");

            Map<String, Object> config = new HashMap<>();
            config.put("cloud_name", cloudName);
            config.put("api_key", apiKey);
            config.put("api_secret", apiSecret);
            config.put("secure", true);

            cloudinary = new Cloudinary(config);
        }
        return cloudinary;
    }

    private static String envOrDefault(String key, String fallback) {
        String val = System.getenv(key);
        return (val != null && !val.isBlank()) ? val.trim() : fallback;
    }
}