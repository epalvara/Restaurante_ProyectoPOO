package GestionDeFacturasYPagos;

import GestionDePedidos.Pedido;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Factura implements Serializable {

    private static final long serialVersionUID = 1L;

    // Identificador unico de la factura
    private String numeroFactura;

    // Fecha y hora de emision de la factura
    private LocalDateTime fecha;

    // Pedido asociado a la factura
    private Pedido pedido;

    // Suma de los productos antes de aplicar descuentos
    private double subtotal;

    // Monto de descuento aplicado en valor monetario
    private double descuentoAplicado;

    // Total final a liquidar
    private double total;

    // Objeto que gestiona el pago de la factura
    private Pago pago;

    // Constructor base: inicializa fecha actual y el objeto Pago
    public Factura() {
        this.fecha = LocalDateTime.now();
        this.pago = new Pago();
        this.subtotal = 0.0;
        this.descuentoAplicado = 0.0;
        this.total = 0.0;
    }

    // Constructor completo con calculo automatico inicial
    public Factura(String numeroFactura, Pedido pedido) {
        this();
        setNumeroFactura(numeroFactura);
        setPedido(pedido);
        cerrarFactura(0.0);
    }

    // Obtiene el numero de factura
    public String getNumeroFactura() {
        return numeroFactura;
    }

    // Establece el numero de factura con validacion
    public void setNumeroFactura(String numeroFactura) {
        if (numeroFactura == null || numeroFactura.trim().isEmpty()) {
            throw new IllegalArgumentException("El numero de factura no puede ser nulo o vacio.");
        }
        this.numeroFactura = numeroFactura.trim();
    }

    // Obtiene la fecha de emision
    public LocalDateTime getFecha() {
        return fecha;
    }

    // Obtiene el pedido asociado
    public Pedido getPedido() {
        return pedido;
    }

    // Asigna un pedido a la factura con validacion
    public void setPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        this.pedido = pedido;
    }

    // Obtiene el subtotal
    public double getSubtotal() {
        return subtotal;
    }

    // Obtiene el descuento aplicado
    public double getDescuentoAplicado() {
        return descuentoAplicado;
    }

    // Obtiene el total final
    public double getTotal() {
        return total;
    }

    // Obtiene el objeto de pago
    public Pago getPago() {
        return pago;
    }

    // Asigna un objeto de pago
    public void setPago(Pago pago) {
        if (pago == null) {
            throw new IllegalArgumentException("El pago no puede ser nulo.");
        }
        this.pago = pago;
    }

    // Calcula el subtotal leyendo el total sin descuento del pedido
    public void calcularSubtotal() {
        if (pedido == null) {
            throw new IllegalStateException("No existe ningun pedido asociado a la factura.");
        }
        this.subtotal = pedido.calcularTotalSinDescuento();
    }

    // Aplica un descuento monetario validando los limites
    public void aplicarDescuento(double descuentoDinero) {
        if (descuentoDinero < 0) {
            throw new IllegalArgumentException("El descuento no puede ser negativo.");
        }
        if (descuentoDinero > subtotal) {
            throw new IllegalArgumentException("El descuento no puede superar el subtotal de la factura.");
        }
        this.descuentoAplicado = descuentoDinero;
    }

    // Calcula el total final restando el descuento al subtotal
    public void calcularTotalFinal() {
        this.total = this.subtotal - this.descuentoAplicado;
    }

    // Ejecuta la secuencia completa de cierre de valores de la factura
    public void cerrarFactura(double descuentoDinero) {
        calcularSubtotal();
        aplicarDescuento(descuentoDinero);
        calcularTotalFinal();
    }

    // Verifica si el pago registrado cubre el total de la factura
    public boolean estaPagada() {
        return pago != null && pago.esPagoCompleto(total);
    }

    // Representacion en texto de la factura
    @Override
    public String toString() {
        return "Factura #" + numeroFactura +
               ", Subtotal: $" + String.format("%.2f", subtotal) +
               ", Descuento: $" + String.format("%.2f", descuentoAplicado) +
               ", Total: $" + String.format("%.2f", total) +
               ", Pagada: " + (estaPagada() ? "Si" : "No");
    }

    // Genera el hash code basado en el numero de factura
    @Override
    public int hashCode() {
        return Objects.hash(numeroFactura != null ? numeroFactura.toLowerCase() : 0);
    }

    // Igualdad basada en el numero de factura ignorando mayusculas
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Factura other = (Factura) obj;
        return numeroFactura != null && numeroFactura.equalsIgnoreCase(other.numeroFactura);
    }
}