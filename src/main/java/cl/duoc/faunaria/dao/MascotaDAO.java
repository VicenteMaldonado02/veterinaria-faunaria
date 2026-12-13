package cl.duoc.faunaria.dao;

import cl.duoc.faunaria.model.Mascota;

import java.util.List;

public interface MascotaDAO {

    //Guarda mascota
    void insertar (Mascota mascota) throws PersistenciaException;

    //Busca por codigo, devuelve null si no existe
    Mascota buscarPorCodigo(String codigo) throws PersistenciaException;

    //Lista todas las mascotas, las ordenará por código
    List<Mascota> listar() throws PersistenciaException;

    //Actualiza los datos de la mascota (Incluido el estado) el codigo y el tipo NO SE MODIFICAN
    void modificar (Mascota mascota) throws PersistenciaException;

    //Elmina una mascota buscando el codigo
    void eliminar (String codigo) throws PersistenciaException;

    //Cantidad de mascotas registradas de un propietario
    int contarPorPropietario(String rut) throws PersistenciaException;

    //Cantidad de mascotas de un tipo que no están atendidas
    //Contamos "Perro" "Gato "Ave" (para que funcione en Mascota.getTipo())
    int contarActivasPorTipo(String tipo) throws PersistenciaException;

    //Busca el mayor código guardado (null si no hay mascotas) y se usa para el GeneradorCodigo.
    String obtenerUltimoCodigo() throws PersistenciaException;
}
