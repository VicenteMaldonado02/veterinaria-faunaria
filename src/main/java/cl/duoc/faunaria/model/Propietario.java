package cl.duoc.faunaria.model;

public class Propietario {

    private final String rut;
    private String nombreCompleto;
    private String telefono;

    public Propietario(String rut, String nombreCompleto, String telefono) {
        this.rut = normalizarRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El telefono es obligatorio");
        }
        String limpio = telefono.trim();
        if (!limpio.matches("\\d{9}")) { //Esto es para que se registre que el teléfono si no registra 9 dígitos tire error.
            throw new IllegalArgumentException("El telefono debe contener exactamente 9 dígitos");
        }
        this.telefono = limpio;
    }

    public static String normalizarRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio");
        }
        String limpio = rut.trim().replace(".","").toUpperCase(); //Esto se encarga que ruts del tipo 12345678 y 12.345.678 funcionen a la vez
        if (!limpio.matches("\\d{7,8}-[\\dK]")) { //Esto sirve para que sea del largo específico aceptando variedad de ruts, incluso con K
            throw new IllegalArgumentException("El RUT debe ser del tipo 12345678-5 (Con o sin puntos).");
        }
        String cuerpo = limpio.substring(0, limpio.indexOf("-"));
        char dv = limpio.charAt(limpio.length() - 1);
        if (calcularDigitoVerificador(cuerpo) != dv) {
            throw new IllegalArgumentException("El dígito verificador del RUT no es válido.");
        }
        return limpio;
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor; //Notar la diferencia entre "" y ''
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) return '0';
        if (resto == 10) return 'K';
        return (char) ('0' + resto);
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
