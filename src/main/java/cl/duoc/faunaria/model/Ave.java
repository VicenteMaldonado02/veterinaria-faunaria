package cl.duoc.faunaria.model;

import java.util.List;

public class Ave extends Mascota{

    public static final List<String>ESPECIES = List.of("Periquito","Canario","Cacatúa","Agapornis");
    public static final int EnvergaduraMin = 2;
    public static final int EnvergaduraMax = 100;
    public static final int TARIFA = 22000;

    private String especie;
    private int envergadura;

    public Ave(String codigo, String nombre, int edad, double peso, String sexo,
               Propietario propietario, String especie, int envergadura) {
        this(codigo, nombre, edad, peso, sexo, propietario, Estado.REGISTRADA, especie, envergadura);
    }

    public Ave(String codigo, String nombre, int edad, double peso, String sexo,
               Propietario propietario, Estado estado, String especie, int envergadura) {
        super(codigo, nombre, edad, peso, sexo, propietario, estado);
        setEspecie(especie);
        setEnvergadura(envergadura);
    }

    public String getEspecie() {
        return especie;
    }

    public int  getEnvergadura() {
        return envergadura;
    }

    public void setEspecie(String especie) {
        this.especie = validarOpcion(especie, ESPECIES, "especie");
    }

    public void setEnvergadura(int envergadura) {
        if (envergadura < EnvergaduraMin || envergadura > EnvergaduraMax) {
            throw new IllegalArgumentException("La envergadura debe estar entre " + EnvergaduraMin + " e " + EnvergaduraMax + "cm.");
        }
        this.envergadura = envergadura;
    }

    @Override
    public int calculartarifa() {
        return TARIFA;
    }

    @Override
    public String getTipo() {
        return "Ave";
    }

    @Override
    public String GenerarDescripcion() {
        return "Ave de especie " + especie + " con " + envergadura + " cm de envergadura en ala.";
    }
}
