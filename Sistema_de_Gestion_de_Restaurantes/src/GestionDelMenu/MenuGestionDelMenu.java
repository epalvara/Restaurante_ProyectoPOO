package GestionDelMenu;

import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.JOptionPane;

public class MenuGestionDelMenu {
    
    // Manejo de la ruta con java.nio.file.Path
    private final Path carpeta = Path.of("datos");
    private final Path archivo = carpeta.resolve("menu.dat");

    // Lista donde se almacenan todos los platos del sistema
    private ArrayList<Plato> platos;

    // Scanner para leer datos ingresados por el usuario en consola
    private Scanner sc;

    // Constructor: recibe la lista de platos compartida del sistema
    public MenuGestionDelMenu(ArrayList<Plato> platos) {
        this.platos = platos;
        this.sc = new Scanner(System.in);
        
        cargarMenuDesdeArchivo();
    }
    
    // ---------------- PERSISTENCIA CON JAVA.NIO.FILE ----------------

    @SuppressWarnings("unchecked")
    private void cargarMenuDesdeArchivo() {
        if (!Files.exists(archivo)) {
            System.out.println("El archivo " + archivo + " todavia no existe. Se iniciara una lista vacia.");
            return;
        }

        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            ArrayList<Plato> cargados = (ArrayList<Plato>) entrada.readObject();
            this.platos.clear();
            this.platos.addAll(cargados);
            System.out.println("Menu cargado correctamente desde " + archivo.toAbsolutePath());
        } catch (InvalidClassException e) {
            JOptionPane.showMessageDialog(null, "La version de la clase no es compatible: " + e.getMessage(), "Error de Version", JOptionPane.ERROR_MESSAGE);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "No se encontro la clase: " + e.getMessage(), "Error de Clase", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al leer el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarMenuEnArchivo() {
        try {
            Files.createDirectories(carpeta);

            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
                salida.writeObject(platos);
                System.out.println("Menu guardado correctamente en " + archivo);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al guardar el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- MÉTODOS AUXILIARES DE BÚSQUEDA Y LECTURA ----------------

    // Busca un plato por su nombre (dispara excepción personalizada si no existe)
    private Plato buscarPlato(String nombre) throws PlatoNoEncontradoException {
        for (Plato plato : platos) {
            if (plato.getNombre().equalsIgnoreCase(nombre.trim())) {
                return plato;
            }
        }
        throw new PlatoNoEncontradoException("No existe ningun plato registrado con el nombre: " + nombre);
    }

    // Comprueba si un plato ya existe para evitar duplicados
    private boolean platoExiste(String nombre) {
        for (Plato plato : platos) {
            if (plato.getNombre().equalsIgnoreCase(nombre.trim())) {
                return true;
            }
        }
        return false;
    }

    // Lee números enteros de forma segura
    private int leerEntero() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Debe ingresar un numero entero valido.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
                System.out.print("Vuelva a ingresar el numero: ");
            }
        }
    }

    // Lee números decimales de forma segura
    private double leerDouble() {
        while (true) {
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Debe ingresar un numero decimal valido.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
                System.out.print("Vuelva a ingresar el precio: ");
            }
        }
    }
    
    // Método principal del menú de gestión del menú (CRUD de platos)
    public void iniciarMenu() {

        int opcion;

        do {
            // Menú principal de opciones
            System.out.println("\n===== GESTION DEL MENU =====");
            System.out.println("1. Registrar plato");
            System.out.println("2. Mostrar platos");
            System.out.println("3. Buscar plato");
            System.out.println("4. Modificar plato");
            System.out.println("5. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1 -> registrarPlato();
                case 2 -> mostrarPlatos();
                case 3 -> buscarPlato();
                case 4 -> modificarPlato();
                case 5 -> System.out.println("Regresando...");
                default -> JOptionPane.showMessageDialog(null, "Opcion no valida. Ingrese un numero entre 1 y 5.", "Opcion Invalida", JOptionPane.WARNING_MESSAGE);
            }

        } while (opcion != 5);
    }

    // ---------------- OPCIÓN 1: REGISTRAR PLATO ----------------
    private void registrarPlato() {
        try {
            System.out.println("\nTipo de plato:");
            System.out.println("1. Entrada");
            System.out.println("2. Plato fuerte");
            System.out.println("3. Postre");
            System.out.println("4. Bebida");
            System.out.print("Seleccione: ");

            int tipo = leerEntero();

            if (tipo < 1 || tipo > 4) {
                throw new IllegalArgumentException("Tipo de plato invalido.");
            }

            System.out.print("Nombre del plato: ");
            String nombre = sc.nextLine().trim();

            if (platoExiste(nombre)) {
                throw new IllegalArgumentException("Ya existe un plato registrado con ese nombre.");
            }

            System.out.print("Precio: ");
            double precio = leerDouble();

            System.out.print("Disponible (true/false): ");
            boolean disponible = Boolean.parseBoolean(sc.nextLine().trim());

            // Instanciación directa según el tipo seleccionado
            Plato nuevoPlato = switch (tipo) {
                case 1 -> new Entrada(nombre, precio, disponible);
                case 2 -> new PlatoFuerte(nombre, precio, disponible);
                case 3 -> new Postre(nombre, precio, disponible);
                case 4 -> new Bebida(nombre, precio, disponible);
                default -> throw new IllegalArgumentException("Tipo invalido.");
            };

            platos.add(nuevoPlato);
            guardarMenuEnArchivo();

            JOptionPane.showMessageDialog(null, "Plato registrado y persistido exitosamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Plato registrado correctamente.");

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Validacion", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 2: MOSTRAR PLATOS ----------------
    private void mostrarPlatos() {
        System.out.println("\n--- LISTA DE PLATOS DEL MENU ---");

        if (platos.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay platos registrados en la base de datos.", "Lista Vacia", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        for (Plato plato : platos) {
            System.out.println(plato);
        }
    }

    // ---------------- OPCIÓN 3: BUSCAR PLATO ----------------
    private void buscarPlato() {
        try {
            System.out.print("Nombre del plato a buscar: ");
            String nombre = sc.nextLine().trim();

            Plato plato = buscarPlato(nombre);

            String reporte = "PLATO ENCONTRADO:\n\n" +
                             "• Nombre: " + plato.getNombre() + "\n" +
                             "• Categoria: " + plato.getCategoria() + "\n" +
                             "• Precio: $" + plato.getPrecio() + "\n" +
                             "• Disponible: " + (plato.isDisponibilidad() ? "Si" : "No");

            JOptionPane.showMessageDialog(null, reporte, "Detalle del Plato", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Plato encontrado:\n" + plato);

        } catch (PlatoNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Busqueda Sin Resultados", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 4: MODIFICAR / ELIMINAR PLATO ----------------
    private void modificarPlato() {
        try {
            System.out.print("Nombre del plato a modificar: ");
            String nombre = sc.nextLine().trim();

            Plato plato = buscarPlato(nombre);

            int op;

            do {
                System.out.println("\n===== MODIFICAR PLATO: " + plato.getNombre() + " =====");
                System.out.println("1. Cambiar nombre");
                System.out.println("2. Cambiar precio");
                System.out.println("3. Cambiar disponibilidad");
                System.out.println("4. Eliminar plato");
                System.out.println("5. Salir");
                System.out.print("Seleccione: ");

                op = leerEntero();

                switch (op) {
                    case 1 -> {
                        System.out.print("Nuevo nombre: ");
                        String nuevoNombre = sc.nextLine().trim();

                        if (!nuevoNombre.equalsIgnoreCase(plato.getNombre()) && platoExiste(nuevoNombre)) {
                            JOptionPane.showMessageDialog(null, "Ya existe otro plato con ese nombre.", "Error de Validacion", JOptionPane.ERROR_MESSAGE);
                        } else {
                            plato.setNombre(nuevoNombre);
                            guardarMenuEnArchivo();
                            JOptionPane.showMessageDialog(null, "Nombre actualizado correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }

                    case 2 -> {
                        System.out.print("Nuevo precio: ");
                        plato.setPrecio(leerDouble());
                        guardarMenuEnArchivo();
                        JOptionPane.showMessageDialog(null, "Precio actualizado correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
                    }

                    case 3 -> {
                        System.out.print("Nuevo estado de disponibilidad (true/false): ");
                        plato.setDisponibilidad(Boolean.parseBoolean(sc.nextLine().trim()));
                        guardarMenuEnArchivo();
                        JOptionPane.showMessageDialog(null, "Disponibilidad actualizada correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
                    }

                    case 4 -> {
                        platos.remove(plato);
                        guardarMenuEnArchivo();
                        JOptionPane.showMessageDialog(null, "Plato eliminado correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
                        System.out.println("Plato eliminado.");
                        op = 5;
                    }

                    case 5 -> System.out.println("Saliendo del submenus...");

                    default -> JOptionPane.showMessageDialog(null, "Opcion no valida.", "Opcion Invalida", JOptionPane.WARNING_MESSAGE);
                }

            } while (op != 5);

        } catch (PlatoNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Plato No Encontrado", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Operacion", JOptionPane.ERROR_MESSAGE);
        }
    }
}