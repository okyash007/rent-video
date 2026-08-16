package com.rentvideo.model;

public enum Role {
    CUSTOMER,
    ADMIN;

    public static Role fromString(String roleStr) {
        if (roleStr == null || roleStr.trim().isEmpty()) {
            return CUSTOMER;
        }
        try {
            return Role.valueOf(roleStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: '" + roleStr + "'. Allowed roles are CUSTOMER or ADMIN.");
        }
    }
}
