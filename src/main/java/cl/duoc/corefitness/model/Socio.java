package cl.duoc.corefitness.model;

public class Socio {
    private String codigo;
    private String nombre;

    public Socio(String codigo, String nombre) {

        if (codigo == null
                || !codigo.matches("SO-(0[1-9]|[1-9][0-9])")) {
            throw new IllegalArgumentException(
                    "El código del socio debe estar entre SO-01 y SO-99."
            );
        }

        if (nombre == null
                || nombre.trim().isEmpty()
                || nombre.trim().length() > 60) {
            throw new IllegalArgumentException(
                    "El nombre del socio debe tener entre 1 y 60 caracteres."
            );
        }

        this.codigo = codigo;
        this.nombre = nombre.trim();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }
}

