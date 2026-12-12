package cl.duoc.faunaria.dao;

import cl.duoc.faunaria.conexion.ConexionBD;
import cl.duoc.faunaria.model.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class MySqlPropietarioDAO implements PropietarioDAO {

    private static final String SQL_INSERTAR=
            "INSERT INTO propietario" +
                    "(rut,nombre_completo,telefono)" +
                    "VALUES (?,?,?)";

    private static final String SQL_BUSCAR =
            "SELECT rut, nombre_completo, telefono" +
                    "FROM propietario" +
                    "WHERE rut=?";

    private static final String SQL_LISTAR =
            "SELECT rut, nombre_completo, telefono" +
                    "FROM propietario" +
                    "ORDER BY nombre_completo";

    private static final String SQL_MODIFICAR =
            "UPDATE propietario SET nombre_completo = ?, telefono = ? WHERE rut = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM propietario WHERE rut = ?";

    @Override
    public void insertar(Propietario propietario) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, propietario.getRut());
            ps.setString(2, propietario.getNombreCompleto());
            ps.setString(3, propietario.getTelefono());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un propietario con el rut " + propietario.getRut() + ".",e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el propietario: " + e.getMessage(),e);
        }
    }

    @Override
    public Propietario buscarPorRut(String rut) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConexion();
            PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1,rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear (rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar propietario: " + e.getMessage(),e);
        }
    }

    @Override
    public List<Propietario> listar() throws PersistenciaException {
        List<Propietario> propietarios = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConexion();
        PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
        ResultSet resultado = ps.executeQuery()) {
            while (resultado.next()) {
                propietarios.add(mapear(resultado));
            }
            return propietarios;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo listar los propietarios: " + e.getMessage(),e);
        }
    }

    @Override
    public void modificar(Propietario propietario) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConexion();
        PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)) {
            ps.setString(1, propietario.getNombreCompleto());
            ps.setString(2, propietario.getTelefono());
            ps.setString(3,propietario.getRut());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un propietario con el RUT " + propietario.getRut() + ".");
            }
        } catch (SQLException e) {
            throw new  PersistenciaException("No se pudo modificar al propietario: " + e.getMessage(),e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConexion();
        PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1,rut);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un propietario con el RUT " + rut + ".");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("No se puede eliminar: el propietario tiene mascotas registradas.",e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el propietario: " + e.getMessage(),e);
        }
    }

    private Propietario mapear(ResultSet resultado) throws SQLException,PersistenciaException {
        try {
            return new Propietario(
                    resultado.getString("rut"),
                    resultado.getString("nombre_completo"),
                    resultado.getString("telefono"));
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Hay un propietario con datos inválidos en la base de datos: " + e.getMessage(),e);
        }
    }
}
