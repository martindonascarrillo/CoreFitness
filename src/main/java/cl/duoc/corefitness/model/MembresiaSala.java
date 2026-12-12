package cl.duoc.corefitness.model;

public class MembresiaSala extends Membresia {

    private FranjaAcceso franjaAcceso;
    private boolean asesoriaInicial;

    public MembresiaSala(
            String codigo,
            String nombrePlan,
            Socio socio,
            int duracionMeses,
            EstadoMembresia estado,
            FranjaAcceso franjaAcceso,
            boolean asesoriaInicial) {

        super(codigo, nombrePlan, socio, duracionMeses, estado);
        if (franjaAcceso == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar una franja de acceso."
            );
        }
        this.franjaAcceso = franjaAcceso;
        this.asesoriaInicial = asesoriaInicial;
    }

    @Override
    public double calcularTotal() {
        double precioMensual = 20000;

        if (franjaAcceso == FranjaAcceso.COMPLETA) {
            precioMensual += 5000;
        }

        double total = getDuracionMeses() * precioMensual;

        if (asesoriaInicial) {
            total += 3000;
        }

        return total;
    }

    public FranjaAcceso getFranjaAcceso() {
        return franjaAcceso;
    }

    public boolean isAsesoriaInicial() {
        return asesoriaInicial;
    }
}
