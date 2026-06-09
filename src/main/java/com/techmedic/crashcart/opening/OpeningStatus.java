package com.techmedic.crashcart.opening;

public enum OpeningStatus {
    IN_PROGRESS("En Proceso"),
    COMPLETED("Completado");

    private final String displayName;

    OpeningStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
