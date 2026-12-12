package cl.duoc.corefitness.dao;

import cl.duoc.corefitness.model.Socio;
import java.sql.SQLException;
import java.util.List;

public interface SocioDAO {
    boolean insertar(Socio socio) throws SQLException;

    List<Socio> listar() throws SQLException;

    Socio buscarPorCodigo(String codigo) throws SQLException;

    boolean actualizar(Socio socio) throws SQLException;

    boolean eliminar(String codigo) throws SQLException;
}
