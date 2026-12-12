package cl.duoc.corefitness.dao;

import cl.duoc.corefitness.conexion.ConexionBD;
import cl.duoc.corefitness.model.Actividad;
import cl.duoc.corefitness.model.EstadoMembresia;
import cl.duoc.corefitness.model.FranjaAcceso;
import cl.duoc.corefitness.model.Membresia;
import cl.duoc.corefitness.model.MembresiaClases;
import cl.duoc.corefitness.model.MembresiaSala;
import cl.duoc.corefitness.model.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MembresiaDAOImpl implements MembresiaDAO {

    private static final String CONSULTA =
            "SELECT m.*, s.nombre AS nombre_socio "
                    + "FROM membresia m "
                    + "JOIN socio s ON s.codigo = m.codigo_socio ";

    @Override
    public boolean insertar(Membresia membresia) throws SQLException {

        String sql = "INSERT INTO membresia "
                + "(nombre_plan, codigo_socio, duracion_meses, estado, "
                + "franja_acceso, asesoria_inicial, clases_por_semana, "
                + "actividad, codigo, tipo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            completarDatos(ps, membresia);

            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public List<Membresia> listar() throws SQLException {

        List<Membresia> membresias = new ArrayList<>();
        String sql = CONSULTA + "ORDER BY m.codigo";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                membresias.add(leerMembresia(rs));
            }
        }

        return membresias;
    }

    @Override
    public Membresia buscarPorCodigo(String codigo) throws SQLException {

        String sql = CONSULTA + "WHERE m.codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return leerMembresia(rs);
                }

                return null;
            }
        }
    }

    @Override
    public boolean actualizar(Membresia membresia) throws SQLException {

        String sql = "UPDATE membresia SET "
                + "nombre_plan = ?, codigo_socio = ?, duracion_meses = ?, "
                + "estado = ?, franja_acceso = ?, asesoria_inicial = ?, "
                + "clases_por_semana = ?, actividad = ? "
                + "WHERE codigo = ? AND tipo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            completarDatos(ps, membresia);

            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {

        String sql = "DELETE FROM membresia WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            return ps.executeUpdate() == 1;
        }
    }

    private void completarDatos(PreparedStatement ps,
                                Membresia membresia) throws SQLException {

        ps.setString(1, membresia.getNombrePlan());
        ps.setString(2, membresia.getSocio().getCodigo());
        ps.setInt(3, membresia.getDuracionMeses());
        ps.setString(4, membresia.getEstado().name());

        if (membresia instanceof MembresiaSala sala) {

            ps.setString(5, sala.getFranjaAcceso().name());
            ps.setBoolean(6, sala.isAsesoriaInicial());
            ps.setNull(7, Types.INTEGER);
            ps.setNull(8, Types.VARCHAR);
            ps.setString(10, "SALA");

        } else if (membresia instanceof MembresiaClases clases) {

            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.BOOLEAN);
            ps.setInt(7, clases.getClasesPorSemana());
            ps.setString(8, clases.getActividad().name());
            ps.setString(10, "CLASES");

        } else {
            throw new SQLException("Tipo de membresía no reconocido.");
        }

        ps.setString(9, membresia.getCodigo());
    }

    private Membresia leerMembresia(ResultSet rs) throws SQLException {

        try {
            String codigo = rs.getString("codigo");
            String nombrePlan = rs.getString("nombre_plan");
            int meses = rs.getInt("duracion_meses");

            EstadoMembresia estado = EstadoMembresia.valueOf(
                    rs.getString("estado")
            );

            Socio socio = new Socio(
                    rs.getString("codigo_socio"),
                    rs.getString("nombre_socio")
            );

            String tipo = rs.getString("tipo");

            if ("SALA".equals(tipo)) {

                return new MembresiaSala(
                        codigo,
                        nombrePlan,
                        socio,
                        meses,
                        estado,
                        FranjaAcceso.valueOf(rs.getString("franja_acceso")),
                        rs.getBoolean("asesoria_inicial")
                );
            }

            if ("CLASES".equals(tipo)) {

                return new MembresiaClases(
                        codigo,
                        nombrePlan,
                        socio,
                        meses,
                        estado,
                        rs.getInt("clases_por_semana"),
                        Actividad.valueOf(rs.getString("actividad"))
                );
            }

            throw new SQLException(
                    "Tipo de membresía desconocido: " + tipo
            );

        } catch (IllegalArgumentException e) {
            throw new SQLException(
                    "Hay datos inválidos en una membresía almacenada.", e
            );
        }
    }
}
