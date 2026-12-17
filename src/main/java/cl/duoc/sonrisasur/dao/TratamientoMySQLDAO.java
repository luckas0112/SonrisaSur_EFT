package cl.duoc.sonrisasur.dao;

import cl.duoc.sonrisasur.exception.PersistenciaException;
import cl.duoc.sonrisasur.exception.ValidacionException;
import cl.duoc.sonrisasur.model.Endodoncia;
import cl.duoc.sonrisasur.model.EstadoTratamiento;
import cl.duoc.sonrisasur.model.NivelComplejidad;
import cl.duoc.sonrisasur.model.Ortodoncia;
import cl.duoc.sonrisasur.model.Paciente;
import cl.duoc.sonrisasur.model.TipoAparato;
import cl.duoc.sonrisasur.model.Tratamiento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de {@link TratamientoDAO} sobre MySQL.
 * <p>
 * Tablas utilizadas: tratamiento (datos comunes), ortodoncia y endodoncia
 * (datos propios de cada tipo), más las tablas de apoyo tipo_tratamiento y
 * estado_tratamiento. Todas las sentencias son parametrizadas.
 */
public class TratamientoMySQLDAO implements TratamientoDAO {

    private static final String TIPO_ORTODONCIA = "Ortodoncia";
    private static final String TIPO_ENDODONCIA = "Endodoncia";

    // ----------------------------------------------------------------------
    // READ
    // ----------------------------------------------------------------------

    @Override
    public List<Tratamiento> obtenerTodos() {
        String sql = """
                SELECT t.codigo, t.descripcion, t.pieza_dental, t.duracion_min,
                       tt.nombre AS tipo, e.nombre AS estado,
                       p.id_paciente, p.rut, p.nombre_completo, p.telefono,
                       o.tipo_aparato, o.meses,
                       d.conductos, d.complejidad
                FROM tratamiento t
                JOIN tipo_tratamiento tt ON tt.id_tipo = t.id_tipo
                JOIN estado_tratamiento e ON e.id_estado = t.id_estado
                JOIN paciente p ON p.id_paciente = t.id_paciente
                LEFT JOIN ortodoncia o ON o.codigo = t.codigo
                LEFT JOIN endodoncia d ON d.codigo = t.codigo
                ORDER BY t.codigo
                """;

        List<Tratamiento> tratamientos = new ArrayList<>();

        try (
                Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()
        ) {
            while (resultado.next()) {
                tratamientos.add(mapearFila(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los tratamientos desde la base de datos.", e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay un tratamiento con datos inválidos en la base de datos: " + e.getMessage(), e);
        }

        return tratamientos;
    }

    /** Convierte la fila actual del ResultSet en un Ortodoncia o un Endodoncia. */
    private Tratamiento mapearFila(ResultSet resultado) throws SQLException {
        Paciente paciente = new Paciente(
                resultado.getInt("id_paciente"),
                resultado.getString("rut"),
                resultado.getString("nombre_completo"),
                resultado.getString("telefono")
        );

        String tipo = resultado.getString("tipo");
        Tratamiento tratamiento;

        if (TIPO_ORTODONCIA.equals(tipo)) {
            tratamiento = new Ortodoncia(
                    resultado.getString("codigo"),
                    resultado.getString("descripcion"),
                    resultado.getInt("pieza_dental"),
                    resultado.getInt("duracion_min"),
                    paciente,
                    TipoAparato.desdeCodigo(resultado.getString("tipo_aparato")),
                    resultado.getInt("meses")
            );
        } else {
            tratamiento = new Endodoncia(
                    resultado.getString("codigo"),
                    resultado.getString("descripcion"),
                    resultado.getInt("pieza_dental"),
                    resultado.getInt("duracion_min"),
                    paciente,
                    resultado.getInt("conductos"),
                    NivelComplejidad.desdeCodigo(resultado.getString("complejidad"))
            );
        }

        tratamiento.setEstado(EstadoTratamiento.desdeNombre(resultado.getString("estado")));
        return tratamiento;
    }

    // ----------------------------------------------------------------------
    // CREATE
    // ----------------------------------------------------------------------

    @Override
    public void insertar(Tratamiento tratamiento) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            // Transacción: se guardan los datos comunes y los del tipo, o ninguno.
            conexion.setAutoCommit(false);

            insertarDatosComunes(conexion, tratamiento);

            if (tratamiento instanceof Ortodoncia ortodoncia) {
                insertarOrtodoncia(conexion, ortodoncia);
            } else if (tratamiento instanceof Endodoncia endodoncia) {
                insertarEndodoncia(conexion, endodoncia);
            } else {
                throw new SQLException("Tipo de tratamiento no soportado.");
            }

            conexion.commit();
        } catch (SQLException e) {
            deshacer(conexion);
            throw new PersistenciaException("No fue posible insertar el tratamiento en la base de datos.", e);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    private void insertarDatosComunes(Connection conexion, Tratamiento tratamiento) throws SQLException {
        String sql = """
                INSERT INTO tratamiento
                    (codigo, descripcion, pieza_dental, duracion_min, id_paciente, id_tipo, id_estado)
                VALUES (?, ?, ?, ?, ?,
                    (SELECT id_tipo FROM tipo_tratamiento WHERE nombre = ?),
                    (SELECT id_estado FROM estado_tratamiento WHERE nombre = ?))
                """;

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, tratamiento.getCodigo());
            sentencia.setString(2, tratamiento.getDescripcion());
            sentencia.setInt(3, tratamiento.getPiezaDental());
            sentencia.setInt(4, tratamiento.getDuracionMinutos());
            sentencia.setInt(5, tratamiento.getPaciente().getId());
            sentencia.setString(6, tratamiento.getTipo());
            sentencia.setString(7, tratamiento.getEstado().getNombre());
            exigirUnaFila(sentencia.executeUpdate(), "insertar el tratamiento");
        }
    }

    private void insertarOrtodoncia(Connection conexion, Ortodoncia ortodoncia) throws SQLException {
        String sql = "INSERT INTO ortodoncia (codigo, tipo_aparato, meses) VALUES (?, ?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, ortodoncia.getCodigo());
            sentencia.setString(2, ortodoncia.getTipoAparato().name());
            sentencia.setInt(3, ortodoncia.getMesesTratamiento());
            exigirUnaFila(sentencia.executeUpdate(), "insertar los datos de ortodoncia");
        }
    }

    private void insertarEndodoncia(Connection conexion, Endodoncia endodoncia) throws SQLException {
        String sql = "INSERT INTO endodoncia (codigo, conductos, complejidad) VALUES (?, ?, ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, endodoncia.getCodigo());
            sentencia.setInt(2, endodoncia.getCantidadConductos());
            sentencia.setString(3, endodoncia.getComplejidad().name());
            exigirUnaFila(sentencia.executeUpdate(), "insertar los datos de endodoncia");
        }
    }

    // ----------------------------------------------------------------------
    // UPDATE
    // ----------------------------------------------------------------------

    @Override
    public void actualizar(Tratamiento tratamiento) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion();
            conexion.setAutoCommit(false);

            actualizarDatosComunes(conexion, tratamiento);

            if (tratamiento instanceof Ortodoncia ortodoncia) {
                actualizarOrtodoncia(conexion, ortodoncia);
            } else if (tratamiento instanceof Endodoncia endodoncia) {
                actualizarEndodoncia(conexion, endodoncia);
            } else {
                throw new SQLException("Tipo de tratamiento no soportado.");
            }

            conexion.commit();
        } catch (SQLException e) {
            deshacer(conexion);
            throw new PersistenciaException("No fue posible actualizar el tratamiento en la base de datos.", e);
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

    private void actualizarDatosComunes(Connection conexion, Tratamiento tratamiento) throws SQLException {
        String sql = """
                UPDATE tratamiento
                SET descripcion = ?,
                    pieza_dental = ?,
                    duracion_min = ?,
                    id_estado = (SELECT id_estado FROM estado_tratamiento WHERE nombre = ?)
                WHERE codigo = ?
                """;

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, tratamiento.getDescripcion());
            sentencia.setInt(2, tratamiento.getPiezaDental());
            sentencia.setInt(3, tratamiento.getDuracionMinutos());
            sentencia.setString(4, tratamiento.getEstado().getNombre());
            sentencia.setString(5, tratamiento.getCodigo());
            exigirUnaFila(sentencia.executeUpdate(), "actualizar el tratamiento " + tratamiento.getCodigo());
        }
    }

    private void actualizarOrtodoncia(Connection conexion, Ortodoncia ortodoncia) throws SQLException {
        String sql = "UPDATE ortodoncia SET tipo_aparato = ?, meses = ? WHERE codigo = ?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, ortodoncia.getTipoAparato().name());
            sentencia.setInt(2, ortodoncia.getMesesTratamiento());
            sentencia.setString(3, ortodoncia.getCodigo());
            exigirUnaFila(sentencia.executeUpdate(), "actualizar los datos de ortodoncia");
        }
    }

    private void actualizarEndodoncia(Connection conexion, Endodoncia endodoncia) throws SQLException {
        String sql = "UPDATE endodoncia SET conductos = ?, complejidad = ? WHERE codigo = ?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, endodoncia.getCantidadConductos());
            sentencia.setString(2, endodoncia.getComplejidad().name());
            sentencia.setString(3, endodoncia.getCodigo());
            exigirUnaFila(sentencia.executeUpdate(), "actualizar los datos de endodoncia");
        }
    }

    // ----------------------------------------------------------------------
    // DELETE
    // ----------------------------------------------------------------------

    @Override
    public void eliminar(String codigo) {
        // Las filas de ortodoncia y endodoncia se eliminan solas por ON DELETE CASCADE.
        String sql = "DELETE FROM tratamiento WHERE codigo = ?";

        try (
                Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)
        ) {
            sentencia.setString(1, codigo);
            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No existe un tratamiento con el código " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el tratamiento de la base de datos.", e);
        }
    }

    // ----------------------------------------------------------------------
    // Auxiliares
    // ----------------------------------------------------------------------

    /** Verifica que una operación de escritura haya afectado exactamente una fila. */
    private void exigirUnaFila(int filasAfectadas, String operacion) throws SQLException {
        if (filasAfectadas != 1) {
            throw new SQLException("No fue posible " + operacion + ": filas afectadas = " + filasAfectadas + ".");
        }
    }

    /** Deshace la transacción en curso, si hay conexión. */
    private void deshacer(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback();
            } catch (SQLException e) {
                // Si el rollback falla, el cierre de la conexión descarta los cambios.
            }
        }
    }
}
