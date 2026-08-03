package GestionDeMeseros;

import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.JOptionPane;
import GestionDeMesasYReservas.EstadoMesa;
import GestionDeMesasYReservas.Mesa;

public class MenuGestionDeMeseros {
    
    // Manejo de la ruta con java.nio.file.Path
    private final Path carpeta = Path.of("datos");
    private final Path archivo = carpeta.resolve("meseros.dat");
    
    // Lista de meseros registrados en el sistema
    private ArrayList<Mesero> meseros;

    // Lista de mesas del restaurante
    private ArrayList<Mesa> mesas;

    // Scanner para entrada de datos por consola
    private Scanner sc;

    // Constructor: recibe listas y sincroniza con el archivo .DAT al instanciarse
    public MenuGestionDeMeseros(ArrayList<Mesero> meseros, ArrayList<Mesa> mesas) {
        this.meseros = meseros;
        this.mesas = mesas;
        this.sc = new Scanner(System.in);

        cargarMeserosDesdeArchivo();
    }

    
    // ---------------- PERSISTENCIA CON JAVA.NIO.FILE ----------------
    @SuppressWarnings("unchecked")
    private void cargarMeserosDesdeArchivo() {
        if (!Files.exists(archivo)) {
            System.out.println("El archivo " + archivo + " todavia no existe. Se iniciara una lista vacia.");
            return;
        }

        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            ArrayList<Mesero> cargados = (ArrayList<Mesero>) entrada.readObject();
            this.meseros.clear();
            this.meseros.addAll(cargados);
            System.out.println("Meseros cargados correctamente desde " + archivo.toAbsolutePath());
        } catch (InvalidClassException e) {
            JOptionPane.showMessageDialog(null, "La version de la clase no es compatible: " + e.getMessage(), "Error de Version", JOptionPane.ERROR_MESSAGE);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "No se encontro la clase: " + e.getMessage(), "Error de Clase", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al leer el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarMeserosEnArchivo() {
        try {
            Files.createDirectories(carpeta);

            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
                salida.writeObject(meseros);
                System.out.println("Meseros guardados correctamente en " + archivo);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al guardar el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- MÉTODOS AUXILIARES DE BÚSQUEDA Y LECTURA ----------------

    private Mesero buscarMesero(String cedula) throws MeseroNoEncontradoException {
        for (Mesero m : meseros) {
            if (m.getCedula().equals(cedula)) {
                return m;
            }
        }
        throw new MeseroNoEncontradoException("No existe ningun mesero registrado con la cedula: " + cedula);
    }

    private boolean meseroExiste(String cedula) {
        for (Mesero m : meseros) {
            if (m.getCedula().equals(cedula)) return true;
        }
        return false;
    }

    private Mesa buscarMesaPorNumero(int numero) {
        for (Mesa mesa : mesas) {
            if (mesa.getNumero() == numero) {
                return mesa;
            }
        }
        return null;
    }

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
    
    // Inicia el menú principal de gestión de meseros
    public void iniciarMenu() {

        int opcion;

        do {

            // Menú de opciones
            System.out.println("\n===== GESTION DE MESEROS =====");
            System.out.println("1. Registrar mesero");
            System.out.println("2. Listar meseros");
            System.out.println("3. Asignar mesa");
            System.out.println("4. Retirar mesa");
            System.out.println("5. Mostrar carga del mesero");
            System.out.println("6. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            opcion = leerEntero();

            // Ejecución según opción seleccionada
            switch (opcion) {
                case 1:
                    registrarMesero();
                    break;

                case 2:
                    listarMeseros();
                    break;

                case 3:
                    asignarMesaAMesero();
                    break;

                case 4:
                    retirarMesaDeMesero();
                    break;

                case 5:
                    mostrarCargaMesero();
                    break;

                case 6:
                    System.out.println("Regresando al menu principal...");
                    break;

                default:
                    JOptionPane.showMessageDialog(null, "Opcion no valida. Ingrese un número entre 1 y 6.", "Opcion Invalida", JOptionPane.WARNING_MESSAGE);
            }
        } while (opcion != 6);
    }

    // ---------------- OPCIÓN 1: REGISTRAR MESERO ----------------
    private void registrarMesero() {
        try {
            System.out.print("Cedula (10 dígitos): ");
            String cedula = sc.nextLine().trim();

            System.out.print("Nombre y apellido: ");
            String nombre = sc.nextLine().trim();

            if (meseroExiste(cedula)) {
                throw new IllegalArgumentException("Ya existe un mesero registrado con ese número de cedula.");
            }

            // Instanciación limpia a través del constructor con herencia
            Mesero nuevoMesero = new Mesero(cedula, nombre);

            meseros.add(nuevoMesero);
            guardarMeserosEnArchivo();

            JOptionPane.showMessageDialog(null, "Mesero registrado y persistido exitosamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Mesero registrado correctamente.");

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Validacion", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 2: LISTAR MESEROS ----------------
    private void listarMeseros() {
        System.out.println("\n--- LISTA DE MESEROS REGISTRADOS ---");

        if (meseros.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No existen meseros registrados en el sistema.", "Lista Vacia", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        for (Mesero mesero : meseros) {
            System.out.println(
                "Cedula: " + mesero.getCedula() +
                " | Nombre: " + mesero.getNombre() +
                " | Mesas actuales: " + mesero.getCantidadMesasAsignadas() +
                " | Total mesas atendidas: " + mesero.getHistorialMesas().size() +
                " | Total personas atendidas: " + mesero.getPersonasAtendidas()
            );
        }
    }

    // ---------------- OPCIÓN 3: ASIGNAR MESA A MESERO ----------------
    private void asignarMesaAMesero() {
        try {
            System.out.print("Cedula del mesero: ");
            String cedula = sc.nextLine().trim();

            Mesero mesero = buscarMesero(cedula); // Lanza MeseroNoEncontradoException si no existe

            System.out.print("Numero de mesa: ");
            int numeroMesa = leerEntero();

            // Verifica que la mesa no esté asignada a otro mesero
            for (Mesero m : meseros) {
                for (Mesa mesaAsignada : m.getMesasAsignadas()) {
                    if (mesaAsignada.getNumero() == numeroMesa) {
                        throw new IllegalStateException("La mesa #" + numeroMesa + " ya esta asignada al mesero: " + m.getNombre());
                    }
                }
            }

            Mesa mesa = buscarMesaPorNumero(numeroMesa);
            if (mesa == null) {
                throw new IllegalArgumentException("La mesa numero " + numeroMesa + " no existe.");
            }

            int personas = mesa.getPersonasOcupando();
            if (personas <= 0) {
                throw new IllegalStateException("La mesa no tiene clientes sentados actualmente.");
            }

            // Asignación de la mesa
            mesero.asignarMesa(mesa);
            mesa.setEstado(EstadoMesa.OCUPADA);
            mesero.getHistorialMesas().add(mesa);
            mesero.incrementarPersonasAtendidas(personas);

            guardarMeserosEnArchivo();

            JOptionPane.showMessageDialog(null, "Mesa #" + numeroMesa + " asignada correctamente a " + mesero.getNombre(), "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Mesa asignada correctamente.");

        } catch (MeseroNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mesero No Encontrado", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Operación", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 4: RETIRAR MESA ----------------
    private void retirarMesaDeMesero() {
        try {
            System.out.print("Cedula del mesero: ");
            String cedula = sc.nextLine().trim();

            Mesero mesero = buscarMesero(cedula);

            System.out.print("Numero de la mesa a retirar: ");
            int numeroMesa = leerEntero();

            Mesa mesa = buscarMesaPorNumero(numeroMesa);
            if (mesa == null) {
                throw new IllegalArgumentException("La mesa numero " + numeroMesa + " no existe.");
            }

            if (!mesero.getMesasAsignadas().contains(mesa)) {
                throw new IllegalStateException("Esa mesa no esta asignada a este mesero.");
            }

            mesero.retirarMesa(mesa);
            guardarMeserosEnArchivo();

            JOptionPane.showMessageDialog(null, "Mesa #" + numeroMesa + " retirada correctamente de " + mesero.getNombre(), "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Mesa retirada del mesero correctamente.");

        } catch (MeseroNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mesero No Encontrado", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Operación", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 5: MOSTRAR CARGA DEL MESERO ----------------
    private void mostrarCargaMesero() {
        try {
            System.out.print("Cedula del mesero: ");
            String cedula = sc.nextLine().trim();

            Mesero mesero = buscarMesero(cedula);

            System.out.println("\n========== INFORMACION DEL MESERO ==========");
            System.out.println("Cedula: " + mesero.getCedula());
            System.out.println("Nombre: " + mesero.getNombre());
            System.out.println("Mesas asignadas: " + mesero.getCantidadMesasAsignadas());
            System.out.println("Personas atendidas: " + mesero.getPersonasAtendidas());

            if (mesero.getMesasAsignadas().isEmpty()) {
                System.out.println("No tiene mesas asignadas actualmente.");
            } else {
                System.out.println("\nMesas asignadas:");
                for (Mesa mesa : mesero.getMesasAsignadas()) {
                    System.out.println(mesa);
                }
            }

        } catch (MeseroNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mesero No Encontrado", JOptionPane.WARNING_MESSAGE);
        }
    }
}