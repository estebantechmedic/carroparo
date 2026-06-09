package com.techmedic.crashcart.opening;

public enum OpeningReason {
    CODIGO_AZUL("Se presentó un Código Azul"),
    CODIGO_ROJO("Se presentó un Código Rojo"),
    INCONFORMIDAD_VERIFICACION("Inconformidad con verificación externa"),
    VERIFICACION_MENSUAL("Verificación mensual"),
    SUMINISTRO_INICIAL("Suministro inicial de lo requerido"),
    AUDITORIA("Auditoría"),
    OTRO("Otro");

    private final String displayName;

    OpeningReason(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
