package cl.duoc.sonrisasur.dao;

import cl.duoc.sonrisasur.exception.PersistenciaException;
import cl.duoc.sonrisasur.exception.ValidacionException;
import cl.duoc.sonrisasur.model.Paciente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Implementación de {@link PacienteDAO} sobre la tabla paciente de MySQL. */
public class PacienteMySQLDAO implements PacienteDAO {

    @Override
    public List<Paciente> obtenerTodos() {
        String sql = """
                SELECT id_paciente, rut, nombre_completo, telefono
                FROM paciente
                ORDER BY nombre_completo
                """;

        List<Paciente> pacientes = new ArrayList<>();

        try (
                Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()
        ) {
            while (resultado.next()) {
                pacientes.add(new Paciente(
                        resultado.getInt("id_paciente"),
                        resultado.getString("rut"),
                        resultado.getString("nombre_completo"),
                        resultado.getString("telefono")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los pacientes desde la base de datos.", e);
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay un paciente con datos inválidos en la base de datos: " + e.getMessage(), e);
        }

        return pacientes;
    }

    @Override
    public void insertar(Paciente paciente) {
        String sql = "INSERT INTO paciente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (
                Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            sentencia.setString(1, paciente.getRut());
            sentencia.setString(2, paciente.getNombreCompleto());
            sentencia.setString(3, paciente.getTelefono());

            if (sentencia.executeUpdate() != 1) {
                throw new PersistenciaException("No se insertó el paciente en la base de datos.");
            }

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    paciente.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible insertar el paciente en la base de datos.", e);
        }
    }
}
