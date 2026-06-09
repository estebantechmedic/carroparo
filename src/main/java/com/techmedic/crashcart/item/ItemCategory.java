package com.techmedic.crashcart.item;

public enum ItemCategory {

    MEDICATION("Medicamento"),
    IV_SOLUTION("Solución Intravenosa"),
    MEDICAL_DEVICE("Dispositivo Médico"),
    BIOMEDICAL_EQUIPMENT("Equipo Biomédico"),
    OTHER("Otro");

    private final String displayName;

    ItemCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
