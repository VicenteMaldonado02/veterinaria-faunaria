package cl.duoc.faunaria.controller;


import cl.duoc.faunaria.dao.MascotaDAO;
import cl.duoc.faunaria.dao.PersistenciaException;

//Hace la matraca de la generación de los FAU-XXX
public class GeneradorCodigo {

    private static final String PREFIJO = "FAU-";
    private static final int MAXIMO = 9999;

    private final MascotaDAO mascotaDAO;

    public GeneradorCodigo(MascotaDAO mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
    }

    //Lee el mayor código guardado, devuelve el siguiente. Y si no hay nada parte de prefijo-001 (FAU-001)
    public String generarSiguiente() throws PersistenciaException {
        String ultimo = mascotaDAO.obtenerUltimoCodigo();
        int siguiente = (ultimo == null) ? 1 : Integer.parseInt(ultimo.substring(PREFIJO.length())) + 1;
        if (siguiente > MAXIMO) {
            throw new PersistenciaException("Se alcanzó el máximo de códigos disponibles (" + PREFIJO + MAXIMO + ").");
        }
        return String.format("%s%04d", PREFIJO, siguiente);
    }
}
