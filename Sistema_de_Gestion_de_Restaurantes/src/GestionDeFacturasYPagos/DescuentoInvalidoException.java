package GestionDeFacturasYPagos;

public class DescuentoInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    // Atributo para auditoria del valor de descuento erroneo
    private double descuentoInvalido;

    public DescuentoInvalidoException(double descuentoInvalido) {
        super("El monto de descuento ($" + descuentoInvalido + ") es negativo o excede el subtotal permitido.");
        this.descuentoInvalido = descuentoInvalido;
    }

    public double getDescuentoInvalido() {
        return descuentoInvalido;
    }
}