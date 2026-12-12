package cl.duoc.faunaria.dao;

import cl.duoc.faunaria.conexion.ConexionBD;
import cl.duoc.faunaria.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MySqlMascotaDAO implements MascotaDAO {

    //Busca mascota con su propietario para reconstruir el objeto
    private static final String SQL_SELECT_BASE =
            "SELECT m.codigo, m.nombre, m.edad, m.peso, m.sexo, m.estado, m.tipo, m.rut_propietario, "
                    + "m.raza, m.tamanio, m.color_pelaje, m.entorno, m.especie_ave, m.envergadura, "
                    + "p.nombre_completo, p.telefono "
                    + "FROM mascota m JOIN propietario p ON p.rut = m.rut_propietario";

    private static final String SQL_INSERTAR =
            "INSERT INTO mascota (codigo, nombre, edad, peso, sexo, estado, tipo, rut_propietario, "
                    + "raza, tamanio, color_pelaje, entorno, especie_ave, envergadura) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_BUSCAR = SQL_SELECT_BASE + " WHERE m.codigo = ?";
    private static final String SQL_LISTAR = SQL_SELECT_BASE + " ORDER BY m.codigo";

    private static final String SQL_MODIFICAR =
            "UPDATE mascota SET nombre = ?, edad = ?, peso = ?, sexo = ?, estado = ?, rut_propietario = ?, "
                    + "raza = ?, tamanio = ?, color_pelaje = ?, entorno = ?, especie_ave = ?, envergadura = ? "
                    + "WHERE codigo = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM mascota WHERE codigo = ?";
    private static final String SQL_CONTAR_PROPIETARIO =
            "SELECT COUNT(*) FROM mascota WHERE rut_propietario = ?";
    private static final String SQL_CONTAR_TIPO_ACTIVAS =
            "SELECT COUNT(*) FROM mascota WHERE tipo = ? AND estado <> 'ATENDIDA'";
    private static final String SQL_ULTIMO_CODIGO = "SELECT MAX(codigo) FROM mascota";

    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConexion();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, mascota.getCodigo());
            ps.setString(2, mascota.getNombre());
            ps.setInt(3,mascota.getEdad());
            ps.setDouble(4,mascota.getPeso());
            ps.setString(5,mascota.getSexo());
            ps.setString(6,mascota.getEstado().name());
            ps.setString(7,mascota.getTipo().toUpperCase()); //perro -> PERRO
            ps.setString(8,mascota.getPropietario().getRut());
            asignarEspecificos(ps, mascota, 9);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(
                    "No se pudo guardar: el código ya existe o el propietario no está registrado.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public Mascota buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConexion();
        PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, codigo);
            try (ResultSet resultado = ps.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Mascota> listar() throws PersistenciaException {
        List<Mascota> mascotas = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConexion();
        PreparedStatement ps = conexion.prepareStatement(SQL_LISTAR);
        ResultSet resultado = ps.executeQuery()) {
            while (resultado.next()) {
                mascotas.add(mapear(resultado));
            }
            return mascotas;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo listar la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public void modificar(Mascota mascota) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConexion();
        PreparedStatement ps = conexion.prepareStatement(SQL_MODIFICAR)){
            ps.setString(1, mascota.getNombre());
            ps.setInt(2, mascota.getEdad());
            ps.setDouble(3, mascota.getPeso());
            ps.setString(4,mascota.getSexo());
            ps.setString(5,mascota.getEstado().name());
            ps.setString(6,mascota.getPropietario().getRut());
            asignarEspecificos(ps, mascota, 7);
            ps.setString(13, mascota.getCodigo());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe una mascota con el código " + mascota.getCodigo() + ".");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("No se pudo modificar: el propietario no está registrado. " + e.getMessage(), e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo modificar la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConexion();
        PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe una mascota con el código " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarPorPropietario(String rut) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConexion();
        PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_PROPIETARIO)) {
            ps.setString(1, rut);
            try (ResultSet resultado = ps.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar las mascotas del propietario: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarActivasPorTipo(String tipo) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConexion();
        PreparedStatement ps = conexion.prepareStatement(SQL_CONTAR_TIPO_ACTIVAS)) {
            ps.setString(1,tipo.toUpperCase());
            try (ResultSet resultado = ps.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar las mascotas por tipo: " + e.getMessage(), e);
        }
    }

    @Override
    public String obtenerUltimoCodigo() throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConexion();
        PreparedStatement ps = conexion.prepareStatement(SQL_ULTIMO_CODIGO);
        ResultSet resultado = ps.executeQuery()) {
            resultado.next();
            return resultado.getString(1);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo obtener el último codigo: " + e.getMessage(), e);
        }
    }

    //Métodos nuevos

    private void asignarEspecificos(PreparedStatement ps, Mascota mascota, int inicio) throws SQLException {
        String raza = null;
        String tamanio = null;
        String color = null;
        String entorno = null;
        String especie = null;
        Integer envergadura = null;

        if (mascota instanceof Perro perro) {
            raza = perro.getRaza();
            tamanio = perro.getTamanio();
        } else if (mascota instanceof  Gato gato) {
            color = gato.getColorPelaje();
            entorno = gato.getEntorno();
        } else if (mascota instanceof Ave ave) {
            especie = ave.getEspecie();
            envergadura = ave.getEnvergadura();
        }

        ps.setString(inicio, raza);
        ps.setString(inicio + 1, tamanio);
        ps.setString(inicio +2, color);
        ps.setString(inicio + 3, entorno);
        ps.setString(inicio + 4, especie);
        ps.setObject(inicio + 5, envergadura, Types.INTEGER);
    }

    private Mascota mapear (ResultSet resultado) throws SQLException,PersistenciaException {
        String codigo = resultado.getString("codigo");
        try {
            Propietario propietario = new Propietario(
                    resultado.getString("rut_propietario"),
                    resultado.getString("nombre_completo"),
                    resultado.getString("telefono"));
            String nombre = resultado.getString("nombre");
            int edad = resultado.getInt("edad");
            double peso = resultado.getDouble("peso");
            String sexo = resultado.getString("sexo");
            Estado estado = Estado.valueOf(resultado.getString("estado"));
            String tipo = resultado.getString("tipo");

            switch (tipo) {
                case "PERRO":
                    return new Perro(codigo, nombre, edad, peso, sexo, propietario, estado,
                            resultado.getString("raza"), resultado.getString("tamanio"));
                case "GATO":
                    return new Gato(codigo,nombre,edad,peso,sexo,propietario,estado,
                            resultado.getString("color_pelaje"),resultado.getString("entorno"));
                case "AVE":
                    return new Ave(codigo,nombre,edad,peso,sexo,propietario,estado,
                            resultado.getString("especie_ave"),resultado.getInt("envergadura"));
                default:
                    throw new PersistenciaException("Tipo de mascota desconocido en la base de datos: " + tipo);
            }
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("La mascota " + codigo + " tiene datos inválidos en la base de datos: " + e.getMessage(), e);
        }
    }
}
