package cl.duoc.corefitness.pruebas;

import cl.duoc.corefitness.dao.SocioDAO;
import cl.duoc.corefitness.dao.SocioDAOImpl;
import cl.duoc.corefitness.model.Socio;

import java.sql.SQLException;
import java.util.List;

public class PruebaSocioDAO {

    public static void main(String[] args) {

        SocioDAO dao = new SocioDAOImpl();

        try {
            String codigo = "SO-99";

            if (dao.buscarPorCodigo(codigo) != null) {
                System.out.println("El código de prueba ya existe.");
                return;
            }

            Socio socio = new Socio(codigo, "Socio de prueba");

            // Insertar
            if (!dao.insertar(socio)) {
                System.out.println("No se pudo insertar el socio.");
                return;
            }

            System.out.println("Socio registrado correctamente.");

            // Listar
            List<Socio> socios = dao.listar();

            for (Socio s : socios) {
                System.out.println(s.getCodigo() + " - " + s.getNombre());
            }

            // Buscar
            Socio encontrado = dao.buscarPorCodigo(codigo);

            if (encontrado != null) {
                System.out.println("Encontrado: " + encontrado.getNombre());
            }

            // Actualizar
            Socio actualizado = new Socio(codigo, "Nombre actualizado");

            if (dao.actualizar(actualizado)) {
                System.out.println("Socio actualizado correctamente.");
            }

            // Eliminar
            if (dao.eliminar(codigo)) {
                System.out.println("Socio eliminado correctamente.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
