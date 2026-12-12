package cl.duoc.faunaria.dao;

import cl.duoc.faunaria.model.Propietario;

import java.sql.SQLException;
import java.util.List;

public interface PropietarioDAO {

    void insertar(Propietario propietario) throws PersistenciaException;

    Propietario buscarPorRut(String rut) throws PersistenciaException;

    List<Propietario> listar() throws PersistenciaException;

    void modificar(Propietario propietario) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}
