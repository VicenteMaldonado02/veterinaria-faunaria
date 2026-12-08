package cl.duoc.faunaria.model;

public enum Estado {
    REGISTRADA("Registrada"),
    EN_ATENCION("En atencioN"),
    ATENDIDA("Atendida");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public Estado siguiente() {
        return this == ATENDIDA ? null : values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
