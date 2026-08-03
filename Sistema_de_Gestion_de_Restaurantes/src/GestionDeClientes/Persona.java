package GestionDeClientes;

import java.io.Serializable;

public abstract class Persona implements Serializable {
    
    private static final long serialVersionUID = 1L;

    // Atributos comunes para cualquier persona del sistema
    private String cedula;  // Identificación única (10 dígitos)
    private String nombre;  // Nombre completo (nombre y apellido)
    
    public Persona (String cedula, String  nombre) {
        setCedula(cedula);
        setNombre(nombre);
    }
    // Obtiene la cédula de la persona
    public String getCedula() {
        return cedula;
    }

    // Establece la cédula con validación
    public void setCedula(String cedula) {
        // Validación de null o vacío
        if (cedula == null || cedula.trim().isEmpty()) {
            throw new IllegalArgumentException("La cedula no puede ser nula o vacia.");
        }
        
        cedula = cedula.trim();

        // Validación de formato: exactamente 10 dígitos numéricos
        if (!cedula.matches("\\d{10}")) {
            throw new IllegalArgumentException("El numero de cedula ingresado debe contener 10 digitos numericos");
        }

        this.cedula = cedula;
    }

    // Obtiene el nombre de la persona
    public String getNombre() {
        return nombre;
    }

    // Establece el nombre con validación
    public void setNombre(String nombre) {
        // Validación de null o vacío
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo o vacío.");
        }
        
        nombre = nombre.trim();
        
        // Expresión regular: al menos dos palabras (nombre + apellido)
        String regex = "^[\\p{L}'-]+(\\s+[\\p{L}'-]+)+$"; //Patron de cadena que verifica que la cadena ingresada cumpla los requisitos

        if (!nombre.matches(regex)) {
            throw new IllegalArgumentException("Debe ingresar un nombre y un apellido).");
        }

        this.nombre = nombre;
    }

    // Representación en texto del objeto Persona
    @Override
    public String toString() {
        return "Cedula: " + cedula + ", Nombre: " + nombre;
    }

    // Hash basado en la cédula (identificador único)
    @Override
    public int hashCode() {
        return cedula != null ? cedula.hashCode() : 0;
    }

    // Dos personas son iguales si tienen la misma cédula y mismo tipo de clase
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Persona other = (Persona) obj;
        return cedula != null && cedula.equals(other.cedula);
    }
}