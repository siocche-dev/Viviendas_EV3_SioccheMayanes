package cl.duoc.viviendas.dao;

import cl.duoc.viviendas.model.Vivienda;
import cl.duoc.viviendas.model.Casa;
import cl.duoc.viviendas.model.Departamento;
import cl.duoc.viviendas.conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.List;
import java.util.ArrayList;

public class ViviendaDAOImpl implements ViviendaDAO {

    // OBTENER TODAS LAS VIVIENDAS
    @Override
    public List<Vivienda> obtenerTodos() throws PersistenciaException {

        List<Vivienda> viviendas = new ArrayList<>();

        String select = "SELECT * FROM vivienda ORDER BY id";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement statement = conn.prepareStatement(select);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("id");
                int tipo = rs.getInt("id_tipo");
                String codigo = rs.getString("codigo");
                double superficie = rs.getDouble("superficie");
                int habitaciones = rs.getInt("habitaciones");

                Vivienda vivienda;

                if (tipo == 1) {

                    vivienda = new Departamento(
                            codigo,
                            superficie,
                            habitaciones,
                            rs.getInt("piso"),
                            rs.getInt("gasto_comun_al_dia") == 1,
                            rs.getInt("estacionamiento") == 1
                    );

                } else if (tipo == 2) {

                    vivienda = new Casa(
                            codigo,
                            superficie,
                            habitaciones,
                            rs.getInt("patio") == 1
                    );

                } else {
                    throw new PersistenciaException(
                            "Error al leer: tipo de vivienda desconocido.");
                }

                vivienda.setId(id);
                viviendas.add(vivienda);
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException(
                    "Error al obtener las viviendas.", e);
        }

        return viviendas;
    }


    // INSERTAR VIVIENDA
    @Override
    public void insertar(Vivienda vivienda) throws PersistenciaException {

        String insert = "INSERT INTO vivienda (id_tipo, codigo, superficie, habitaciones, piso, gasto_comun_al_dia, estacionamiento, patio) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement statement = conn.prepareStatement(insert)) {

            asignarParametros(statement, vivienda);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al insertar la vivienda.", e);
        }
    }


    // ACTUALIZAR VIVIENDA
    @Override
    public void actualizar(Vivienda vivienda) throws PersistenciaException {

        String update = "UPDATE vivienda SET id_tipo = ?, codigo = ?, superficie = ?, habitaciones = ?, piso = ?, gasto_comun_al_dia = ?, estacionamiento = ?, patio = ? WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement statement = conn.prepareStatement(update)) {

            asignarParametros(statement, vivienda);

            statement.setInt(9, vivienda.getId());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al actualizar la vivienda.", e);
        }
    }


    // ELIMINAR VIVIENDA
    @Override
    public void eliminar(int id) throws PersistenciaException {

        String delete = "DELETE FROM vivienda WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement statement = conn.prepareStatement(delete)) {

            statement.setInt(1, id);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Error al eliminar la vivienda.", e);
        }
    }


    // ASIGNAR LOS DATOS DE CASA O DEPARTAMENTO
    private void asignarParametros(PreparedStatement statement,
                                   Vivienda vivienda) throws SQLException {

        statement.setString(2, vivienda.getCodigo());
        statement.setDouble(3, vivienda.getSuperficie());
        statement.setInt(4, vivienda.getHabitaciones());

        if (vivienda.getTipo().equals("Departamento")) {

            Departamento departamento = (Departamento) vivienda;

            statement.setInt(1, 1);
            statement.setInt(5, departamento.getPiso());
            statement.setInt(6, departamento.isGastoComunAlDia() ? 1 : 0);
            statement.setInt(7, departamento.isEstacionamiento() ? 1 : 0);
            statement.setNull(8, Types.NUMERIC);

        } else if (vivienda.getTipo().equals("Casa")) {

            Casa casa = (Casa) vivienda;

            statement.setInt(1, 2);
            statement.setNull(5, Types.NUMERIC);
            statement.setNull(6, Types.NUMERIC);
            statement.setNull(7, Types.NUMERIC);
            statement.setInt(8, casa.isPatio() ? 1 : 0);

        } else {
            throw new SQLException("Tipo de vivienda desconocido.");
        }
    }
}