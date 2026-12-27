package com.example.View;

import com.example.View.Admin.Admin;
import javafx.application.Application;

public class AdminLogin extends BaseRoleLogin {
    @Override
    protected String getRoleName() {
        return "Admin";
    }

    @Override
    protected String getRoleIcon() {
        return "🛡️";
    }

    @Override
    protected String getWelcomeMessage() {
        return "Oversee all dairy farms, verify accounts, monitor orders, and manage complete platform operations.";
    }

    @Override
    protected String getBackgroundFileName() {
        return "admin_bg.jpeg";
    }

    @Override
    protected Application createTargetDashboard() {
        return new Admin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}