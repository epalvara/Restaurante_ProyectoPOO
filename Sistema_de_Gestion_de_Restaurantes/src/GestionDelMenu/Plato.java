package GestionDelMenu;

import java.io.Serializable;
import java.util.Objects;

public abstract class Plato implements Serializable {
    
    private static final long serialVersionUID = 1L;

    // Nombre del plato (identificador principal)
    protected String nombre;

    // Precio del plato
    protected double precio;

    // Indica si el plato está disponible para ser pedido
    protected boolean disponible;

    // Constructor completo con validación mediante setters
    public Plato(String nombre, double precio, boolean disponible) {
        setNombre(nombre);
        setPrecio(precio);
        setDisponibilidad(disponible);
    }
    
    // Sobrecarga de constructor: por defecto todo plato nuevo nace disponible
    public Plato(String nombre, double precio) {
        this(nombre, precio, true);
    }

    // Retorna el nombre del plato
    public String getNombre() {
        return nombre;
    }

    // Asigna el nombre del plato con validación
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo o vacio.");
        }
        
        this.nombre = nombre.trim();
    }

    // Retorna el precio del plato
    public double getPrecio() {
        return precio;
    }

    // Asigna el precio del plato con validación (no puede ser negativo)
    public void setPrecio(double precio) {
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        
        this.precio = precio;
    }

    // Retorna si el plato está disponible o no
    public boolean isDisponibilidad() {
        return disponible;
    }

    // Cambia el estado de disponibilidad del plato
    // Mantiene compatibilidad con getter previo
    public boolean getDisponibilidad() {
        return disponible;
    }

    // Cambia el estado de disponibilidad del plato
    public void setDisponibilidad(boolean disponible) {
        this.disponible = disponible;
    }

    // Método abstracto: cada tipo de plato define su propia categoría
    public abstract CategoriaPlato getCategoria();

    // Representación en texto del plato (útil para mostrar en consola)
    @Override
    public String toString() {
        return "Nombre: " + nombre +
                ", Precio: " + precio +
                ", Disponible: " + disponible +
                ", Categoria: " + getCategoria();
    }

    // Hash basado en el nombre (identificador lógico del plato)
    // Genera el hash code ignorando mayúsculas y minúsculas para mantener consistencia
    @Override
    public int hashCode() {
        return Objects.hash(nombre != null ? nombre.toLowerCase() : 0);
    }

    // Dos platos son iguales si sus nombres coinciden (sin importar mayúsculas)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Plato other = (Plato) obj;
        return nombre != null && nombre.equalsIgnoreCase(other.nombre);
    }
}