package com.example.View;

import com.example.View.Customer.customer;
import javafx.application.Application;

public class CustomerLogin extends BaseRoleLogin {
    @Override
    protected String getRoleName() {
        return "Customer";
    }

    @Override
    protected String getRoleIcon() {
        return "👥";
    }

    @Override
    protected String getWelcomeMessage() {
        return "Order 100% pure farm-fresh milk, paneer, ghee, and curd delivered straight to your doorstep.";
    }

    @Override
    protected String getBackgroundFileName() {
        return "customer_bg.jpeg";
    }

    @Override
    protected Application createTargetDashboard() {
        return new customer();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
