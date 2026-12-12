package cl.duoc.corefitness.model;

public abstract class Membresia implements Comprobable {

    private String codigo;
    private String nombrePlan;
    private Socio socio;
    private int duracionMeses;
    private EstadoMembresia estado;

    public Membresia(
            String codigo,
            String nombrePlan,
            Socio socio,
            int duracionMeses,
            EstadoMembresia estado) {

        if (codigo == null
                || !codigo.matches("MB-(?!0000)[0-9]{4}")) {
            throw new IllegalArgumentException(
                    "El código debe estar entre MB-0001 y MB-9999."
            );
        }

        if (nombrePlan == null
                || nombrePlan.trim().isEmpty()
                || nombrePlan.trim().length() > 60) {
            throw new IllegalArgumentException(
                    "El nombre del plan debe tener entre 1 y 60 caracteres."
            );
        }

        if (socio == null) {
            throw new IllegalArgumentException(
                    "La membresía debe tener un socio."
            );
        }

        if (duracionMeses < 1 || duracionMeses > 12) {
            throw new IllegalArgumentException(
                    "La duración debe estar entre 1 y 12 meses."
            );
        }

        if (estado == null) {
            throw new IllegalArgumentException(
                    "La membresía debe tener un estado."
            );
        }

        this.codigo = codigo;
        this.nombrePlan = nombrePlan.trim();
        this.socio = socio;
        this.duracionMeses = duracionMeses;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombrePlan() {
        return nombrePlan;
    }

    public Socio getSocio() {
        return socio;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public EstadoMembresia getEstado() {
        return estado;
    }

    public abstract double calcularTotal();

    @Override
    public String generarComprobante() {
        return "Membresía: " + getCodigo()
                + "\nPlan: " + getNombrePlan()
                + "\nSocio: " + getSocio().getNombre()
                + "\nDuración: " + getDuracionMeses() + " meses"
                + "\nEstado: " + getEstado()
                + "\nTotal: $" + calcularTotal();
    }
}
