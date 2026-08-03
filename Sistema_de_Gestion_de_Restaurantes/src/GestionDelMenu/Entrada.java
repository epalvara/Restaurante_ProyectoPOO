package GestionDelMenu;

public class Entrada extends Plato{
    
    private static final long serialVersionUID = 1L;
    
    // Constructor completo con disponibilidad explicita
    public Entrada(String nombre, double precio, boolean disponible) {
        super(nombre, precio, disponible);
    }
    
    // Constructor sobrecargado (disponible por defecto)
    public Entrada(String nombre, double precio) {
        super(nombre, precio);
    }
    
    //Override de la categoria de un plto con ENTRADA
    @Override
    public CategoriaPlato getCategoria() {
        return CategoriaPlato.ENTRADA;
    }
}
