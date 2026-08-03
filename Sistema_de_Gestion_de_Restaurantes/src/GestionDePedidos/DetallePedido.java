package GestionDePedidos;

import GestionDelMenu.Plato;
import java.io.Serializable;
import java.util.Objects;

public class DetallePedido implements Serializable {

    private static final long serialVersionUID = 1L;

    // Plato asociado a este detalle del pedido
    private Plato plato;

    // Cantidad del plato solicitado en la orden
    private int cantidad;

    // Constructor vacio
    public DetallePedido() {
    }

    // Constructor completo con parametrizacion y validacion
    public DetallePedido(Plato plato, int cantidad) {
        setPlato(plato);
        setCantidad(cantidad);
    }

    // Obtiene el plato asociado
    public Plato getPlato() {
        return plato;
    }

    // Asigna el plato validando que no sea nulo
    public void setPlato(Plato plato) {
        if (plato == null) {
            throw new IllegalArgumentException("El plato no puede ser nulo.");
        }
        this.plato = plato;
    }

    // Obtiene la cantidad del plato
    public int getCantidad() {
        return cantidad;
    }

    // Establece la cantidad validando que sea positiva
    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        this.cantidad = cantidad;
    }

    // Incrementa la cantidad actual del plato
    public void incrementarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a incrementar debe ser mayor a cero.");
        }
        this.cantidad += cantidad;
    }

    // Calcula el subtotal (precio del plato multiplicador por cantidad)
    public double calcularSubtotal() {
        return plato != null ? plato.getPrecio() * cantidad : 0;
    }

    // Representacion en texto del detalle
    @Override
    public String toString() {
        return "Plato: " + (plato != null ? plato.getNombre() : "N/A") +
               ", Cantidad: " + cantidad +
               ", Subtotal: $" + String.format("%.2f", calcularSubtotal());
    }

    // Genera el hash code basado en el plato
    @Override
    public int hashCode() {
        return Objects.hash(plato);
    }

    // Dos detalles son iguales si corresponden al mismo objeto plato
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        DetallePedido other = (DetallePedido) obj;
        return Objects.equals(plato, other.plato);
    }
}