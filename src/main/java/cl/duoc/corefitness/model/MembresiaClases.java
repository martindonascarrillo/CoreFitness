package cl.duoc.corefitness.model;

public class MembresiaClases extends Membresia {

    private int clasesPorSemana;
    private Actividad actividad;

    public MembresiaClases(
            String codigo,
            String nombrePlan,
            Socio socio,
            int duracionMeses,
            EstadoMembresia estado,
            int clasesPorSemana,
            Actividad actividad) {

        super(codigo, nombrePlan, socio, duracionMeses, estado);
        if (clasesPorSemana < 1 || clasesPorSemana > 5) {
            throw new IllegalArgumentException(
                    "Las clases semanales deben estar entre 1 y 5."
            );
        }

        if (actividad == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar una actividad."
            );
        }
        this.clasesPorSemana = clasesPorSemana;
        this.actividad = actividad;
    }

    @Override
    public double calcularTotal() {
        double precioMensual = 12000 + 4000 * clasesPorSemana;

        if (actividad == Actividad.SPINNING) {
            precioMensual += 2000;
        }

        return getDuracionMeses() * precioMensual;
    }

    public int getClasesPorSemana() {
        return clasesPorSemana;
    }

    public Actividad getActividad() {
        return actividad;
    }
}
