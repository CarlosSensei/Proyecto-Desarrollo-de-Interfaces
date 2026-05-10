package com.example.firstapp;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class HelloController {

    @FXML
    private TextField itemInput;

    @FXML
    private VBox listaContenedor;

    @FXML private Label lblTotalItems;
    @FXML private Label lblTotalCarrito;

    private int contadorTotal = 0;
    private int contadorCarrito = 0;

    private void actualizarResumen() {
        lblTotalItems.setText(String.valueOf(contadorTotal));
        lblTotalCarrito.setText(String.valueOf(contadorCarrito));
    }

    @FXML
    protected void anadirProducto() {
        String texto = itemInput.getText();

        if (texto != null && !texto.trim().isEmpty()) {
            // 1. Crear el contenedor de la fila (HBox)
            HBox filaProducto = new HBox();
            filaProducto.setAlignment(Pos.CENTER_LEFT);
            filaProducto.setSpacing(10);
            filaProducto.getStyleClass().add("fila-producto"); // Clase CSS para la fila

            // 2. Crear los componentes internos

            // -- CheckBox --
            CheckBox cbEnCarrito = new CheckBox();
            cbEnCarrito.getStyleClass().add("check-producto");

            // -- Label (Nombre) --
            Label lblNombre = new Label(texto.trim());
            lblNombre.getStyleClass().add("label-producto-lista");
            // Hacemos que el label crezca para ocupar el espacio central
            HBox.setHgrow(lblNombre, Priority.ALWAYS);
            lblNombre.setMaxWidth(Double.MAX_VALUE);

            // -- Botón Eliminar --
            Button btnEliminar = new Button("✕"); // Usamos un carácter X elegante
            btnEliminar.getStyleClass().add("boton-eliminar-item");

            // 3. Lógica de los componentes

            // Lógica de contadores al añadir
            contadorTotal++;
            actualizarResumen();

            cbEnCarrito.selectedProperty().addListener((observable, estabaEnCarrito, estaEnCarrito) -> {
                aplicarEstadoEnCarrito(lblNombre, estaEnCarrito);

                if (estaEnCarrito) {
                    contadorCarrito++;
                } else {
                    contadorCarrito--;
                }
                actualizarResumen();
            });

            // Acción del Botón Eliminar: anima y borra la fila
            btnEliminar.setOnAction(event -> {
                if (cbEnCarrito.isSelected()) contadorCarrito--;
                contadorTotal--;
                eliminarFilaAnimada(filaProducto);
                actualizarResumen();
            });

            // Montar la fila
            filaProducto.getChildren().addAll(cbEnCarrito, lblNombre, btnEliminar);

            // Añadir a la lista principal
            listaContenedor.getChildren().add(filaProducto);

            // Animación de entrada
            animarEntrada(filaProducto);

            // Limpieza y foco
            itemInput.clear();
            itemInput.requestFocus();
        }
    }

    // Pop up de confirmación para eliminar la lista
    @FXML
    protected void vaciarLista() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText("Vaciar lista");
        alert.setContentText("¿Estás seguro de que quieres borrar todos los productos?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            listaContenedor.getChildren().clear();
            contadorTotal = 0;
            contadorCarrito = 0;
            actualizarResumen();
        }
    }

    // Metodo auxiliar para la animación de entrada
    private void animarEntrada(HBox fila) {
        ScaleTransition st = new ScaleTransition(Duration.millis(300), fila);
        st.setFromX(0.8);
        st.setFromY(0.8);
        st.setToX(1.0);
        st.setToY(1.0);

        FadeTransition ft = new FadeTransition(Duration.millis(300), fila);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);

        ParallelTransition pt = new ParallelTransition(st, ft);
        pt.play();
    }

    private void aplicarEstadoEnCarrito(Label producto, boolean estaEnCarrito) {
        if (estaEnCarrito) {
            if (!producto.getStyleClass().contains("producto-tachado")) {
                producto.getStyleClass().add("producto-tachado");
            }
        } else {
            producto.getStyleClass().remove("producto-tachado");
        }
    }

    // Método auxiliar para la animación de salida al eliminar
    private void eliminarFilaAnimada(HBox fila) {
        FadeTransition ft = new FadeTransition(Duration.millis(250), fila);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setOnFinished(event -> listaContenedor.getChildren().remove(fila));
        ft.play();
    }
}
