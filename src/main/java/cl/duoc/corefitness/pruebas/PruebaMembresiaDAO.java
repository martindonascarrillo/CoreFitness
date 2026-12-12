package cl.duoc.corefitness.pruebas;

import cl.duoc.corefitness.dao.MembresiaDAO;
import cl.duoc.corefitness.dao.MembresiaDAOImpl;
import cl.duoc.corefitness.dao.SocioDAO;
import cl.duoc.corefitness.dao.SocioDAOImpl;
import cl.duoc.corefitness.model.*;

public class PruebaMembresiaDAO {

    public static void main(String[] args) throws Exception {
        SocioDAO socios = new SocioDAOImpl();
        MembresiaDAO membresias = new MembresiaDAOImpl();

        Socio socio = new Socio("SO-98", "Socio prueba membresías");
        String codigoSala = "MB-9901";
        String codigoClases = "MB-9902";

        if (socios.buscarPorCodigo(socio.getCodigo()) != null
                || membresias.buscarPorCodigo(codigoSala) != null
                || membresias.buscarPorCodigo(codigoClases) != null) {
            throw new IllegalStateException(
                    "Uno de los códigos de prueba ya existe. Elige códigos libres.");
        }

        boolean socioCreado = false;
        boolean salaCreada = false;
        boolean clasesCreada = false;

        try {
            socioCreado = socios.insertar(socio);
            comprobar(socioCreado, "Crear socio de prueba");

            var sala = new MembresiaSala(codigoSala, "Sala completa", socio, 2,
                    EstadoMembresia.INSCRITA, FranjaAcceso.COMPLETA, true);
            var clases = new MembresiaClases(codigoClases, "Spinning", socio, 3,
                    EstadoMembresia.INSCRITA, 3, Actividad.SPINNING);

            salaCreada = membresias.insertar(sala);
            comprobar(salaCreada, "Guardar membresía de sala");
            clasesCreada = membresias.insertar(clases);
            comprobar(clasesCreada, "Guardar membresía de clases");

            comprobar(membresias.buscarPorCodigo(codigoSala) instanceof MembresiaSala s
                            && s.isAsesoriaInicial() && s.calcularTotal() == 53000,
                    "Recuperar sala con asesoría y total de $53.000");

            comprobar(membresias.buscarPorCodigo(codigoClases) instanceof MembresiaClases c
                            && c.getActividad() == Actividad.SPINNING && c.calcularTotal() == 78000,
                    "Recuperar spinning con total de $78.000");

            long encontradas = membresias.listar().stream()
                    .filter(m -> codigoSala.equals(m.getCodigo())
                            || codigoClases.equals(m.getCodigo()))
                    .count();
            comprobar(encontradas == 2, "Listar ambas membresías");

            var salaActiva = new MembresiaSala(codigoSala, "Sala completa", socio, 2,
                    EstadoMembresia.ACTIVA, FranjaAcceso.COMPLETA, true);
            comprobar(membresias.actualizar(salaActiva), "Actualizar sala");
            comprobar(membresias.buscarPorCodigo(codigoSala).getEstado()
                    == EstadoMembresia.ACTIVA, "Leer el estado actualizado");
        } finally {
            if (clasesCreada) comprobar(membresias.eliminar(codigoClases), "Eliminar clases de prueba");
            if (salaCreada) comprobar(membresias.eliminar(codigoSala), "Eliminar sala de prueba");
            if (socioCreado) comprobar(socios.eliminar(socio.getCodigo()), "Eliminar socio de prueba");
        }

        comprobar(membresias.buscarPorCodigo(codigoSala) == null
                        && membresias.buscarPorCodigo(codigoClases) == null,
                "Confirmar la eliminación en MySQL");
        System.out.println("CRUD de membresías verificado.");
    }

    private static void comprobar(boolean resultado, String operacion) {
        if (!resultado) throw new IllegalStateException("Falló la operación: " + operacion);
        System.out.println("OK - " + operacion);
    }
}
