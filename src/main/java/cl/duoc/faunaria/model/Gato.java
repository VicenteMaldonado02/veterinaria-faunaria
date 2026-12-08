package cl.duoc.faunaria.model;

import java.util.List;
import java.util.Locale;

public class Gato extends Mascota{

    public static final List<String> COLORES = List.of("Negro","Blanco","Naranja","Gris","Mixto");
    public static final List<String> ENTORNOS = List.of("Interior","Exterior","Mixto");
    public static final int TARIFA = 16000;

    private String colorPelaje;
    private String entorno;

    public Gato(String codigo, String nombre, int edad, double peso, String sexo,
                Propietario propietario, String colorPelaje, String entorno) {
        this(codigo, nombre, edad, peso, sexo, propietario, Estado.REGISTRADA, colorPelaje, entorno);
    }

    public Gato(String codigo, String nombre, int edad, double peso, String sexo,
                Propietario propietario, Estado estado, String colorPelaje, String entorno) {
        super(codigo, nombre, edad, peso, sexo, propietario, estado);
        setColorPelaje(colorPelaje);
        setEntorno(entorno);
    }

    public String getColorPelaje() {
        return colorPelaje;
    }

    public String getEntorno() {
        return entorno;
    }

    public void setColorPelaje(String colorPelaje) {
        this.colorPelaje = validarOpcion(colorPelaje, COLORES, "color de pelaje");
    }

    public void setEntorno(String entorno) {
        this.entorno = validarOpcion(entorno, ENTORNOS, "entorno habitual");
    }

    @Override
    public int calculartarifa() {
        return TARIFA;
    }

    @Override
    public String getTipo() {
        return "Gato";
    }

    @Override
    public String GenerarDescripcion() {
        return "Gato de pelaje " + colorPelaje.toUpperCase() + " que vive en entorno " + entorno.toLowerCase() + ".";
    }
}
