package cl.duoc.corefitness.dao;

import cl.duoc.corefitness.conexion.ConexionBD;
import cl.duoc.corefitness.model.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioDAOImpl implements SocioDAO {

    @Override
    public boolean insertar(Socio socio) throws SQLException {

        String sql = "INSERT INTO socio (codigo, nombre) VALUES (?, ?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, socio.getCodigo());
            ps.setString(2, socio.getNombre());

            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public List<Socio> listar() throws SQLException {

        List<Socio> socios = new ArrayList<>();

        String sql = "SELECT codigo, nombre FROM socio ORDER BY nombre";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String codigo = rs.getString("codigo");
                String nombre = rs.getString("nombre");

                Socio socio = new Socio(codigo, nombre);
                socios.add(socio);
            }
        }

        return socios;
    }

    @Override
    public Socio buscarPorCodigo(String codigo) throws SQLException {

        String sql = "SELECT codigo, nombre FROM socio WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Socio(
                            rs.getString("codigo"),
                            rs.getString("nombre")
                    );
                }

                return null;
            }
        }
    }

    @Override
    public boolean actualizar(Socio socio) throws SQLException {

        String sql = "UPDATE socio SET nombre = ? WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, socio.getNombre());
            ps.setString(2, socio.getCodigo());

            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {

        String sql = "DELETE FROM socio WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);

            return ps.executeUpdate() == 1;
        }
    }
}