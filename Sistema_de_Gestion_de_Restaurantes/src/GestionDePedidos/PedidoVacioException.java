package GestionDePedidos;

public class PedidoVacioException extends Exception {

    private static final long serialVersionUID = 1L;

    // Atributo requerido para auditoria
    private int numeroMesaVacia;

    public PedidoVacioException(int numeroMesaVacia) {
        super("El pedido de la mesa #" + numeroMesaVacia + " no tiene ningun plato registrado.");
        this.numeroMesaVacia = numeroMesaVacia;
    }

    public PedidoVacioException(int numeroMesaVacia, String mensaje) {
        super(mensaje);
        this.numeroMesaVacia = numeroMesaVacia;
    }

    // Retorna el numero de mesa vacia para auditoria
    public int getNumeroMesaVacia() {
        return numeroMesaVacia;
    }
}