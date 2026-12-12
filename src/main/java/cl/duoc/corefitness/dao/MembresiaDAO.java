package cl.duoc.corefitness.dao;

import cl.duoc.corefitness.model.Membresia;
import java.sql.SQLException;
import java.util.List;

public interface MembresiaDAO {

    boolean insertar(Membresia membresia) throws SQLException;

    List<Membresia> listar() throws SQLException;

    Membresia buscarPorCodigo(String codigo) throws SQLException;

    boolean actualizar(Membresia membresia) throws SQLException;

    boolean eliminar(String codigo) throws SQLException;
}
