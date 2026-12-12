package cl.duoc.corefitness.pruebas;

import cl.duoc.corefitness.model.Actividad;
import cl.duoc.corefitness.model.EstadoMembresia;
import cl.duoc.corefitness.model.FranjaAcceso;
import cl.duoc.corefitness.model.Membresia;
import cl.duoc.corefitness.model.MembresiaClases;
import cl.duoc.corefitness.model.MembresiaSala;
import cl.duoc.corefitness.model.Socio;

import java.util.List;

public class PruebaModelo {

    public static void main(String[] args) {

        Socio socio = new Socio("SO-01", "Andrea Soto");

        Membresia sala = new MembresiaSala(
                "MB-0001", "Sala completa", socio, 2,
                EstadoMembresia.INSCRITA,
                FranjaAcceso.COMPLETA, true
        );

        Membresia clases = new MembresiaClases(
                "MB-0002", "Plan spinning", socio, 3,
                EstadoMembresia.INSCRITA,
                3, Actividad.SPINNING
        );

        List<Membresia> membresias = List.of(sala, clases);

        for (Membresia membresia : membresias) {
            System.out.println(membresia.generarComprobante());
            System.out.println();
        }

        try {
            new MembresiaClases(
                    "MB-0003", "Plan inválido", socio, 1,
                    EstadoMembresia.INSCRITA,
                    6, Actividad.FUNCIONAL
            );

            System.out.println("FALLO: se aceptaron 6 clases semanales.");

        } catch (IllegalArgumentException e) {
            System.out.println("Validación detectada: " + e.getMessage());
        }
    }
}
