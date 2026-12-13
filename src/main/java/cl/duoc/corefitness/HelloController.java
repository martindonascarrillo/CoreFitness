package cl.duoc.corefitness;

import cl.duoc.corefitness.dao.MembresiaDAOImpl;
import cl.duoc.corefitness.dao.SocioDAOImpl;
import cl.duoc.corefitness.model.Membresia;
import cl.duoc.corefitness.model.MembresiaSala;
import cl.duoc.corefitness.repository.GimnasioRepository;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

import cl.duoc.corefitness.model.Socio;

import java.util.List;
import java.util.Optional;

public class HelloController {

    @FXML
    private TextField campoBusqueda;
    @FXML
    private TableView<Membresia> tabla;
    @FXML
    private TableColumn<Membresia, String> colCodigo;
    @FXML
    private TableColumn<Membresia, String> colPlan;
    @FXML
    private TableColumn<Membresia, String> colTipo;
    @FXML
    private TableColumn<Membresia, String> colSocio;
    @FXML
    private TableColumn<Membresia, String> colEstado;
    @FXML
    private TableColumn<Membresia, String> colTotal;
    @FXML
    private Label mensaje;

    private final GimnasioRepository repositorio =
            new GimnasioRepository(new SocioDAOImpl(), new MembresiaDAOImpl());

    private final ObservableList<Membresia> membresias =
            FXCollections.observableArrayList();

    private final FilteredList<Membresia> filtradas =
            new FilteredList<>(membresias);

    private final NumberFormat pesos =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        colPlan.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getNombrePlan()));
        colTipo.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue() instanceof MembresiaSala
                        ? "Sala" : "Clases"));
        colSocio.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getSocio().getNombre()));
        colEstado.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getEstado().name()));
        colTotal.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(pesos.format(c.getValue().calcularTotal())));
        colTotal.setSortable(false);
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean vacio) {
                super.updateItem(estado, vacio);
                getStyleClass().removeAll("estado-activa", "estado-inscrita", "estado-finalizada");
                if (vacio || estado == null) {
                    setText(null);
                    return;
                }
                setText(estado);
                getStyleClass().add("estado-" + estado.toLowerCase(Locale.ROOT));
            }
        });

        SortedList<Membresia> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenadas);
        tabla.setPlaceholder(new Label("No hay membresías para mostrar."));

        campoBusqueda.textProperty().addListener((obs, anterior, nuevo) -> {
            String texto = nuevo.strip().toLowerCase(Locale.ROOT);
            filtradas.setPredicate(m ->
                    contiene(m.getCodigo(), texto)
                            || contiene(m.getNombrePlan(), texto)
                            || contiene(m.getSocio().getCodigo(), texto)
                            || contiene(m.getSocio().getNombre(), texto));
        });

        cargarMembresias();
    }

    private void aplicarTema(Dialog<?> dialogo) {
        dialogo.getDialogPane().getStylesheets().add(
                HelloApplication.class.getResource("estilos.css").toExternalForm());
    }

    private boolean contiene(String valor, String texto) {
        return valor.toLowerCase(Locale.ROOT).contains(texto);
    }

    @FXML
    private void cargarMembresias() {
        try {
            membresias.setAll(repositorio.listarMembresias());
            mensaje.setText("Membresías registradas: " + membresias.size());
        } catch (SQLException e) {
            mensaje.setText("No se pudo cargar la lista desde MySQL. "
                    + e.getMessage());
        }
    }

    @FXML
    private void registrarSocio() {
        TextInputDialog pedirCodigo = new TextInputDialog();
        pedirCodigo.initOwner(tabla.getScene().getWindow());
        pedirCodigo.setTitle("Registrar socio");
        pedirCodigo.setHeaderText("Código del nuevo socio");
        pedirCodigo.setContentText("Ejemplo: SO-01");

        aplicarTema(pedirCodigo);
        Optional<String> codigo = pedirCodigo.showAndWait();
        if (codigo.isEmpty()) return;

        TextInputDialog pedirNombre = new TextInputDialog();
        pedirNombre.initOwner(tabla.getScene().getWindow());
        pedirNombre.setTitle("Registrar socio");
        pedirNombre.setHeaderText("Nombre del nuevo socio");
        pedirNombre.setContentText("Nombre:");

        aplicarTema(pedirNombre);
        Optional<String> nombre = pedirNombre.showAndWait();
        if (nombre.isEmpty()) return;

        try {
            Socio socio = new Socio(codigo.get().strip(), nombre.get().strip());
            if (repositorio.buscarSocio(socio.getCodigo()) != null) {
                mensaje.setText("Ya existe un socio con ese código.");
                return;
            }
            boolean guardado = repositorio.registrarSocio(socio);
            mensaje.setText(guardado
                    ? "Socio registrado. Ya puedes crear su membresía."
                    : "No se pudo registrar el socio.");
        } catch (IllegalArgumentException | SQLException ex) {
            mensaje.setText("No se pudo registrar el socio. " + ex.getMessage());
        }
    }

    @FXML
    private void nuevaMembresia() {
        abrirFormulario(null);
    }

    @FXML
    private void editarMembresia() {
        Membresia seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mensaje.setText("Selecciona una membresía de la tabla para editarla.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    private void abrirFormulario(Membresia original) {
        try {
            List<Socio> socios = repositorio.listarSocios();
            if (socios.isEmpty()) {
                mensaje.setText("Primero pulsa Registrar socio.");
                return;
            }

            Optional<Membresia> resultado = FormularioMembresia.abrir(
                    tabla.getScene().getWindow(), socios, original);
            if (resultado.isEmpty()) return;

            Membresia membresia = resultado.get();
            boolean guardada = original == null
                    ? repositorio.registrarMembresia(membresia)
                    : repositorio.actualizarMembresia(membresia);

            if (guardada) {
                campoBusqueda.clear();
                cargarMembresias();
            } else {
                mensaje.setText("No se guardaron cambios. Actualiza la lista.");
            }
        } catch (SQLException ex) {
            mensaje.setText("No se pudo completar la operación. " + ex.getMessage());
        }
    }

    @FXML
    private void eliminarMembresia() {
        Membresia seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mensaje.setText("Selecciona una membresía de la tabla para eliminarla.");
            return;
        }

        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION);
        confirmar.initOwner(tabla.getScene().getWindow());
        confirmar.setTitle("Eliminar membresía");
        confirmar.setHeaderText("¿Eliminar " + seleccionada.getCodigo() + "?");
        confirmar.setContentText(seleccionada.getNombrePlan()
                + " · " + seleccionada.getSocio().getNombre());

        aplicarTema(confirmar);
        if (confirmar.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        try {
            if (repositorio.eliminarMembresia(seleccionada.getCodigo())) {
                cargarMembresias();
            } else {
                mensaje.setText("La membresía ya no está disponible. Actualiza la lista.");
            }
        } catch (SQLException ex) {
            mensaje.setText("No se pudo eliminar la membresía. " + ex.getMessage());
        }
    }

    public void mostrarComprobante(ActionEvent actionEvent) {
        Membresia seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mensaje.setText("Selecciona una membresía para ver su comprobante.");
            return;
        }
        Alert comprobante = new Alert(Alert.AlertType.INFORMATION);
        comprobante.setTitle("Comprobante CoreFitness");
        comprobante.setHeaderText("Detalle de la membresía");
        comprobante.setContentText(seleccionada.generarComprobante());

        aplicarTema(comprobante);
        comprobante.showAndWait();

    }
}