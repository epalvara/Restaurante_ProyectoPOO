package GestionDeClientes;

import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Scanner;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import GestionDeMesasYReservas.EstadoMesa;
import GestionDeMesasYReservas.Mesa;

public class MenuGestionDeClientes {
    // Rutas con Path.of y resolve
    private final Path carpeta = Path.of("datos");
    private final Path archivo = carpeta.resolve("clientes.dat");

    // Lista de clientes registrados en el sistema
    private ArrayList<Cliente> clientes;

    // Lista de mesas disponibles del restaurante
    private ArrayList<Mesa> mesas;

    // Scanner para entrada de datos por consola
    private Scanner sc;

    // Constructor: recibe las listas existentes de clientes y mesas
    public MenuGestionDeClientes(ArrayList<Cliente> clientes, ArrayList<Mesa> mesas) {
        this.clientes = clientes;
        this.mesas = mesas;
        this.sc = new Scanner(System.in);
        
        cargarClientesDesdeArchivo();
    }
    
    // ---------------- PERSISTENCIA CON JAVA.NIO.FILE ----------------
    @SuppressWarnings("unchecked")
    private void cargarClientesDesdeArchivo() {
        // Validación de existencia de archivo usando Files.exists
        if (!Files.exists(archivo)) {
            System.out.println("El archivo " + archivo + " todavia no existe. Se iniciara una lista vacia.");
            return;
        }

        // Lectura usando Files.newInputStream en bloque try-with-resources
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            ArrayList<Cliente> cargados = (ArrayList<Cliente>) entrada.readObject();
            this.clientes.clear();
            this.clientes.addAll(cargados);
            System.out.println("Clientes cargados correctamente desde " + archivo.toAbsolutePath());
        } catch (InvalidClassException e) {
            JOptionPane.showMessageDialog(null, "La version de la clase no es compatible: " + e.getMessage(), "Error de Version", JOptionPane.ERROR_MESSAGE);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "No se encontro la clase: " + e.getMessage(), "Error de Clase", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al leer el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void guardarClientesEnArchivo() {
        try {
            // Creación del directorio 'datos' si aún no existe en el proyecto
            Files.createDirectories(carpeta);

            // Escritura usando Files.newOutputStream en bloque try-with-resources
            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
                salida.writeObject(clientes);
                System.out.println("Clientes guardados correctamente en " + archivo);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al guardar el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // ---------------- MÉTODOS AUXILIARES DE BÚSQUEDA Y LECTURA ----------------
    
    private Cliente buscarCliente (String cedula) throws ClienteNoEncontradoException {
        for (Cliente c: clientes) {
            if (c.getCedula().equals(cedula)) {
                return c;
            }
        }
        throw new ClienteNoEncontradoException("No existen ningun cliente registrado con la cedula: " + cedula);
    }
    
    // Verificación de existencia previa para evitar duplicados en la base de datos
    private boolean clienteExiste(String cedula, String telefono, String correo) {
        for (Cliente c : clientes) {
            if (c.getCedula().equals(cedula)) return true;
            if (c.getTelefono().equals(telefono)) return true;
            if (c.getCorreoElectronico().equalsIgnoreCase(correo)) return true;
        }
        return false;
    }
    
    // Método robusto para leer números por consola sin romper la ejecución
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
    
    // Inicia el menú principal de gestión de clientes
    public void iniciarMenu() {

        int opcion;

        do {
            // Menú de opciones
            System.out.println("\n===== GESTION DE CLIENTES =====");
            System.out.println("1. Registrar cliente");
            System.out.println("2. Sentar Cliente");
            System.out.println("3. Listar Cliente");
            System.out.println("4. Buscar cliente por cedula");
            System.out.println("5. Verificar descuento disponible");
            System.out.println("6. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            opcion = leerEntero();

            // Ejecuta la opción seleccionada
            switch (opcion) {
                case 1:
                    registrarCliente();
                    break;
                case 2:
                    sentarCliente();
                    break;
                case 3:
                    listarClientes();
                    break;
                case 4:
                    buscarClientePorCedula();
                    break;
                case 5:
                    verificarDescuentoCliente();
                    break;
                case 6:
                    System.out.println("Regresando al menu principal...");
                    break;
                default:
                    JOptionPane.showMessageDialog(null, "Opcion no valida. Ingrese un numero entre 1 y 6.", "Opcion Invalida", JOptionPane.WARNING_MESSAGE);
            }
        } while (opcion != 6);
    }

    // ---------------- OPCIÓN 1: REGISTRAR CLIENTE ----------------
    private void registrarCliente() {
        try {
            // Captura de datos del cliente
            System.out.print("Cedula (10 digitos): ");
            String cedula = sc.nextLine().trim();

            System.out.print("Nombre y apellido: ");
            String nombre = sc.nextLine().trim();

            System.out.print("Telefono (10 digitos): ");
            String telefono = sc.nextLine().trim();

            System.out.print("Correo electronico: ");
            String correo = sc.nextLine().trim();
            
            // Validación de duplicados
            if (clienteExiste(cedula, telefono, correo)) {
                throw new IllegalArgumentException("Ya existe un cliente registrado con esa cedula, telefono o correo.");
            }
            
            // Instanciación limpia a través del constructor con herencia
            Cliente nuevoCliente = new Cliente(cedula, nombre, telefono, correo, 0, 0);

            clientes.add(nuevoCliente);
            guardarClientesEnArchivo(); // Guardado automático en datos/clientes.dat

            JOptionPane.showMessageDialog(null, "Cliente registrado y persistido exitosamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Cliente registrado correctamente.");
        } catch (IllegalArgumentException e) {
            // Manejo de errores de validación en setters
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 2: SENTAR CLIENTE EN MESA ----------------
    private void sentarCliente() {
        try {
            System.out.print("Cedula del cliente: ");
            String cedula = sc.nextLine().trim();

            Cliente cliente = buscarCliente(cedula); // Lanza ClienteNoEncontradoException si no existe

            System.out.print("Numero de mesa: ");
            int numeroMesa = leerEntero();

            Mesa mesa = null;
            for (Mesa m : mesas) {
                if (m.getNumero() == numeroMesa) {
                    mesa = m;
                    break;
                }
            }

            if (mesa == null) {
                throw new IllegalArgumentException("La mesa numero " + numeroMesa + " no existe.");
            }

            if (mesa.getEstado() == EstadoMesa.OCUPADA) {
                throw new IllegalStateException("La mesa numero " + numeroMesa + " ya se encuentra ocupada.");
            }

            System.out.print("Cantidad de personas: ");
            int personas = leerEntero();

            if (personas <= 0 || personas > mesa.getCapacidad()) {
                throw new IllegalArgumentException("La cantidad de personas excede la capacidad maxima de la mesa (" + mesa.getCapacidad() + ").");
            }

            // Asignación de estado
            mesa.setEstado(EstadoMesa.OCUPADA);
            mesa.setPersonasOcupando(personas);
            mesa.setClienteActual(cliente);

            // Incremento de visitas y actualización del archivo binario
            cliente.incrementarVisitas();
            guardarClientesEnArchivo();

            JOptionPane.showMessageDialog(null, "Cliente sentado correctamente en la mesa #" + numeroMesa, "Éxito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Cliente sentado en la mesa.");

        } catch (ClienteNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Cliente No Encontrado", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Operación", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 3: LISTAR CLIENTES ----------------
    private void listarClientes() {
        System.out.println("\n--- LISTA DE CLIENTES REGISTRADOS ---");

        if (clientes.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay clientes registrados en la base de datos.", "Lista Vacía", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        for (Cliente c : clientes) {
            System.out.println(c);
        }
    }

    // ---------------- OPCIÓN 4: BUSCAR CLIENTE POR CÉDULA ----------------
    private void buscarClientePorCedula() {
        try {
            System.out.print("Ingrese cedula a buscar: ");
            String cedula = sc.nextLine().trim();

            Cliente cliente = buscarCliente(cedula);

            String reporte = "CLIENTE ENCONTRADO:\n\n" +
                             "• Cédula: " + cliente.getCedula() + "\n" +
                             "• Nombre: " + cliente.getNombre() + "\n" +
                             "• Teléfono: " + cliente.getTelefono() + "\n" +
                             "• Correo: " + cliente.getCorreoElectronico() + "\n" +
                             "• Visitas al mes: " + cliente.getVisitasMes() + "\n" +
                             "• Descuentos acumulados: " + cliente.getDescuentosDisponibles();

            JOptionPane.showMessageDialog(null, reporte, "Resultado de Búsqueda", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Cliente encontrado:\n" + cliente);

        } catch (ClienteNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Sin Resultados", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 5: VERIFICAR DESCUENTO ----------------
    private void verificarDescuentoCliente() {
        try {
            System.out.print("Cedula del cliente: ");
            String cedula = sc.nextLine().trim();

            Cliente cliente = buscarCliente(cedula);

            if (cliente.tieneDescuentoDisponible()) {
                JOptionPane.showMessageDialog(null, "El cliente " + cliente.getNombre() + " cuenta con " + cliente.getDescuentosDisponibles() + " descuento(s) disponible(s).", "Estado de Descuentos", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "El cliente " + cliente.getNombre() + " no tiene descuentos acumulados actualmente.", "Estado de Descuentos", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (ClienteNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Cliente No Encontrado", JOptionPane.WARNING_MESSAGE);
        }
    }
}