package cl.duoc.faunaria.controller;

import cl.duoc.faunaria.dao.MascotaDAO;
import cl.duoc.faunaria.dao.PersistenciaException;
import cl.duoc.faunaria.model.*;

import java.util.List;
import java.util.Locale;


// llegalArgumentException: datos inválidos (los lanza el modelo).
    // IllegalStateException: una regla del negocio lo impide (R2, R3 o cambio de estado).
    // PersistenciaException: problemas con la base de datos.

public class MascotaServicio {

    private static final int MAX_POR_PROPIETARIO = 3;
    private static final int MAX_POR_TIPO = 10;

    private final MascotaDAO mascotaDAO;
    private final GeneradorCodigo generador;

    public MascotaServicio(MascotaDAO mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
        this.generador = new GeneradorCodigo(mascotaDAO);
    }

    // Registrar (La mascota parte registrada)
    public Mascota registrarPerro(String nombre, int edad, double peso, String sexo, Propietario propietario, String raza, String tamanio)
        throws PersistenciaException {
        String codigo = generador.generarSiguiente();
        Perro perro = new Perro(codigo, nombre, edad, peso, sexo, propietario, raza, tamanio);
        verificarReglas(perro.getPropietario(),perro.getTipo());
        mascotaDAO.insertar(perro);
        return perro;
    }

    public Mascota registrarGato(String nombre, int edad,double peso, String sexo, Propietario propietario, String colorPelaje, String entorno)
        throws PersistenciaException {
        String codigo = generador.generarSiguiente();
        Gato gato = new Gato(codigo, nombre, edad, peso, sexo, propietario, colorPelaje, entorno);
        verificarReglas(gato.getPropietario(), gato.getTipo());
    mascotaDAO.insertar(gato);
    return gato;
    }

    public Mascota registrarAve(String nombre, int edad, double peso, String sexo, Propietario propietario, String especie, int envergadura)
        throws PersistenciaException {
        String codigo = generador.generarSiguiente();
        Ave ave = new Ave(codigo,nombre,edad,peso,sexo,propietario,especie,envergadura);
        verificarReglas(ave.getPropietario(), ave.getTipo());
        mascotaDAO.insertar(ave);
        return ave;
    }

    //  Modificar (el código y el tipo no cambian)

    public Mascota modificarPerro(String codigo, String nombre, int edad, double peso, String sexo, Propietario propietario, String raza, String tamanio)
        throws PersistenciaException {
        Mascota mascota = buscarExistente(codigo);
        if (!(mascota instanceof Perro perro)) {
            throw new IllegalArgumentException("La mascota " + codigo + " no es un perro.");
        }
        aplicarComunes(perro, nombre, edad, peso, sexo, propietario);
        perro.setRaza(raza);
        perro.setTamanio(tamanio);
        mascotaDAO.modificar(perro);
        return perro;
    }

    public Mascota modificarGato(String codigo, String nombre, int edad, double peso, String sexo, Propietario propietario, String colorPelaje,
                                 String entorno)
            throws PersistenciaException {
        Mascota mascota = buscarExistente(codigo);
        if (!(mascota instanceof Gato gato)) {
            throw new IllegalArgumentException("La mascota " + codigo + " no es un gato.");
        }
        aplicarComunes(gato, nombre, edad, peso, sexo, propietario);
        gato.setColorPelaje(colorPelaje);
        gato.setEntorno(entorno);
        mascotaDAO.modificar(gato);
        return gato;
    }

    public Mascota modificarAve(String codigo, String nombre, int edad, double peso, String sexo, Propietario propietario, String especie, int envergadura)
            throws PersistenciaException {
        Mascota mascota = buscarExistente(codigo);
        if (!(mascota instanceof Ave ave)) {
            throw new IllegalArgumentException("La mascota " + codigo + " no es un perro.");
        }
        aplicarComunes(ave, nombre, edad, peso, sexo, propietario);
        ave.setEspecie(especie);
        ave.setEnvergadura(envergadura);
        mascotaDAO.modificar(ave);
        return ave;
    }

    //Pasa la mascota al estado siguiente
    public Mascota avanzarEstado(String codigo) throws PersistenciaException {
        Mascota mascota = buscarExistente(codigo);
        mascota.avanzarEstado();
        mascotaDAO.modificar(mascota);
        return mascota;
    }

    public void eliminar (String codigo) throws PersistenciaException {
        mascotaDAO.eliminar(codigo);
    }

    public Mascota buscar (String codigo) throws PersistenciaException {
        return mascotaDAO.buscarPorCodigo(codigo);
    }

    public List<Mascota> listar() throws PersistenciaException {
        return mascotaDAO.listar();
    }

    //Métodos libres (Como freestyle, no de que tienen libertad)

    private void verificarReglas(Propietario propietario, String tipo) throws PersistenciaException {
        verificarLimitePropietario(propietario);
        if (mascotaDAO.contarActivasPorTipo(tipo) >= MAX_POR_TIPO) {
            throw new IllegalStateException("Ya hay " + MAX_POR_TIPO + " " + tipo.toLowerCase() + "s sin atender. Hay que marcar alguno como atendida antes de" +
                    "registrar más");
        }
    }

    private void verificarLimitePropietario(Propietario propietario) throws PersistenciaException {
        if (mascotaDAO.contarPorPropietario(propietario.getRut()) >= MAX_POR_PROPIETARIO) {
            throw new IllegalStateException("El propietario " + propietario.getNombreCompleto() + " ya tiene " + MAX_POR_PROPIETARIO + " mascotas registradas" +
                    "(máximo permitido)");
        }
    }

    private void aplicarComunes(Mascota mascota, String nombre, int edad, double peso, String sexo, Propietario propietario) throws PersistenciaException {
        mascota.setNombre(nombre);
        mascota.setEdad(edad);
        mascota.setPeso(peso);
        mascota.setSexo(sexo);
        if (propietario == null) {
            throw new IllegalArgumentException("La mascota debe tener un propietario");
        }
        if (!propietario.getRut().equals(mascota.getPropietario().getRut())) {
            verificarLimitePropietario(propietario);
        }
        mascota.setPropietario(propietario);
    }

    private Mascota  buscarExistente(String codigo) throws PersistenciaException {
        Mascota mascota = mascotaDAO.buscarPorCodigo(codigo);
        if (mascota == null) {
            throw new IllegalArgumentException("No existe la mascota con el código " + codigo + ".");
        }
        return mascota;
    }
}
