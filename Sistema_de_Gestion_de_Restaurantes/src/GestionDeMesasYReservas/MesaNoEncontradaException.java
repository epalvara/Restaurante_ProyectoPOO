package GestionDeMesasYReservas;

public class MesaNoEncontradaException extends Exception {
    public MesaNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}