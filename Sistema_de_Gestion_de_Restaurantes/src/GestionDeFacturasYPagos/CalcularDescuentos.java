package GestionDeFacturasYPagos;

import GestionDeClientes.Cliente;

public class CalcularDescuentos {

    // Aplica descuento de cliente frecuente (20%) si califica
    public double calcularDescuentoClienteFrecuente(Cliente cliente, double total) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente proporcionado no puede ser nulo.");
        }
        if (total < 0) {
            throw new IllegalArgumentException("El total base no puede ser negativo.");
        }

        if (cliente.tieneDescuentoDisponible()) {
            return total * 0.20;
        }

        return 0.0;
    }

    // Calcula valor monetario del descuento mediante porcentaje
    public double calcularDescuentoCupon(double total, double porcentaje) {
        if (total < 0) {
            throw new IllegalArgumentException("El total base no puede ser negativo.");
        }
        if (porcentaje < 0 || porcentaje > 100) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100.");
        }

        return total * (porcentaje / 100.0);
    }

    // Aplica el descuento al total devolviendo el neto
    public double aplicarDescuentoFinal(double total, double descuento) {
        if (descuento < 0 || descuento > total) {
            throw new IllegalArgumentException("El valor del descuento es invalido o excede el total.");
        }

        return total - descuento;
    }
}