package GestionDePedidos;

import GestionDeClientes.Cliente;
import GestionDeMesasYReservas.EstadoMesa;
import GestionDeMesasYReservas.Mesa;
import GestionDeMesasYReservas.MesaNoEncontradaException;
import GestionDeMeseros.Mesero;
import GestionDelMenu.Plato;
import GestionDelMenu.PlatoNoEncontradoException;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.JOptionPane;

public class MenuGestionDePedidos {

    // Manejo de la ruta con java.nio.file.Path
    private final Path carpeta = Path.of("datos");
    private final Path archivo = carpeta.resolve("pedidos.dat");

    // Estructuras de datos compartidas
    private ArrayList<Pedido> pedidos;
    private ArrayList<Cliente> clientes;
    private ArrayList<Mesero> meseros;
    private ArrayList<Mesa> mesas;
    private ArrayList<Plato> platos;

    // Scanner para entrada por consola
    private Scanner sc;

    // Contador secuencial para IDs de pedidos
    private int contadorPedidos = 1;

    // Constructor: sincroniza datos y carga persitencia .DAT
    public MenuGestionDePedidos(ArrayList<Pedido> pedidos,
                                ArrayList<Cliente> clientes,
                                ArrayList<Mesero> meseros,
                                ArrayList<Mesa> mesas,
                                ArrayList<Plato> platos) {

        this.pedidos = pedidos;
        this.clientes = clientes;
        this.meseros = meseros;
        this.mesas = mesas;
        this.platos = platos;
        this.sc = new Scanner(System.in);

        cargarPedidosDesdeArchivo();
        sincronizarContadorPedidos();
    }

    // ---------------- PERSISTENCIA CON JAVA.NIO.FILE ----------------

    @SuppressWarnings("unchecked")
    private void cargarPedidosDesdeArchivo() {
        if (!Files.exists(archivo)) {
            System.out.println("El archivo " + archivo + " todavia no existe. Se iniciara una lista vacia.");
            return;
        }

        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            ArrayList<Pedido> cargados = (ArrayList<Pedido>) entrada.readObject();
            this.pedidos.clear();
            this.pedidos.addAll(cargados);
            System.out.println("Pedidos cargados correctamente desde " + archivo.toAbsolutePath());
        } catch (InvalidClassException e) {
            JOptionPane.showMessageDialog(null, "La version de la clase no es compatible: " + e.getMessage(), "Error de Version", JOptionPane.ERROR_MESSAGE);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "No se encontro la clase: " + e.getMessage(), "Error de Clase", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al leer el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarPedidosEnArchivo() {
        try {
            Files.createDirectories(carpeta);

            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
                salida.writeObject(pedidos);
                System.out.println("Pedidos guardados correctamente en " + archivo);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al guardar el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Sincroniza el ID correlativo segun los pedidos existentes al iniciar
    private void sincronizarContadorPedidos() {
        int max = 0;
        for (Pedido p : pedidos) {
            if (p.getNumeroPedido() != null && p.getNumeroPedido().startsWith("P")) {
                try {
                    int num = Integer.parseInt(p.getNumeroPedido().substring(1));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        this.contadorPedidos = max + 1;
    }

    // ---------------- MÉTODOS AUXILIARES DE BÚSQUEDA Y LECTURA ----------------

    // Busca una mesa o lanza MesaNoEncontradaException
    private Mesa buscarMesa(int numero) throws MesaNoEncontradaException {
        for (Mesa m : mesas) {
            if (m.getNumero() == numero) {
                return m;
            }
        }
        throw new MesaNoEncontradaException("La mesa numero " + numero + " no existe.");
    }

    // Busca un pedido por mesa o lanza PedidoNoEncontradoException
    private Pedido buscarPedidoPorMesa(Mesa mesa) throws PedidoNoEncontradoException {
        for (Pedido p : pedidos) {
            if (p.getMesa().equals(mesa) && p.getEstado() != EstadoPedido.PAGADO && p.getEstado() != EstadoPedido.CANCELADO) {
                return p;
            }
        }
        throw new PedidoNoEncontradoException(mesa.getNumero());
    }

    // Busca un plato por su nombre o lanza PlatoNoEncontradoException
    private Plato buscarPlato(String nombre) throws PlatoNoEncontradoException {
        for (Plato plato : platos) {
            if (plato.getNombre().equalsIgnoreCase(nombre.trim())) {
                return plato;
            }
        }
        throw new PlatoNoEncontradoException("No existe ningun plato en el menu con el nombre: " + nombre);
    }

    // Busca el mesero que atiende una mesa
    private Mesero buscarMeseroPorMesa(Mesa mesa) {
        for (Mesero m : meseros) {
            if (m.getMesasAsignadas().contains(mesa)) {
                return m;
            }
        }
        return null;
    }

    // Lee enteros de consola con validacion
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

    // ---------------- LÓGICA DEL MENÚ DE OPCIONES ----------------

    public void iniciarMenu() {
        int opcion;

        do {
            System.out.println("\n===== GESTION DE PEDIDOS =====");
            System.out.println("1. Registrar pedido");
            System.out.println("2. Editar pedido");
            System.out.println("3. Mostrar pedidos activos");
            System.out.println("4. Buscar pedido por mesa");
            System.out.println("5. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1 -> registrarPedido();
                case 2 -> editarPedido();
                case 3 -> mostrarPedidosActivos();
                case 4 -> mostrarPedidosPorMesa();
                case 5 -> System.out.println("Regresando al menu principal...");
                default -> JOptionPane.showMessageDialog(null, "Opcion no valida. Ingrese un numero entre 1 y 5.", "Opcion Invalida", JOptionPane.WARNING_MESSAGE);
            }

        } while (opcion != 5);
    }

    // ---------------- OPCIÓN 1: REGISTRAR PEDIDO ----------------
    private void registrarPedido() {
        try {
            System.out.print("Numero de mesa para el pedido: ");
            int numeroMesa = leerEntero();

            Mesa mesa = buscarMesa(numeroMesa);

            if (mesa.getEstado() != EstadoMesa.OCUPADA) {
                throw new IllegalStateException("La mesa #" + numeroMesa + " debe estar en estado OCUPADA para abrir un pedido.");
            }

            try {
                Pedido existente = buscarPedidoPorMesa(mesa);
                if (existente != null) {
                    throw new IllegalStateException("La mesa #" + numeroMesa + " ya posee una comanda activa (" + existente.getNumeroPedido() + ").");
                }
            } catch (PedidoNoEncontradoException e) {
                // Estado esperado: la mesa no debe tener pedido activo previo
            }

            Pedido nuevoPedido = new Pedido();
            nuevoPedido.setNumeroPedido("P" + (contadorPedidos++));
            nuevoPedido.setMesa(mesa);

            if (mesa.getClienteActual() != null) {
                nuevoPedido.setCliente(mesa.getClienteActual());
            }

            Mesero meseroAsignado = buscarMeseroPorMesa(mesa);
            if (meseroAsignado != null) {
                nuevoPedido.setMesero(meseroAsignado);
            }

            pedidos.add(nuevoPedido);
            guardarPedidosEnArchivo();

            JOptionPane.showMessageDialog(null, "Pedido " + nuevoPedido.getNumeroPedido() + " aperturado exitosamente para la Mesa #" + numeroMesa, "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Pedido aperturado correctamente.");

        } catch (MesaNoEncontradaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mesa No Encontrada", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalStateException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Operacion", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 2: EDITAR PEDIDO ----------------
    private void editarPedido() {
        try {
            System.out.print("Numero de mesa del pedido a editar: ");
            int numeroMesa = leerEntero();

            Mesa mesa = buscarMesa(numeroMesa);
            Pedido pedido = buscarPedidoPorMesa(mesa);

            int op;

            do {
                System.out.println("\n===== EDITAR PEDIDO " + pedido.getNumeroPedido() + " (MESA #" + numeroMesa + ") =====");
                System.out.println("1. Agregar plato");
                System.out.println("2. Eliminar plato");
                System.out.println("3. Cambiar estado");
                System.out.println("4. Ver detalle del pedido");
                System.out.println("5. Salir");
                System.out.print("Seleccione: ");

                op = leerEntero();

                switch (op) {
                    case 1 -> agregarPlatoAPedido(pedido);
                    case 2 -> eliminarPlatoDePedido(pedido);
                    case 3 -> cambiarEstadoPedido(pedido, mesa.getNumero());
                    case 4 -> {
                        System.out.println(pedido);
                        for (DetallePedido d : pedido.getDetalles()) {
                            System.out.println("   • " + d);
                        }
                    }
                    case 5 -> System.out.println("Saliendo de la edicion del pedido...");
                    default -> JOptionPane.showMessageDialog(null, "Opcion invalida.", "Opcion Invalida", JOptionPane.WARNING_MESSAGE);
                }

            } while (op != 5);

        } catch (MesaNoEncontradaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mesa No Encontrada", JOptionPane.WARNING_MESSAGE);
        } catch (PedidoNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Pedido No Encontrado", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void agregarPlatoAPedido(Pedido pedido) {
        try {
            System.out.print("Nombre del plato: ");
            String nombre = sc.nextLine().trim();

            Plato plato = buscarPlato(nombre);

            if (!plato.isDisponibilidad()) {
                throw new IllegalStateException("El plato " + plato.getNombre() + " no esta disponible en el menu.");
            }

            System.out.print("Cantidad: ");
            int cantidad = leerEntero();

            pedido.agregarPlato(plato, cantidad);
            guardarPedidosEnArchivo();

            JOptionPane.showMessageDialog(null, "Plato agregado al pedido.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Plato agregado correctamente.");

        } catch (PlatoNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Plato No Encontrado", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalStateException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Modificacion", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarPlatoDePedido(Pedido pedido) {
        try {
            System.out.print("Nombre del plato a retirar: ");
            String nombre = sc.nextLine().trim();

            Plato plato = buscarPlato(nombre);

            pedido.eliminarPlato(plato);
            guardarPedidosEnArchivo();

            JOptionPane.showMessageDialog(null, "Plato eliminado del pedido.", "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Plato retirado correctamente.");

        } catch (PlatoNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Plato No Encontrado", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalStateException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Modificacion", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cambiarEstadoPedido(Pedido pedido, int numeroMesa) {
        try {
            System.out.println("Estados disponibles:");
            for (EstadoPedido e : EstadoPedido.values()) {
                System.out.println("- " + e);
            }

            System.out.print("Ingrese nuevo estado: ");
            String estadoStr = sc.nextLine().trim().toUpperCase();

            EstadoPedido nuevoEstado = EstadoPedido.valueOf(estadoStr);

            // Validacion de auditoria mediante PedidoVacioException si intenta avanzar a cocina sin items
            if ((nuevoEstado == EstadoPedido.PREPARANDO || nuevoEstado == EstadoPedido.LISTO) && pedido.getDetalles().isEmpty()) {
                throw new PedidoVacioException(numeroMesa);
            }

            pedido.validarTransicionEstado(nuevoEstado);
            pedido.cambiarEstado(nuevoEstado);
            guardarPedidosEnArchivo();

            JOptionPane.showMessageDialog(null, "Estado actualizado a " + nuevoEstado, "Exito", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Estado actualizado correctamente.");

        } catch (PedidoVacioException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Comanda Vacia", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, "El estado ingresado no es valido.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Transicion Invalida", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 3: MOSTRAR PEDIDOS ACTIVOS ----------------
    private void mostrarPedidosActivos() {
        System.out.println("\n--- PEDIDOS ACTIVOS EN RESTAURANTE ---");

        boolean hayPedidos = false;

        for (Pedido p : pedidos) {
            if (p.getEstado() != EstadoPedido.PAGADO && p.getEstado() != EstadoPedido.CANCELADO) {
                hayPedidos = true;
                System.out.println("\n• Pedido: " + p.getNumeroPedido() +
                                   " | Mesa: #" + p.getMesa().getNumero() +
                                   " | Estado: " + p.getEstado() +
                                   " | Total: $" + String.format("%.2f", p.calcularTotalSinDescuento()));
            }
        }

        if (!hayPedidos) {
            JOptionPane.showMessageDialog(null, "No existen pedidos activos en este momento.", "Sin Pedidos", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 4: BUSCAR PEDIDOS POR MESA ----------------
    private void mostrarPedidosPorMesa() {
        try {
            System.out.print("Numero de mesa: ");
            int numeroMesa = leerEntero();

            Mesa mesa = buscarMesa(numeroMesa);
            Pedido pedido = buscarPedidoPorMesa(mesa);

            String resumen = "RESUMEN DEL PEDIDO " + pedido.getNumeroPedido() + ":\n\n" +
                             "• Mesa: #" + mesa.getNumero() + "\n" +
                             "• Estado: " + pedido.getEstado() + "\n" +
                             "• Items: " + pedido.getDetalles().size() + "\n" +
                             "• Total: $" + String.format("%.2f", pedido.calcularTotalSinDescuento());

            JOptionPane.showMessageDialog(null, resumen, "Detalle de Comanda", JOptionPane.INFORMATION_MESSAGE);
            System.out.println(pedido);

        } catch (MesaNoEncontradaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Mesa No Encontrada", JOptionPane.WARNING_MESSAGE);
        } catch (PedidoNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Pedido No Encontrado", JOptionPane.WARNING_MESSAGE);
        }
    }
}