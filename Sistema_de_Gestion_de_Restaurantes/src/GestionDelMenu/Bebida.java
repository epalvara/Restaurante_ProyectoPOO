package GestionDelMenu;

public class Bebida extends Plato{
    
    private static final long serialVersionUID = 1L;

    // Constructor completo con disponibilidad explicita
    public Bebida(String nombre, double precio, boolean disponible) {
        super(nombre, precio, disponible);
    }

    // Constructor sobrecargado (disponible por defecto)
    public Bebida(String nombre, double precio) {
        super(nombre, precio);
    }
    
    //Override de la categoria de plato con BEBIDA
      @Override
    public CategoriaPlato getCategoria() {
        return CategoriaPlato.BEBIDA;
    }
}
