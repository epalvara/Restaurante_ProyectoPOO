package GestionDeFacturasYPagos;

import GestionDeClientes.Cliente;
import GestionDeMesasYReservas.EstadoMesa;
import GestionDePedidos.EstadoPedido;
import GestionDePedidos.Pedido;
import GestionDePedidos.PedidoNoEncontradoException;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.JOptionPane;

public class MenuFacturacionYPagos {

    // Manejo de la ruta con java.nio.file.Path
    private final Path carpeta = Path.of("datos");
    private final Path archivo = carpeta.resolve("facturas.dat");

    // Lista de pedidos registrados en el sistema
    private ArrayList<Pedido> pedidos;

    // Lista de facturas generadas en el sistema
    private ArrayList<Factura> facturas;

    // Scanner unico para entrada de datos por consola
    private Scanner sc;

    // Constructor: sincroniza listas e inicia la carga desde el archivo .DAT
    public MenuFacturacionYPagos(ArrayList<Pedido> pedidos, ArrayList<Factura> facturas) {
        this.pedidos = pedidos;
        this.facturas = facturas;
        this.sc = new Scanner(System.in);

        cargarFacturasDesdeArchivo();
    }

    // ---------------- PERSISTENCIA CON JAVA.NIO.FILE ----------------

    @SuppressWarnings("unchecked")
    private void cargarFacturasDesdeArchivo() {
        if (!Files.exists(archivo)) {
            System.out.println("El archivo " + archivo + " todavia no existe. Se iniciara una lista vacia.");
            return;
        }

        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            ArrayList<Factura> cargadas = (ArrayList<Factura>) entrada.readObject();
            this.facturas.clear();
            this.facturas.addAll(cargadas);
            System.out.println("Facturas cargadas correctamente desde " + archivo.toAbsolutePath());
        } catch (InvalidClassException e) {
            JOptionPane.showMessageDialog(null, "La version de la clase no es compatible: " + e.getMessage(), "Error de Version", JOptionPane.ERROR_MESSAGE);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "No se encontro la clase: " + e.getMessage(), "Error de Clase", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al leer el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarFacturasEnArchivo() {
        try {
            Files.createDirectories(carpeta);

            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo))) {
                salida.writeObject(facturas);
                System.out.println("Facturas guardadas correctamente en " + archivo);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al guardar el archivo: " + e.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- MÉTODOS AUXILIARES DE BÚSQUEDA Y LECTURA ----------------

    // Busca un pedido activo por numero de mesa o lanza PedidoNoEncontradoException
    private Pedido buscarPedidoActivoPorMesa(int numeroMesa) throws PedidoNoEncontradoException {
        for (Pedido p : pedidos) {
            if (p.getMesa().getNumero() == numeroMesa && p.getEstado() != EstadoPedido.PAGADO && p.getEstado() != EstadoPedido.CANCELADO) {
                return p;
            }
        }
        throw new PedidoNoEncontradoException(numeroMesa);
    }

    // Lee números enteros con validación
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

    // Lee números decimales con validación
    private double leerDouble() {
        while (true) {
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Debe ingresar un numero decimal valido.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
                System.out.print("Vuelva a ingresar el valor: ");
            }
        }
    }

    // ---------------- LÓGICA DEL MENÚ PRINCIPAL ----------------

    public void iniciarMenu() {
        int opcion;

        do {
            System.out.println("\n===== FACTURACION Y PAGOS =====");
            System.out.println("1. Registrar pago");
            System.out.println("2. Mostrar facturas");
            System.out.println("3. Buscar factura");
            System.out.println("4. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1 -> registrarPagoFactura();
                case 2 -> mostrarFacturas();
                case 3 -> buscarFactura();
                case 4 -> System.out.println("Regresando al menu principal...");
                default -> JOptionPane.showMessageDialog(null, "Opcion no valida. Ingrese un numero entre 1 y 4.", "Opcion Invalida", JOptionPane.WARNING_MESSAGE);
            }

        } while (opcion != 4);
    }

    // Calculo del descuento aplicable
    private double aplicarDescuentoFactura(Pedido pedido) {
        System.out.println("\nSeleccione el tipo de descuento:");
        System.out.println("1. Descuento por visitas (Fidelidad)");
        System.out.println("2. Cupon de descuento");
        System.out.println("3. Sin descuento");
        System.out.print("Seleccione: ");

        int op = leerEntero();
        double descuento = 0.0;

        CalcularDescuentos calculador = new CalcularDescuentos();

        if (op == 1) {
            Cliente c = pedido.getCliente();
            if (c != null) {
                try {
                    descuento = calculador.calcularDescuentoClienteFrecuente(c, pedido.calcularTotalSinDescuento());
                    if (descuento > 0) {
                        System.out.println("Descuento del 20% aplicado por fidelidad.");
                    } else {
                        System.out.println("El cliente no cumple con las visitas requeridas.");
                    }
                } catch (Exception e) {
                    System.out.println("No se pudo aplicar el descuento por visitas.");
                }
            } else {
                System.out.println("El pedido no tiene un cliente registrado para verificar visitas.");
            }
        } else if (op == 2) {
            System.out.print("Porcentaje de cupon (0 - 100): ");
            double porc = leerDouble();
            try {
                descuento = calculador.calcularDescuentoCupon(pedido.calcularTotalSinDescuento(), porc);
                System.out.println("Cupon del " + porc + "% aplicado correctamente.");
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Cupon", JOptionPane.ERROR_MESSAGE);
            }
        }

        return descuento;
    }

    // ---------------- OPCIÓN 1: REGISTRAR PAGO Y GENERAR FACTURA ----------------
    private void registrarPagoFactura() {
        try {
            System.out.print("Numero de mesa a liquidar: ");
            int mesaNum = leerEntero();

            Pedido pedido = buscarPedidoActivoPorMesa(mesaNum);

            if (pedido.getDetalles().isEmpty()) {
                throw new IllegalStateException("El pedido de la mesa #" + mesaNum + " esta vacio. No se puede facturar.");
            }

            double descuento = aplicarDescuentoFactura(pedido);

            System.out.println("\nMetodos de Pago:");
            System.out.println("1. Efectivo");
            System.out.println("2. Tarjeta");
            System.out.println("3. Transferencia");
            System.out.print("Seleccione: ");

            int op = leerEntero();

            if (op < 1 || op > 3) {
                throw new IllegalArgumentException("Metodo de pago no valido.");
            }

            Factura factura = new Factura();
            factura.setPedido(pedido);
            factura.setNumeroFactura("F" + (facturas.size() + 1));
            factura.cerrarFactura(descuento);

            Pago pago = factura.getPago();

            switch (op) {
                case 1 -> pago.registrarPagoEfectivo(factura.getTotal());
                case 2 -> pago.registrarPagoTarjeta(factura.getTotal());
                case 3 -> pago.registrarPagoTransferencia(factura.getTotal());
            }

            facturas.add(factura);
            guardarFacturasEnArchivo();

            // Cierre del ciclo de vida del pedido y liberacion de mesa
            pedido.cambiarEstado(EstadoPedido.PAGADO);
            pedido.getMesa().setEstado(EstadoMesa.LIBRE);
            pedido.getMesa().setPersonasOcupando(0);
            pedido.getMesa().setClienteActual(null);
            pedido.getMesa().setReservaActiva(null);

            // Incremento de visitas del cliente
            if (pedido.getCliente() != null) {
                pedido.getCliente().incrementarVisitas();
            }

            String mensajeConfirmacion = "FACTURA GENERADA EXITOSAMENTE:\n\n" +
                                         "• Numero Factura: " + factura.getNumeroFactura() + "\n" +
                                         "• Mesa: #" + mesaNum + "\n" +
                                         "• Subtotal: $" + String.format("%.2f", factura.getSubtotal()) + "\n" +
                                         "• Descuento: $" + String.format("%.2f", factura.getDescuentoAplicado()) + "\n" +
                                         "• Total Pagado: $" + String.format("%.2f", factura.getTotal());

            JOptionPane.showMessageDialog(null, mensajeConfirmacion, "Factura Emitida", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Pago procesado correctamente. Factura emitida.");

        } catch (PedidoNoEncontradoException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Pedido No Encontrado", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalStateException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error al Registrar Pago", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCIÓN 2: MOSTRAR FACTURAS ----------------
    private void mostrarFacturas() {
        System.out.println("\n--- HISTORIAL DE FACTURAS EMITIDAS ---");

        if (facturas.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No existen facturas registradas en la base de datos.", "Sin Facturas", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        for (Factura f : facturas) {
            System.out.println(f);
        }
    }

    // ---------------- OPCIÓN 3: BUSCAR FACTURA ----------------
    private void buscarFactura() {
        try {
            System.out.print("Ingrese la cedula del cliente o numero de factura (ejemplo F1): ");
            String dato = sc.nextLine().trim();

            if (dato.isEmpty()) {
                throw new IllegalArgumentException("El dato de busqueda no puede estar vacio.");
            }

            boolean encontrada = false;

            for (Factura f : facturas) {
                boolean coincideNumero = f.getNumeroFactura().equalsIgnoreCase(dato);
                boolean coincideCedula = f.getPedido() != null &&
                                         f.getPedido().getCliente() != null &&
                                         f.getPedido().getCliente().getCedula().equals(dato);

                if (coincideNumero || coincideCedula) {
                    encontrada = true;
                    String detalle = "DETALLE DE FACTURA " + f.getNumeroFactura() + ":\n\n" +
                                     "• Subtotal: $" + String.format("%.2f", f.getSubtotal()) + "\n" +
                                     "• Descuento: $" + String.format("%.2f", f.getDescuentoAplicado()) + "\n" +
                                     "• Total: $" + String.format("%.2f", f.getTotal()) + "\n" +
                                     "• Detalle de Pago: " + f.getPago();

                    JOptionPane.showMessageDialog(null, detalle, "Factura Encontrada", JOptionPane.INFORMATION_MESSAGE);
                    System.out.println(f);
                    break;
                }
            }

            if (!encontrada) {
                throw new FacturaNoEncontradaException(dato);
            }

        } catch (FacturaNoEncontradaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Busqueda Sin Resultados", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error de Busqueda", JOptionPane.ERROR_MESSAGE);
        }
    }
}