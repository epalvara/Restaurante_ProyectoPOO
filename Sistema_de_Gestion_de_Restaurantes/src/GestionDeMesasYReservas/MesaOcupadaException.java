package GestionDeMesasYReservas;

public class MesaOcupadaException extends Exception {

    private static final long serialVersionUID = 1L;

    // Atributo para auditoria del numero de mesa en conflicto
    private int numeroMesaConflicto;

    public MesaOcupadaException(int numeroMesaConflicto) {
        super("La mesa numero " + numeroMesaConflicto + " se encuentra en estado OCUPADA o RESERVADA.");
        this.numeroMesaConflicto = numeroMesaConflicto;
    }

    public MesaOcupadaException(int numeroMesaConflicto, String mensaje) {
        super(mensaje);
        this.numeroMesaConflicto = numeroMesaConflicto;
    }

    // Retorna el numero de mesa que genero el conflicto
    public int getNumeroMesaConflicto() {
        return numeroMesaConflicto;
    }
}