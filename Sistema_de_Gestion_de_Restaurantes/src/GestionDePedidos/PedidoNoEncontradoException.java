package GestionDePedidos;

public class PedidoNoEncontradoException extends Exception {

    private static final long serialVersionUID = 1L;

    // Atributo requerido para auditoria
    private int numeroMesaInvalida;

    public PedidoNoEncontradoException(int numeroMesaInvalida) {
        super("No existe ningun pedido activo registrado para la mesa #" + numeroMesaInvalida + ".");
        this.numeroMesaInvalida = numeroMesaInvalida;
    }

    public PedidoNoEncontradoException(int numeroMesaInvalida, String mensaje) {
        super(mensaje);
        this.numeroMesaInvalida = numeroMesaInvalida;
    }

    // Retorna el numero de mesa invalida para auditoria
    public int getNumeroMesaInvalida() {
        return numeroMesaInvalida;
    }
}