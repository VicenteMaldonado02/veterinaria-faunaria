package cl.duoc.faunaria.controller;


 //Casos de uso de los propietarios.
 // Errores: IllegalArgumentException (datos inválidos, los lanza el modelo)
 // y PersistenciaException (problemas con la base de datos).

import cl.duoc.faunaria.dao.PersistenciaException;
import cl.duoc.faunaria.dao.PropietarioDAO;
import cl.duoc.faunaria.model.Propietario;

import java.util.List;

public class PropietarioServicio {

    private final PropietarioDAO propietarioDAO;

    public PropietarioServicio(PropietarioDAO propietarioDAO) {
        this.propietarioDAO = propietarioDAO;
    }

    //Valida datos y lo guarda
    public Propietario registrar(String rut, String nombreCompleto, String telefono) throws PersistenciaException {
        Propietario propietario = new Propietario(rut, nombreCompleto, telefono);
        propietarioDAO.insertar(propietario);
        return propietario;
    }

    //Modifica el nombre y el feléfono. El rut identifica al propietario y no cambia.
    public Propietario modificar(String rut, String nombreCompleto, String telefono) throws PersistenciaException {
        Propietario propietario = propietarioDAO.buscarPorRut(Propietario.normalizarRut(rut));
        if (propietario == null) {
            throw new IllegalArgumentException("No existe un propietario con el RUT " + rut + ".");
        }
        propietario.setNombreCompleto(nombreCompleto);
        propietario.setTelefono(telefono);
        propietarioDAO.modificar(propietario);
        return propietario;
    }

    //Elimina un propietario. Falla si tiene una mascota adherida
    public void eliminar(String rut) throws PersistenciaException {
        propietarioDAO.eliminar(rut);
    }

    public Propietario buscar(String rut) throws PersistenciaException {
        return propietarioDAO.buscarPorRut(rut);
    }

    public List<Propietario> listar() throws PersistenciaException {
        return propietarioDAO.listar();
    }
}
