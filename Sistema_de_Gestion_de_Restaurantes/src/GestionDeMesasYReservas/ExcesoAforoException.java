package GestionDeMesasYReservas;

public class ExcesoAforoException extends Exception {

    private static final long serialVersionUID = 1L;

    // Atributos para auditoria de capacidad y clientes intentados
    private int capacidadMesa;
    private int clientesIntentados;

    public ExcesoAforoException(int capacidadMesa, int clientesIntentados) {
        super("El grupo de comensales (" + clientesIntentados + ") excede la capacidad maxima de la mesa (" + capacidadMesa + ").");
        this.capacidadMesa = capacidadMesa;
        this.clientesIntentados = clientesIntentados;
    }

    public ExcesoAforoException(int capacidadMesa, int clientesIntentados, String mensaje) {
        super(mensaje);
        this.capacidadMesa = capacidadMesa;
        this.clientesIntentados = clientesIntentados;
    }

    // Retorna la capacidad maxima de la mesa
    public int getCapacidadMesa() {
        return capacidadMesa;
    }

    // Retorna la cantidad de clientes que se intento asignar
    public int getClientesIntentados() {
        return clientesIntentados;
    }
}