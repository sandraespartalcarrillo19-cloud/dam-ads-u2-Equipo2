package vista.views;

import servicio.ClubDeportivo;
import modelo.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.ArrayList;
import java.util.function.Consumer;

import static jdk.internal.org.jline.terminal.Terminal.MouseTracking.Button;

public class BajaSocioView extends GridPane {
    public BajaSocioView(ClubDeportivo club) {
        setPadding(new Insets(12));
        setHgap(8); setVgap(8);

        ComboBox<Socio> id = new ComboBox<>();
        ArrayList<Socio> socios = club.getSocios();
        for (Socio socio : socios) {
            id.getItems().add(socio);
        }
        Button baja = new Button("Dar de baja");


        addRow(0, new Label("Socio"), id);
        add(baja, 1, 1);

        baja.setOnAction(e -> {
        //LLamar al método del modelo para dar de baja  a un socio.
            try {
                Socio socioSeleccionado = (Socio) id.getValue();
                if (socioSeleccionado == null) {
                    showError("Debe seleccionar un socio de la lista.");
                    return;
                }

                // 3. Extraer el ID (String) del objeto Socio
                String idSocioABorrar = socioSeleccionado.getIdSocio();

                // 4. Llamar al servicio con el ID (String)
                club.BajaSocio(idSocioABorrar);

                showInfo("Socio " + idSocioABorrar + " dado de baja correctamente.");

                // 5. Opcional: Remover el objeto Socio completo del ComboBox
                id.getItems().remove(socioSeleccionado);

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
