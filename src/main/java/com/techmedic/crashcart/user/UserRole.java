package com.techmedic.crashcart.user;

public enum UserRole {
    ADMIN("Administrador"),
    PHARMACIST("Químico Farmacéutico"),
    NURSE("Enfermero/a"),
    AUDITOR("Auditor");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
