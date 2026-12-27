package com.example.View;

import javafx.application.Application;

public class TransportLogin extends BaseRoleLogin {
    @Override
    protected String getRoleName() {
        return "Transport Manager";
    }

    @Override
    protected String getRoleIcon() {
        return "🚚";
    }

    @Override
    protected String getWelcomeMessage() {
        return "Track delivery fleets, optimize dairy supply routes, and ensure fresh on-time dispatches.";
    }

    @Override
    protected String getBackgroundFileName() {
        return "transport_bg.jpeg";
    }

    @Override
    protected Application createTargetDashboard() {
        return new com.example.View.TransportWorkspace.TransportDashboard();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
