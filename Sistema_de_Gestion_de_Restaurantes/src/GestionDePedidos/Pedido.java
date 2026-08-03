package GestionDePedidos;

import java.io.Serializable;
import GestionDelMenu.Plato;
import GestionDeMesasYReservas.Mesa;
import GestionDeMeseros.Mesero;
import GestionDeClientes.Cliente;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Objects;

public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;
    
    // Identificador único del pedido
    private String numeroPedido;

    // Fecha y hora en la que se creó el pedido
    private LocalDateTime fecha;

    // Cliente asociado al pedido
    private Cliente cliente;

    // Mesero responsable del pedido (si está asignado)
    private Mesero mesero;

    // Mesa a la que pertenece el pedido
    private Mesa mesa;

    // Estado actual del pedido (PENDIENTE, PREPARANDO, etc.)
    private EstadoPedido estado;

    // Lista de platos incluidos en el pedido
    private ArrayList<DetallePedido> detalles;

    // Constructor base
    public Pedido() {
        this.detalles = new ArrayList<>();
        this.estado = EstadoPedido.PENDIENTE;
        this.fecha = LocalDateTime.now();
    }

    // Constructor completo con parametros
    public Pedido(String numeroPedido, Cliente cliente, Mesero mesero, Mesa mesa) {
        this();
        setNumeroPedido(numeroPedido);
        setCliente(cliente);
        setMesero(mesero);
        setMesa(mesa);
    }

    // Obtiene el número del pedido
    public String getNumeroPedido() {
        return numeroPedido;
    }

    // Asigna el número del pedido con validación
    public void setNumeroPedido(String numeroPedido) {
        if (numeroPedido == null || numeroPedido.trim().isEmpty()) {
            throw new IllegalArgumentException("El numero de pedido no puede ser vacio.");
        }

        this.numeroPedido = numeroPedido.trim();
    }

    // Obtiene la fecha del pedido
    public LocalDateTime getFecha() {
        return fecha;
    }

    // Obtiene el cliente del pedido
    public Cliente getCliente() {
        return cliente;
    }

    // Asigna el cliente con validación
    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }

        this.cliente = cliente;
    }

    // Obtiene el mesero asignado
    public Mesero getMesero() {
        return mesero;
    }

    // Asigna el mesero con validación
    public void setMesero(Mesero mesero) {
        if (mesero == null) {
            throw new IllegalArgumentException("El mesero no puede ser nulo.");
        }

        this.mesero = mesero;
    }

    // Obtiene la mesa asociada al pedido
    public Mesa getMesa() {
        return mesa;
    }

    // Asigna la mesa con validación
    public void setMesa(Mesa mesa) {
        if (mesa == null) {
            throw new IllegalArgumentException("La mesa no puede ser nula.");
        }

        this.mesa = mesa;
    }

    // Obtiene el estado del pedido
    public EstadoPedido getEstado() {
        return estado;
    }

    // Modifica el estado del pedido con validacion
    public void setEstado(EstadoPedido estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }
    
    // Obtiene la lista de detalles del pedido
    public ArrayList<DetallePedido> getDetalles() {
        return detalles;
    }

    // Agrega un plato o incrementa su cantidad si ya existe
    public void agregarPlato(Plato plato, int cantidad) {
        if (!esModificable()) {
            throw new IllegalStateException("El pedido no puede modificarse en su estado actual.");
        }
        if (plato == null) {
            throw new IllegalArgumentException("El plato no puede ser nulo.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        for (DetallePedido d : detalles) {
            if (d.getPlato().equals(plato)) {
                d.incrementarCantidad(cantidad);
                return;
            }
        }

        DetallePedido nuevo = new DetallePedido(plato, cantidad);
        detalles.add(nuevo);
    }

    // Remueve un plato del pedido
    public void eliminarPlato(Plato plato) {
        if (!esModificable()) {
            throw new IllegalStateException("El pedido no puede modificarse en su estado actual.");
        }
        if (plato == null) {
            throw new IllegalArgumentException("El plato no puede ser nulo.");
        }
        detalles.removeIf(d -> d.getPlato().equals(plato));
    }

    // Modifica la cantidad de un plato existente
    public void modificarCantidad(Plato plato, int cantidad) {
        if (!esModificable()) {
            throw new IllegalStateException("El pedido no puede modificarse en su estado actual.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        for (DetallePedido d : detalles) {
            if (d.getPlato().equals(plato)) {
                d.setCantidad(cantidad);
                return;
            }
        }

        throw new IllegalArgumentException("El plato especificado no se encuentra en el pedido.");
    }

    // Suma los subtotales de todos los items registrados
    public double calcularTotalSinDescuento() {
        double total = 0;
        for (DetallePedido d : detalles) {
            total += d.calcularSubtotal();
        }
        return total;
    }

    // Retorna la cantidad total de tipos de platos
    public int obtenerCantidadItems() {
        return detalles.size();
    }

    // Cambia el estado directo del pedido
    public void cambiarEstado(EstadoPedido nuevoEstado) {
        validarTransicionEstado(nuevoEstado);
        this.estado = nuevoEstado;
    }

    // Verifica si se permite agregar o quitar platos
    public boolean esModificable() {
        return estado == EstadoPedido.PENDIENTE;
    }

    // Verifica si el pedido puede ser cancelado
    public boolean esCancelable() {
        return estado == EstadoPedido.PENDIENTE || estado == EstadoPedido.PREPARANDO;
    }

    // Consulta si la cuenta fue liquidada
    public boolean estaPagado() {
        return estado == EstadoPedido.PAGADO;
    }

    // Valida que el pedido no se modifique tras ser cerrado o pagado
    public void validarTransicionEstado(EstadoPedido nuevoEstado) {
        if (estado == EstadoPedido.CANCELADO || estado == EstadoPedido.PAGADO) {
            throw new IllegalStateException("No se puede cambiar el estado de un pedido " + estado + ".");
        }
    }

    // Representacion en texto
    @Override
    public String toString() {
        return "Pedido #" + numeroPedido +
               ", Estado: " + estado +
               ", Items: " + detalles.size() +
               ", Total: $" + String.format("%.2f", calcularTotalSinDescuento());
    }

    // Hash basado en el codigo identificador
    @Override
    public int hashCode() {
        return Objects.hash(numeroPedido != null ? numeroPedido.toLowerCase() : 0);
    }

    // Igualdad logica basada en el numero de pedido
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Pedido other = (Pedido) obj;
        return numeroPedido != null && numeroPedido.equalsIgnoreCase(other.numeroPedido);
    }
}