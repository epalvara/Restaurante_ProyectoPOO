package GestionDeMesasYReservas;

import GestionDeMeseros.Mesero;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.JOptionPane;

public class MenuGestionDeMesasYReservas {

    // Manejo de la ruta con java.nio.file.Path
    private final Path carpeta = Path.of("datos");
    private final Path archivo = carpeta.resolve("mesas.dat");

    // Lista de mesas del restaurante
    private ArrayList<Mesa> mesas;

    // Lista de meseros disponibles en el sistema
    private ArrayList<Mesero> meseros;

    // Scanner para entrada de datos por consola
    private Scanner sc;

    // Constructor: recibe listas sincronizadas e inicia la carga desde el archivo .DAT
    public MenuGestionDeMesasYReservas(ArrayList<Mesa> mesas, ArrayList<Mesero> meseros) {
        this.mesas = mesas;
        this.meseros = meseros;
        this.sc = new Scanner(System.in);

        cargarMesasDesdeArchivo();
    }

    // ---------------- PERSISTENCIA CON JAVA.NIO.FILE ----------------

    @SuppressWarnings("unchecked")
    private void cargarMesasDesdeArchivo() {
        if (!Files.exists(archivo)) {
            System.out.println("El archivo " + archivo + " todavia no existe. Se iniciara una lista vacia.");
            return;
        }

        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            ArrayList<Mesa> cargadas = (ArrayList<Mesa>) entrada.readObject();
            this.mesas.clear();
            this.mesas.addAll(cargadas);
            System.out.println("Mesas cargadas correctamente desde " + archivo.toAbsolutePath());
        } catch (InvalidClassException e) {
            JOptionPane.showMessageDialog(null, "La version de la clase no es compatible: " + e.getMessage(), "Error de Version", JOptionPane.ERROR_MESSAGE);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "No se encontro la clase: " + e.getMessage(), "Error de Clase", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al leer el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarMesasEnArchivo() {
        try {
            Files.createDirectories(carpeta);

            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
                salida.writeObject(mesas);
                System.out.println("Mesas guardadas correctamente en " + archivo);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al guardar el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- MÉTODOS AUXILIARES DE BÚSQUEDA Y LECTURA ----------------

    // Busca una mesa por su numero o dispara MesaNoEncontradaException si no existe
    private Mesa buscarMesa(int numero) throws MesaNoEncontradaException {
        for (Mesa mesa : mesas) {
            if (mesa.getNumero() == numero) {
                return mesa;
            }
        }
        throw new MesaNoEncontradaException("La mesa numero " + numero + " no existe.");
    }

    // Comprueba existencia previa de una mesa
    private boolean mesaExiste(int numero) {
        for (Mesa mesa : mesas) {
            if (mesa.getNumero() == numero) {
                return true;
            }
        }
        return false;
    }

    // Lee números enteros con captura de formato invalido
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

    // Lee hora en formato HH:mm con validacion de tiempo
    private LocalTime leerHora() {
        while (true) {
            try {
                return LocalTime.parse(sc.nextLine().trim());
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(null, "Formato invalido. Use el formato HH:mm (ejemplo 14:30).", "Error de Formato", JOptionPane.ERROR_MESSAGE);
                System.out.print("Vuelva a ingresar la hora (HH:mm): ");
            }
        }
    }

    // Identifica que mesero tiene asignada actualmente una mesa
    private Mesero buscarMeseroPorMesa(Mesa mesa) {
        for (Mesero m : meseros) {
            if (m.getMesasAsignadas().contains(mesa)) {
                return m;
            }
        }
        return null;
    }

    // ---------------- LÓGICA DEL MENÚ PRINCIPAL ----------------

    public void iniciarMenu() {
        int opcion;

        do {
            System.out.println("\n===== GESTION DE MESAS Y RESERVAS =====");
            System.out.println("1. Registrar mesa");
            System.out.println("2. Mostrar mesas");
            System.out.println("3. Buscar mesa");
            System.out.println("4. Modificar mesa");
            System.out.println("5. Registrar reserva");
            System.out.println("6. Eliminar mesa");
            System.out.println("7. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1 -> registrarMesa();
                case 2 -> mostrarMesas();
                case 3 -> buscarMesaPorNumero();
                case 4 -> modificarMesa();
                case 5 -> registrarReserva();
                case 6 -> eliminarMesa();
                case 7 -> System.out.println("Regresando al menu principal...");
                default -> JOptionPane.showMessageDialog(null, "Opcion no valida. Ingrese un numero entre 1 y 7.", "Opcion Invalida", JOptionPane.WARNING_MESSAGE);
            }

        } while (opcion != 7);
    }

    // ---------------- OPCIÓN 1: REGISTRAR MESA ----------------
    private void registrarMesa() {
        try {
            System.out.print("Numero de mesa: ");
            int numero = leerEntero();

            if (mesaExiste(numero)) {
                throw new IllegalArgumentException("Ya existe una mesa registrada con el numero: " + numero);
            }

            Mesa nuevaMesa;
            if (numero > 10) {
                System.out.print("Capacidad personalizada: ");
                int capacidad = leerEntero();
                nuevaMesa = new Mesa(numero, capacidad);
            } else {
                nuevaMesa = new Mesa(numero);
                System.out.println("La mesa #" + numero + " se creo con capacidad predeterminada de " + nuevaMesa.getCapacidad() + " personas.");
            }

            mesas.add(nuevaMesa);
            guardarMesasEnArchivo();

            JOptionPane.showMessageDialog(null, "Mesa #" + numero + " registrada y persistida exitosamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Mesa registrada correctamente.");

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Validacion", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 2: MOSTRAR MESAS ----------------
    private void mostrarMesas() {
        System.out.println("\n--- LISTA DE MESAS REGISTRADAS ---");

        if (mesas.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No existen mesas registradas en el sistema.", "Lista Vacia", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        for (Mesa mesa : mesas) {
            System.out.println(mesa);
            if (mesa.getReservaActiva() != null) {
                System.out.println("   Reserva -> " + mesa.getReservaActiva());
            }
        }
    }

    // ---------------- OPCIÓN 3: BUSCAR MESA ----------------
    private void buscarMesaPorNumero() {
        try {
            System.out.print("Numero de mesa a buscar: ");
            int numero = leerEntero();

            Mesa mesa = buscarMesa(numero);

            String detalle = "MESA ENCONTRADA:\n\n" +
                             "• " + mesa.toString() + "\n" +
                             "• Personas Ocupando: " + mesa.getPersonasOcupando() + "\n" +
                             "• Reserva: " + (mesa.getReservaActiva() != null ? mesa.getReservaActiva() : "Sin reserva");

            JOptionPane.showMessageDialog(null, detalle, "Detalle de Mesa", JOptionPane.INFORMATION_MESSAGE);
            System.out.println(mesa);
            if (mesa.getReservaActiva() != null) {
                System.out.println("Reserva: " + mesa.getReservaActiva());
            }

        } catch (MesaNoEncontradaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mesa No Encontrada", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 4: MODIFICAR MESA ----------------
    private void modificarMesa() {
        try {
            System.out.print("Numero de mesa a modificar: ");
            int numero = leerEntero();

            Mesa mesa = buscarMesa(numero);

            System.out.println("\n===== MODIFICAR MESA #" + mesa.getNumero() + " =====");
            System.out.println("1. Cambiar capacidad");
            System.out.println("2. Cambiar estado a LIBRE (liberar mesa)");
            System.out.print("Seleccione una opcion: ");

            int op = leerEntero();

            switch (op) {
                case 1 -> {
                    System.out.print("Nueva capacidad: ");
                    int nuevaCapacidad = leerEntero();
                    mesa.setCapacidad(nuevaCapacidad);
                    guardarMesasEnArchivo();
                    JOptionPane.showMessageDialog(null, "Capacidad actualizada correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
                    System.out.println("Capacidad actualizada.");
                }

                case 2 -> {
                    mesa.setEstado(EstadoMesa.LIBRE);
                    mesa.setPersonasOcupando(0);
                    mesa.setReservaActiva(null);
                    mesa.setClienteActual(null);

                    Mesero mesero = buscarMeseroPorMesa(mesa);
                    if (mesero != null) {
                        mesero.retirarMesa(mesa);
                    }

                    guardarMesasEnArchivo();
                    JOptionPane.showMessageDialog(null, "Mesa #" + numero + " liberada correctamente.", "Exito", JOptionPane.INFORMATION_MESSAGE);
                    System.out.println("Mesa liberada correctamente.");
                }

                default -> JOptionPane.showMessageDialog(null, "Opcion no valida.", "Opcion Invalida", JOptionPane.WARNING_MESSAGE);
            }

        } catch (MesaNoEncontradaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mesa No Encontrada", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Operacion", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 5: REGISTRAR RESERVA ----------------
    private void registrarReserva() {
        try {
            System.out.print("Numero de mesa a reservar: ");
            int numero = leerEntero();

            Mesa mesa = buscarMesa(numero);

            // Control de conflicto de disponibilidad con MesaOcupadaException
            if (mesa.estaOcupada() || mesa.estaReservada()) {
                throw new MesaOcupadaException(numero);
            }

            System.out.print("Cantidad de personas del grupo: ");
            int personas = leerEntero();

            // Control de aforo permitido con ExcesoAforoException
            if (personas > mesa.getCapacidad()) {
                throw new ExcesoAforoException(mesa.getCapacidad(), personas);
            }

            System.out.print("Nombre del cliente: ");
            String nombreCliente = sc.nextLine().trim();

            System.out.print("Hora de llegada (HH:mm): ");
            LocalTime horaLlegada = leerHora();

            Reserva reserva = new Reserva(nombreCliente, horaLlegada);
            mesa.setReservaActiva(reserva);

            guardarMesasEnArchivo();

            JOptionPane.showMessageDialog(null, "Reserva registrada exitosamente para la mesa #" + numero, "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Reserva registrada correctamente.");

        } catch (MesaNoEncontradaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mesa No Encontrada", JOptionPane.WARNING_MESSAGE);
        } catch (MesaOcupadaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mesa No Disponible", JOptionPane.WARNING_MESSAGE);
        } catch (ExcesoAforoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage() + "\nCapacidad permitteda: " + e.getCapacidadMesa() + " | Intentados: " + e.getClientesIntentados(), "Exceso de Aforo", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Validacion", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 6: ELIMINAR MESA ----------------
    private void eliminarMesa() {
        try {
            System.out.print("Numero de mesa a eliminar: ");
            int numero = leerEntero();

            Mesa mesa = buscarMesa(numero);

            Mesero mesero = buscarMeseroPorMesa(mesa);
            if (mesero != null) {
                mesero.retirarMesa(mesa);
            }

            mesas.remove(mesa);
            guardarMesasEnArchivo();

            JOptionPane.showMessageDialog(null, "Mesa #" + numero + " eliminada exitosamente del sistema.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Mesa eliminada correctamente.");

        } catch (MesaNoEncontradaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mesa No Encontrada", JOptionPane.WARNING_MESSAGE);
        }
    }
}