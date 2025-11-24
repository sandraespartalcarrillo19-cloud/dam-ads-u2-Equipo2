package servicio;

import java.sql.*;
import java.util.ArrayList;

import modelo.*;

public class ClubDeportivo {
   private Connection conexion;

    public ClubDeportivo() throws SQLException {
        conexion= DriverManager.getConnection("jdbc:mysql://localhost:3307/club_dama", "root","Murcia26");
    }

    public void altaSocio(Socio nuevoSocio) throws Exception {
        final String sql = "insert into socios (id_socio, dni, nombre, apellidos, telefono, email) values (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nuevoSocio.getIdSocio());
            ps.setString(2, nuevoSocio.getDni());
            ps.setString(3, nuevoSocio.getNombre());
            ps.setString(4, nuevoSocio.getApellidos());
            ps.setString(5, nuevoSocio.getTelefono());
            ps.setString(6, nuevoSocio.getEmail());
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("No se pudo insertar el socio correctamente");
            }
        }
    }
    public void BajaSocio(String idSocio) throws SQLException {
        final String sql_verificar = "Select count(*) from reservas where id_socio = ? and fecha >= curdate()";
        final String sql_borrar = "delete from socios where id_socio = ?";

        try (PreparedStatement psCheck = conexion.prepareStatement(sql_verificar)) {
            psCheck.setString(1, idSocio);
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new Exception("El socio tiene reservas pendientes. Debe cancelarlas primero.");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        try (PreparedStatement psDelete = conexion.prepareStatement(sql_borrar)) {
            psDelete.setString(1, idSocio);
            int filasAfectadas = psDelete.executeUpdate();
            if (filasAfectadas == 0) {
                throw new Exception("Socio con id: " + idSocio + " no existe");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void AltaPista(Pista NPista) throws SQLException {
        final String sql = "insert into pistas (id_pista, deporte, descripcion, disponible) values (?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, NPista.getIdPista());
            ps.setString(2, NPista.getDeporte());
            ps.setString(3, NPista.getDescripcion());
            ps.setBoolean(4, NPista.isDisponible());
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("No se pudo insertar la pista.");
            }
        }
    }

    public void cambiarDisponibilidad(String idPista, boolean disponible) throws Exception {
        final String sql = "update pistas set disponible = ? where id_pista = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setBoolean(1, disponible);
            ps.setString(2, idPista);

            int filasAfectadas = ps.executeUpdate();

            if (filasAfectadas == 0) {
                throw new Exception("Pista con ID " + idPista + " no encontrada para actualizar.");
            }
        }
    }
    public void crearReserva(String idReserva, String idSocio, String idPista, Date fecha, Time horaInicio, int duracionMin) throws Exception {
        final String SP_CREAR_RESERVA = "{call sp_crear_reserva(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement cs = conexion.prepareCall(SP_CREAR_RESERVA)) {

            cs.setString(1, idReserva);
            cs.setString(2, idSocio);
            cs.setString(3, idPista);
            cs.setDate(4, new java.sql.Date(fecha.getTime()));
            cs.setTime(5, horaInicio);
            cs.execute();

        } catch (SQLException e) {
            throw new Exception("Error al crear la reserva: " + e.getMessage(), e);
        }
    }
    public void cancelarReserva(String idReserva) throws Exception {
        final String borrar = "delete form reservas where id_reserva = ?";

        try (PreparedStatement psDelete = conexion.prepareStatement(borrar)) {
            psDelete.setString(1, idReserva);
            int filasAfectadas = psDelete.executeUpdate();

            if (filasAfectadas == 0) {
                throw new Exception("Reserva con ID " + idReserva + " no se encuentra en la base de datos");
            }
        }
    }

    public ArrayList<Socio> getSocios() {
        ArrayList<Socio> socios = new ArrayList<>();
        final String sql = "select id_socio, dni, nombre, apellidos, telefono, email from socios";
        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Socio socio = new Socio(
                        rs.getString("id_socio"),
                        rs.getString("dni"),
                        rs.getString("nombre"),
                        rs.getString("apellidos"),
                        rs.getString("telefono"),
                        rs.getString("email")
                );
                socios.add(socio);
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al cargar socio: " + e.getMessage());
        } catch (IdObligatorioException e) {
            System.err.println(" El id esta vacio: " + e.getMessage());
        }
        return socios;
    }

    public ArrayList<Pista> getPistas() {
        ArrayList<Pista> pistas = new ArrayList<>();
        final String sql1 = "select  id_pista, deporte, descripcion, disponible from pistas";
        try (PreparedStatement ps = conexion.prepareStatement(sql1);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pista pista = new Pista(
                        rs.getString("id_pista"),
                        rs.getString("deporte"),
                        rs.getString("descripcion"),
                        rs.getBoolean("disponible")
                );
                pistas.add(pista);
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al cargar pistas: " + e.getMessage());
        } catch (IdObligatorioException e) {
            System.err.println("Error de modelo: ID nulo o vacío al construir pista: " + e.getMessage());
        }
        return pistas;

    }

    public ArrayList<Reserva> getReservas() {
        ArrayList<Reserva> reservas = new ArrayList<>();
        final String sql1 = "SELECT id_reserva, id_socio, id_pista, fecha, hora_inicio, duracion_min, precio FROM reservas";

        try (PreparedStatement ps = conexion.prepareStatement(sql1);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Reserva reserva = new Reserva(
                        rs.getString("id_reserva"),
                        rs.getString("id_socio"),
                        rs.getString("id_pista"),
                        rs.getDate("fecha").toLocalDate(),
                        rs.getTime("hora_inicio").toLocalTime(),
                        rs.getInt("duracion_min"),
                        rs.getDouble("precio")
                );
                reservas.add(reserva);
            }
        } catch (SQLException e) {
            System.err.println("Error SQL al cargar reservas: " + e.getMessage());
        } catch (IdObligatorioException e) {
            System.err.println("Error de modelo: ID nulo o vacío al construir reserva: " + e.getMessage());
        }
        return reservas;
    }

    public void guardar() {
        System.out.println("Guardado");
    }

    public void cerrarConexion() throws SQLException {
            conexion.close();
            System.out.println("Conexion cerrada");

    }
}
