package cl.duoc.faunaria.model;

import java.util.ArrayList;
import java.util.List;


public abstract class Mascota implements Describible{

    public static final List<String> SEXOS = List.of("Macho","Hembra");
    public static final int EdadMin = 0;
    public static final int EdadMax = 20;
    public static final double pesoMax = 30.0;

    private final String codigo;
    private String nombre;
    private int edad;
    private double peso;
    private String sexo;
    private Estado estado;
    private Propietario propietario;


    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getEdad() {
        return edad;
    }

    public double getPeso() {
        return peso;
    }

    public String getSexo() {
        return sexo;
    }

    public Estado getEstado() {
        return estado;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la mascota no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    public void setEdad(int edad) {
        if (edad < EdadMin || edad > EdadMax) {
            throw new IllegalArgumentException("La edad debe estar entre " + EdadMin + " y " + EdadMax + " años.");
        }
    }

    public void setPeso(double peso) {
        if (peso <= 0 || peso > pesoMax) {
            throw new IllegalArgumentException("El peso debe ser mayor a 0 y hasta " + (int)pesoMax + "Kg.");
        }
        this.peso = peso;
    }

    public void setSexo(String sexo) {
        this.sexo = validarOpcion(sexo, SEXOS, "sexo");
    } // El resumen es sexo

    public void setPropietario(Propietario propietario) {
        if (propietario == null) {
            throw new IllegalArgumentException("La mascota debe tener un propietario");
        }
        this.propietario = propietario;
    }

    protected Mascota(String codigo, String nombre, int edad, double peso, String sexo, Propietario propietario, Estado estado) {
        if (codigo == null || !codigo.matches("FAU-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato FAU-0001");
        }
        this.codigo = codigo;
        setNombre(nombre);
        setEdad(edad);
        setPeso(peso);
        setSexo(sexo);
        setPropietario(propietario);
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo");
        }
        this.estado = estado;
    }

    public abstract int calculartarifa();

    public abstract String getTipo();

    public void avanzarEstado() {
        Estado siguiente = estado.siguiente();
        if (siguiente == null) {
            throw new IllegalArgumentException("La mascota ya está en el estado final (Atendido)");
        }
        estado = siguiente;
    }

    protected static String validarOpcion(String valor, List<String> opciones, String campo) {
        if (valor == null || !opciones.contains(valor)) {
            throw new IllegalArgumentException("Valor inválido para " + campo +  ". Opciones: " + String.join(", ", opciones) + ".");
        }
        return valor;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " ("+ getTipo() + ")";
    }

}
