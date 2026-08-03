package GestionDeFacturasYPagos;

public class PagoIncompletoException extends Exception {

    private static final long serialVersionUID = 1L;

    // Atributos para auditoria de importes
    private double totalFactura;
    private double totalPagado;

    public PagoIncompletoException(double totalFactura, double totalPagado) {
        super("El pago es insuficiente. Total Factura: $" + String.format("%.2f", totalFactura) + 
              " | Pagado: $" + String.format("%.2f", totalPagado) + 
              " | Faltante: $" + String.format("%.2f", (totalFactura - totalPagado)));
        this.totalFactura = totalFactura;
        this.totalPagado = totalPagado;
    }

    public double getTotalFactura() {
        return totalFactura;
    }

    public double getTotalPagado() {
        return totalPagado;
    }
}