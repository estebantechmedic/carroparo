package com.techmedic.crashcart.cart;

public enum CartStatus {
    SEALED("Sellado"),
    OPEN("Abierto");

    private final String displayName;

    CartStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
