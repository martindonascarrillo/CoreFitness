package cl.duoc.corefitness;

import cl.duoc.corefitness.model.*;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Optional;

public class FormularioMembresia {

    private static Label etiqueta(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("etiqueta-form");
        return l;
    }

    public static Optional<Membresia> abrir(Window ventana, List<Socio> socios,
                                            Membresia original) {
        boolean editando = original != null;

        Dialog<Membresia> dialogo = new Dialog<>();
        dialogo.initOwner(ventana);
        dialogo.setTitle(editando ? "Editar membresía" : "Nueva membresía");
        dialogo.setHeaderText(editando ? "EDITAR MEMBRESÍA" : "NUEVA MEMBRESÍA");
        dialogo.getDialogPane().getStylesheets().add(
                FormularioMembresia.class.getResource("estilos.css").toExternalForm());

        ButtonType guardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialogo.getDialogPane().getButtonTypes().addAll(guardar, ButtonType.CANCEL);

        TextField codigo = new TextField();
        codigo.setPromptText("MB-0001");
        TextField plan = new TextField();

        ComboBox<Socio> socio = new ComboBox<>();
        socio.getItems().setAll(socios);
        socio.setConverter(new StringConverter<>() {
            @Override
            public String toString(Socio s) {
                return s == null ? "" : s.getCodigo() + " · " + s.getNombre();
            }

            @Override
            public Socio fromString(String texto) {
                throw new UnsupportedOperationException();
            }
        });
        socio.setPromptText("Selecciona un socio");

        ComboBox<String> tipo = new ComboBox<>();
        tipo.getItems().addAll("Sala", "Clases");
        tipo.setValue("Sala");

        Spinner<Integer> meses = new Spinner<>(1, 12, 1);
        ComboBox<EstadoMembresia> estado = new ComboBox<>();
        estado.getItems().setAll(EstadoMembresia.values());
        estado.setValue(EstadoMembresia.INSCRITA);
        estado.setDisable(!editando);

        ComboBox<FranjaAcceso> franja = new ComboBox<>();
        franja.getItems().setAll(FranjaAcceso.values());
        franja.setValue(FranjaAcceso.REDUCIDA);
        CheckBox asesoria = new CheckBox("Incluir asesoría inicial");

        Spinner<Integer> clases = new Spinner<>(1, 5, 1);
        ComboBox<Actividad> actividad = new ComboBox<>();
        actividad.getItems().setAll(Actividad.values());
        actividad.setValue(Actividad.FUNCIONAL);

        franja.disableProperty().bind(tipo.valueProperty().isEqualTo("Clases"));
        asesoria.disableProperty().bind(franja.disableProperty());
        clases.disableProperty().bind(tipo.valueProperty().isEqualTo("Sala"));
        actividad.disableProperty().bind(clases.disableProperty());

        if (editando) {
            codigo.setText(original.getCodigo());
            codigo.setEditable(false);
            plan.setText(original.getNombrePlan());
            meses.getValueFactory().setValue(original.getDuracionMeses());
            estado.setValue(original.getEstado());
            socios.stream()
                    .filter(s -> s.getCodigo().equals(original.getSocio().getCodigo()))
                    .findFirst()
                    .ifPresent(socio::setValue);

            if (original instanceof MembresiaSala sala) {
                franja.setValue(sala.getFranjaAcceso());
                asesoria.setSelected(sala.isAsesoriaInicial());
            } else if (original instanceof MembresiaClases grupal) {
                tipo.setValue("Clases");
                clases.getValueFactory().setValue(grupal.getClasesPorSemana());
                actividad.setValue(grupal.getActividad());
            }
            tipo.setDisable(true);
        }

        GridPane formulario = new GridPane();
        formulario.setPadding(new Insets(15));
        formulario.setHgap(12);
        formulario.setVgap(10);
        formulario.addRow(0, etiqueta("Código"), codigo);
        formulario.addRow(1, etiqueta("Nombre del plan"), plan);
        formulario.addRow(2, etiqueta("Socio"), socio);
        formulario.addRow(3, etiqueta("Tipo"), tipo);
        formulario.addRow(4, etiqueta("Duración en meses"), meses);
        formulario.addRow(5, etiqueta("Estado"), estado);
        formulario.addRow(6, etiqueta("Franja de sala"), franja);
        formulario.addRow(7, etiqueta("Asesoría"), asesoria);
        formulario.addRow(8, etiqueta("Clases por semana"), clases);
        formulario.addRow(9, etiqueta("Actividad"), actividad);

        Label error = new Label();
        error.setWrapText(true);
        error.getStyleClass().add("error-form");
        formulario.add(error, 0, 10, 2, 1);
        dialogo.getDialogPane().setContent(formulario);

        Button botonGuardar = (Button) dialogo.getDialogPane().lookupButton(guardar);
        botonGuardar.addEventFilter(ActionEvent.ACTION, evento -> {
            evento.consume();
            try {
                if (socio.getValue() == null) {
                    throw new IllegalArgumentException("Selecciona un socio.");
                }

                String cod = codigo.getText().strip();
                String nombre = plan.getText().strip();
                Membresia resultado;

                if ("Sala".equals(tipo.getValue())) {
                    resultado = new MembresiaSala(cod, nombre, socio.getValue(),
                            meses.getValue(), estado.getValue(), franja.getValue(),
                            asesoria.isSelected());
                } else {
                    resultado = new MembresiaClases(cod, nombre, socio.getValue(),
                            meses.getValue(), estado.getValue(), clases.getValue(),
                            actividad.getValue());
                }

                dialogo.setResult(resultado);
                dialogo.close();
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
            }
        });

        dialogo.setResultConverter(boton -> null);
        return dialogo.showAndWait();
    }
}