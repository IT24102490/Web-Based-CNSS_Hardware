package com.example.server.config;

import java.util.Map;
import java.util.Set;
import java.util.Locale;

public final class RoleAccess {
    private RoleAccess() {
    }

    public static final Map<String, Set<String>> MODULES = Map.of(
            "ADMIN", Set.of("Overview", "Customers", "Orders", "Quotations", "Site inspections", "Production", "Materials", "Delivery & installation"),
            "ORDER_MANAGER", Set.of("Overview", "Customers", "Orders"),
            "SITE_INSPECTOR", Set.of("Overview", "Quotations", "Site inspections"),
            "PRODUCTION_STAFF", Set.of("Overview", "Production", "Materials"),
            "DELIVERY_INSTALLATION_STAFF", Set.of("Overview", "Delivery & installation")
    );

    public static String canonicalRole(String role) {
        if (role == null) return "";
        String key = role.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
        return switch (key) {
            case "ADMIN" -> "ADMIN";
            case "ORDERMANAGER" -> "ORDER_MANAGER";
            case "SITEINSPECTOR", "QUOTATIONANDSITEINSPECTOR", "QUOTATIONSITEINSPECTOR", "QUOTATIONANDSITEINSPECTION", "QUOTATIONSITEINSPECTION" -> "SITE_INSPECTOR";
            case "PRODUCTIONSTAFF" -> "PRODUCTION_STAFF";
            case "DELIVERYINSTALLATION", "DELIVERYINSTALLATIONSTAFF" -> "DELIVERY_INSTALLATION_STAFF";
            default -> role;
        };
    }
}
