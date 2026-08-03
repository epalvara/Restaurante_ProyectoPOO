package GestionDeMesasYReservas;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;

public class Reserva implements Serializable {

    private static final long serialVersionUID = 1L;

    // Nombre del cliente que realiza la reserva
    private String nombreCliente;

    // Hora programada de llegada
    private LocalTime horaLlegada;

    // Constructor completo con validacion
    public Reserva(String nombreCliente, LocalTime horaLlegada) {
        setNombreCliente(nombreCliente);
        setHoraLlegada(horaLlegada);
    }

    // Obtiene el nombre del cliente
    public String getNombreCliente() {
        return nombreCliente;
    }

    // Establece el nombre del cliente con validacion de no nulo o vacio
    public void setNombreCliente(String nombreCliente) {
        if (nombreCliente == null || nombreCliente.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede ser nulo o vacio.");
        }
        this.nombreCliente = nombreCliente.trim();
    }

    // Obtiene la hora de llegada
    public LocalTime getHoraLlegada() {
        return horaLlegada;
    }

    // Establece la hora de llegada con validacion
    public void setHoraLlegada(LocalTime horaLlegada) {
        if (horaLlegada == null) {
            throw new IllegalArgumentException("La hora de llegada no puede ser nula.");
        }
        this.horaLlegada = horaLlegada;
    }

    // Representacion en texto de la reserva
    @Override
    public String toString() {
        return "Cliente: " + nombreCliente +
               ", Hora llegada: " + horaLlegada;
    }

    // Genera el hash code basado en cliente e hora
    @Override
    public int hashCode() {
        return Objects.hash(nombreCliente != null ? nombreCliente.toLowerCase() : 0, horaLlegada);
    }

    // Dos reservas son iguales si coinciden el cliente y la hora de llegada
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Reserva other = (Reserva) obj;
        return Objects.equals(horaLlegada, other.horaLlegada) &&
               nombreCliente != null && nombreCliente.equalsIgnoreCase(other.nombreCliente);
    }
}