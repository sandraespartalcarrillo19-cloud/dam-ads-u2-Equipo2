package vista.views;

import modelo.*;
import servicio.ClubDeportivo;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.time.LocalTime;


public class ReservaFormView extends GridPane {
    public ReservaFormView(ClubDeportivo club) {
        setPadding(new Insets(12));
        setHgap(8); setVgap(8);

        TextField id = new TextField();
        ComboBox<Socio> idSocio = new ComboBox();
        ComboBox<Pista> idPista = new ComboBox();
        DatePicker fecha = new DatePicker(LocalDate.now());
        TextField hora = new TextField("10:00");
        Spinner<Integer> duracion = new Spinner<>(30, 300, 60, 30);
        TextField precio = new TextField("10.0");
        Button crear = new Button("Reservar");

        addRow(0, new Label("idReserva*"), id);
        addRow(1, new Label("Socio*"), idSocio);
        addRow(2, new Label("Pista*"), idPista);
        addRow(3, new Label("Fecha*"), fecha);
        addRow(4, new Label("Hora inicio* (HH:mm)"), hora);
        addRow(5, new Label("Duración (min)"), duracion);
        addRow(6, new Label("Precio (€)"), precio);
        add(crear, 1, 7);

        crear.setOnAction(e -> {
            String idSocioString = null;
            String idPistaString = null;
            String idReserva = null;
            int duracionMin = 0;
            try {
                idSocio.getItems().addAll(club.getSocios());
                idPista.getItems().addAll(club.getPistas());

            } catch (Exception i) {
                showError("Error al cargar listados de socios/pistas: " + i.getMessage());
            }
            try {

                idSocio.getItems().addAll(club.getSocios());
                idPista.getItems().addAll(club.getPistas());
            } catch (Exception a) {
                showError("Error al cargar socios/pistas: " + a.getMessage());
            }
            try {
                LocalTime horaLocal = LocalTime.parse(hora.getText());
                idReserva = id.getText();
                idSocioString = idSocio.getValue().getIdSocio();
                idPistaString = idPista.getValue().getIdPista();
                duracionMin = duracion.getValue();

                java.sql.Date sqlFecha = java.sql.Date.valueOf(fecha.getValue());
                java.sql.Time sqlHora = java.sql.Time.valueOf(horaLocal);
                club.crearReserva(idReserva, idSocioString, idPistaString, sqlFecha, sqlHora, duracionMin);
                showInfo("Reserva creada correctamente.");

            } catch (Exception ex) {
                showError("Error al crear reserva: " + ex.getMessage());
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
