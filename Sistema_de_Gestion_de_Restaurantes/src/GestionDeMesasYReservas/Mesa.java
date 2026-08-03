package GestionDeMesasYReservas;

import java.io.Serializable;
import GestionDeClientes.Cliente;
import java.util.Objects;

public class Mesa implements Serializable {
    
    private static final long serialVersionUID = 1L;

    // Identificador numérico de la mesa
    private int numero;

    // Capacidad máxima de personas que puede tener la mesa
    private int capacidad;

    // Estado actual de la mesa (LIBRE, OCUPADA, RESERVADA)
    private EstadoMesa estado;

    // Reserva activa asociada a la mesa (si existe)
    private Reserva reservaActiva;

    // Número de personas actualmente ocupando la mesa
    private int personasOcupando;

    // Cliente actualmente sentado en la mesa
    private Cliente clienteActual;

    // Constructor completo con numero y capacidad explicita
    public Mesa(int numero, int capacidad) {
        setNumero(numero);
        if (capacidad > 0) {
            setCapacidad(capacidad);
        }
        this.estado = EstadoMesa.LIBRE;
        this.personasOcupando = 0;
        this.clienteActual = null;
        this.reservaActiva = null;
    }

    // Constructor sobrecargado: asigna capacidad automatica segun el numero de mesa
    public Mesa(int numero) {
        this(numero, 0);
    }

    // Obtiene el número de la mesa
    public int getNumero() {
        return numero;
    }

    // Establece el numero de la mesa y asigna capacidad predeterminada segun el rango
    public void setNumero(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El numero de mesa debe ser mayor a cero.");
        }

        this.numero = numero;

        // Asignacion automatica de capacidad si no ha sido definida previamente
        if (this.capacidad == 0) {
            switch (numero) {
                case 1, 2, 3 -> this.capacidad = 2;
                case 4, 5, 6 -> this.capacidad = 4;
                case 7, 8 -> this.capacidad = 6;
                case 9 -> this.capacidad = 8;
                case 10 -> this.capacidad = 10;
                default -> this.capacidad = 4;
            }
        }
    }

    // Obtiene la capacidad de la mesa
    public int getCapacidad() {
        return capacidad;
    }

    // Establece la capacidad de la mesa con validacion
    public void setCapacidad(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero.");
        }
        
        this.capacidad = capacidad;
    }

    // Obtiene el estado actual de la mesa
    public EstadoMesa getEstado() {
        return estado;
    }

    // Establece el estado de la mesa con validacion
    public void setEstado(EstadoMesa estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        
        this.estado = estado;
    }

    // Obtiene la reserva activa de la mesa
    public Reserva getReservaActiva() {
        return reservaActiva;
    }

    // Asigna una reserva a la mesa y actualiza su estado
    public void setReservaActiva(Reserva reservaActiva) {
        this.reservaActiva = reservaActiva;

        if (reservaActiva != null) {
            this.estado = EstadoMesa.RESERVADA;
        } else if (this.estado == EstadoMesa.RESERVADA) {
            this.estado = EstadoMesa.LIBRE;
        }
    }

    // Obtiene el numero de personas que estan ocupando la mesa
    public int getPersonasOcupando() {
        return personasOcupando;
    }

    // Define cuantas personas estan ocupando la mesa con validacion
    public void setPersonasOcupando(int personasOcupando) {
        if (personasOcupando < 0) {
            throw new IllegalArgumentException("El numero de personas no puede ser negativo.");
        }
        
        this.personasOcupando = personasOcupando;
    }

    // Obtiene el cliente actualmente sentado
    public Cliente getClienteActual() {
        return clienteActual;
    }

    // Asigna el cliente actual
    public void setClienteActual(Cliente clienteActual) {
        this.clienteActual = clienteActual;
    }

    // Verifica si la mesa esta disponible para ser ocupada
    public boolean estaDisponible() {
        return estado == EstadoMesa.LIBRE;
    }

    // Verifica si la mesa esta reservada
    public boolean estaReservada() {
        return estado == EstadoMesa.RESERVADA;
    }

    // Verifica si la mesa esta ocupada
    public boolean estaOcupada() {
        return estado == EstadoMesa.OCUPADA;
    }

    // Representacion en texto de la mesa
    @Override
    public String toString() {
        return "Mesa #" + numero +
               ", Capacidad: " + capacidad +
               ", Estado: " + estado;
    }

    // Hash basado exclusivamente en el numero de mesa
    @Override
    public int hashCode() {
        return Objects.hash(numero);
    }

    // Dos mesas son iguales si coinciden en su numero de identificacion
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Mesa other = (Mesa) obj;
        return numero == other.numero;
    }
}