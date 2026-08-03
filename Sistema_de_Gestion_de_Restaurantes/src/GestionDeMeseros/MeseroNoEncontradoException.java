package GestionDeMeseros;

public class MeseroNoEncontradoException extends Exception {
    public MeseroNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}