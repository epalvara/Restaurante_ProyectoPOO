package GestionDeFacturasYPagos;

public class FacturaNoEncontradaException extends Exception {

    private static final long serialVersionUID = 1L;

    // Atributo para auditoria del numero de factura no existente
    private String numeroFacturaInvalido;

    public FacturaNoEncontradaException(String numeroFacturaInvalido) {
        super("La factura #" + numeroFacturaInvalido + " no se encuentra registrada en el sistema.");
        this.numeroFacturaInvalido = numeroFacturaInvalido;
    }

    public String getNumeroFacturaInvalido() {
        return numeroFacturaInvalido;
    }
}