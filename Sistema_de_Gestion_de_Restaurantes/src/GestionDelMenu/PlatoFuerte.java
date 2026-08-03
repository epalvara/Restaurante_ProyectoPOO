package GestionDelMenu;

public class PlatoFuerte extends Plato{
    
    private static final long serialVersionUID = 1L;
    
    // Constructor completo con disponibilidad explicita
    public PlatoFuerte(String nombre, double precio, boolean disponible) {
        super(nombre, precio, disponible);
    }

    // Constructor sobrecargado (disponible por defecto)
    public PlatoFuerte(String nombre, double precio) {
        super(nombre, precio);
    }
    
    //Override de la categoria de un plato con PLATO_FUERTE
    @Override
    public CategoriaPlato getCategoria() {
        return CategoriaPlato.PLATO_FUERTE;
    }
}
