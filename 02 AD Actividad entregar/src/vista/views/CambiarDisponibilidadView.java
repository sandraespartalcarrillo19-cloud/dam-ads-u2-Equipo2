package vista.views;

import servicio.ClubDeportivo;
import modelo.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.function.Consumer;

public class CambiarDisponibilidadView extends GridPane {
    public CambiarDisponibilidadView(ClubDeportivo club) {
        setPadding(new Insets(12));
        setHgap(8); setVgap(8);

        ComboBox<Pista> id = new ComboBox();
        CheckBox disponible = new CheckBox("Disponible");
        Button cambiar = new Button("Aplicar");

        addRow(0, new Label("idPista"), id);
        addRow(1, new Label("Estado"), disponible);
        add(cambiar, 1, 2);

        try {
            id.getItems().addAll(club.getPistas());
        } catch (Exception e) {
            showError("Error al cargar pistas: " + e.getMessage());
        }
        cambiar.setOnAction(e -> {
            try {
                Pista pistaSeleccionada = id.getValue();
                boolean estado = disponible.isSelected();

                if (pistaSeleccionada == null) {
                    showError("Debe seleccionar una Pista.");
                    return;
                }
                String idPista = pistaSeleccionada.getIdPista();
                club.cambiarDisponibilidad(idPista, estado);
                showInfo("Disponibilidad de la pista " + idPista + " cambiada con éxito.");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setHeaderText("Error");
        a.showAndWait();
    }
    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
