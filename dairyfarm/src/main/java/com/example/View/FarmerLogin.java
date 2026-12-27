 package com.example.View;

import javafx.application.Application;

public class FarmerLogin extends BaseRoleLogin {
    @Override
    protected String getRoleName() {
        return "Farmer";
    }

    @Override
    protected String getRoleIcon() {
        return "🧑‍🌾";
    }

    @Override
    protected String getWelcomeMessage() {
        return "Manage your daily milk production, fresh dairy products, customer orders, and farm earnings.";
    }

    @Override
    protected String getBackgroundFileName() {
        return "farmer_bg.jpeg";
    }

    @Override
    protected Application createTargetDashboard() {
        return new com.example.View.Farmer.Farmer();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
