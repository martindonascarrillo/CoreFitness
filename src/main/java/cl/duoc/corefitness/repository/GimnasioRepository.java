package cl.duoc.corefitness.repository;

import cl.duoc.corefitness.dao.MembresiaDAO;
import cl.duoc.corefitness.dao.SocioDAO;
import cl.duoc.corefitness.model.Membresia;
import cl.duoc.corefitness.model.Socio;

import java.sql.SQLException;
import java.util.List;

public class GimnasioRepository {

    private final SocioDAO socioDAO;
    private final MembresiaDAO membresiaDAO;

    public GimnasioRepository(SocioDAO socioDAO, MembresiaDAO membresiaDAO) {
        this.socioDAO = socioDAO;
        this.membresiaDAO = membresiaDAO;
    }

    public List<Socio> listarSocios() throws SQLException {
        return socioDAO.listar();
    }

    public Socio buscarSocio(String codigo) throws SQLException {
        return socioDAO.buscarPorCodigo(codigo);
    }

    public boolean registrarSocio(Socio socio) throws SQLException {
        return socioDAO.insertar(socio);
    }

    public List<Membresia> listarMembresias() throws SQLException {
        return membresiaDAO.listar();
    }

    public Membresia buscarMembresia(String codigo) throws SQLException {
        return membresiaDAO.buscarPorCodigo(codigo);
    }

    public boolean registrarMembresia(Membresia membresia) throws SQLException {
        return membresiaDAO.insertar(membresia);
    }

    public boolean actualizarMembresia(Membresia membresia) throws SQLException {
        return membresiaDAO.actualizar(membresia);
    }

    public boolean eliminarMembresia(String codigo) throws SQLException {
        return membresiaDAO.eliminar(codigo);
    }
}