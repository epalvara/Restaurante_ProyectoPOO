package GestionDelMenu;

public class Postre extends Plato{
    
    private static final long serialVersionUID = 1L;

    // Constructor completo con disponibilidad explicita
    public Postre(String nombre, double precio, boolean disponible) {
        super(nombre, precio, disponible);
    }

    // Constructor sobrecargado (disponible por defecto)
    public Postre(String nombre, double precio) {
        super(nombre, precio);
    }
    
    //Override de la categoria de un plato con POSTRE
    @Override
    public CategoriaPlato getCategoria() {
        return CategoriaPlato.POSTRE;
    }
}
