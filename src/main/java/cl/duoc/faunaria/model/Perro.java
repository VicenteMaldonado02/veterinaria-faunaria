package cl.duoc.faunaria.model;

import java.util.List;

public class Perro extends Mascota{

    public static final List<String> RAZAS = List.of("Labrador", "Poodle", "Pastor alemán" , "Shih-Tzu", "Mestizo");
    public static final List<String> TAMANIOS = List.of("Pequeño","Mediano","Grande");
    public static final int TARIFA = 18000;

    private String raza;
    private String tamanio;

    public Perro(String codigo, String nombre, int edad, double peso, String sexo, Propietario propietario, String raza, String tamanio) {
        this(codigo, nombre, edad, peso, sexo, propietario, Estado.REGISTRADA, raza, tamanio);
    }

    public Perro(String codigo, String nombre, int edad, double peso, String sexo, Propietario propietario, Estado estado, String raza, String tamanio) {
        super(codigo, nombre, edad, peso, sexo, propietario, estado);
        setRaza(raza);
        setTamanio(tamanio);
    }

    public String getRaza() {
        return raza;
    }

    public String getTamanio() {
        return tamanio;
    }

    public void setRaza(String raza){
        this.raza = validarOpcion(raza, RAZAS, "raza");
    }

    public void setTamanio(String tamanio){
        this.tamanio = validarOpcion(tamanio, TAMANIOS, "tamanio");
    }


    @Override
    public int calculartarifa() {
        return TARIFA;
    }

    @Override
    public String getTipo() {
        return "Perro";
    }

    @Override
    public String generarDescripcion() {
        return "Perro de raza" + raza + " y tamaño " + tamanio.toLowerCase() + ".";
    }
}
