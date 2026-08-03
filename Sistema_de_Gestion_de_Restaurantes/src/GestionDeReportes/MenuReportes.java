package GestionDeReportes;

import GestionDeFacturasYPagos.Factura;
import GestionDePedidos.DetallePedido;
import GestionDePedidos.Pedido;
import GestionDelMenu.CategoriaPlato;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.JOptionPane;

public class MenuReportes {

    // Scanner para lectura de datos por consola
    private Scanner sc;

    // Listas principales del sistema usadas para generar reportes
    private ArrayList<Factura> facturas;
    private ArrayList<Pedido> pedidos;
    private ArrayList<DetallePedido> detalles;

    // Objetos de reportes especializados
    private ReporteVentas reporteVentas;
    private ReportePlatosMasVendidos reportePlatos;
    private ReporteMesasMasUtilizadas reporteMesas;
    private ReporteConsumoPorMesa reporteConsumo;
    private ReporteHistorialCliente reporteHistorial;

    // Constructor: recibe las listas globales del sistema e inicializa los generadores
    public MenuReportes(ArrayList<Factura> facturas,
                        ArrayList<Pedido> pedidos,
                        ArrayList<DetallePedido> detalles) {

        this.sc = new Scanner(System.in);
        this.facturas = facturas;
        this.pedidos = pedidos;
        this.detalles = detalles;

        // Inicializacion de generadores de reportes
        this.reporteVentas = new ReporteVentas();
        this.reportePlatos = new ReportePlatosMasVendidos();
        this.reporteMesas = new ReporteMesasMasUtilizadas();
        this.reporteConsumo = new ReporteConsumoPorMesa();
        this.reporteHistorial = new ReporteHistorialCliente();
    }

    // Menú principal de gestión de reportes
    public void iniciarMenu() {

        int opcion;

        do {
            System.out.println("\n========== REPORTES ==========");
            System.out.println("1. Reporte de ventas");
            System.out.println("2. Reporte de platos mas vendidos");
            System.out.println("3. Reporte de mesas mas utilizadas");
            System.out.println("4. Reporte de consumo por mesa");
            System.out.println("5. Reporte historial de cliente");
            System.out.println("6. Volver al menu principal");
            System.out.print("Seleccione una opcion: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1 -> generarReporteVentas();
                case 2 -> generarReportePlatosMasVendidos();
                case 3 -> generarReporteMesasMasUtilizadas();
                case 4 -> generarReporteConsumoPorMesa();
                case 5 -> generarReporteHistorialCliente();
                case 6 -> System.out.println("Regresando al menu principal...");
                default -> JOptionPane.showMessageDialog(null, "Opcion invalida. Ingrese un numero entre 1 y 6.", "Opcion Invalida", JOptionPane.WARNING_MESSAGE);
            }

        } while (opcion != 6);
    }

    // Lee enteros de forma segura desde consola evitando errores de formato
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

    // ---------------- OPCION 1: REPORTE DE VENTAS ----------------
    private void generarReporteVentas() {
        try {
            String reporte = reporteVentas.generarResumenVentas(facturas);
            System.out.println("\n" + reporte);
            JOptionPane.showMessageDialog(null, reporte, "Reporte de Ventas", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al generar el reporte de ventas: " + e.getMessage(), "Error de Reporte", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCION 2: PLATOS MÁS VENDIDOS ----------------
    private void generarReportePlatosMasVendidos() {
        try {
            System.out.println("\nSeleccione categoria:");
            System.out.println("1. Entrada");
            System.out.println("2. Plato fuerte");
            System.out.println("3. Postre");
            System.out.println("4. Bebida");
            System.out.print("Seleccione: ");

            int op = leerEntero();

            CategoriaPlato categoria = switch (op) {
                case 1 -> CategoriaPlato.ENTRADA;
                case 2 -> CategoriaPlato.PLATO_FUERTE;
                case 3 -> CategoriaPlato.POSTRE;
                case 4 -> CategoriaPlato.BEBIDA;
                default -> null;
            };

            if (categoria == null) {
                throw new IllegalArgumentException("La categoria seleccionada no es valida.");
            }

            System.out.print("Top cuantos desea ver (max 10): ");
            int top = leerEntero();

            if (top > 10) top = 10;
            if (top <= 0) {
                throw new IllegalArgumentException("El valor del top debe ser mayor a cero.");
            }

            String reporte = reportePlatos.generarReportePorCategoria(pedidos, categoria, top);
            System.out.println("\n" + reporte);
            JOptionPane.showMessageDialog(null, reporte, "Platos Mas Vendidos", JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error en Parametros", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al generar el reporte de platos: " + e.getMessage(), "Error de Reporte", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCION 3: MESAS MÁS UTILIZADAS ----------------
    private void generarReporteMesasMasUtilizadas() {
        try {
            String reporte = reporteMesas.generarReporte(pedidos);
            System.out.println("\n" + reporte);
            JOptionPane.showMessageDialog(null, reporte, "Mesas Mas Utilizadas", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al generar el reporte de mesas: " + e.getMessage(), "Error de Reporte", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCION 4: CONSUMO POR MESA ----------------
    private void generarReporteConsumoPorMesa() {
        try {
            String reporte = reporteConsumo.generarReporte(facturas);
            System.out.println("\n" + reporte);
            JOptionPane.showMessageDialog(null, reporte, "Consumo por Mesa", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al generar el reporte de consumo por mesa: " + e.getMessage(), "Error de Reporte", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- OPCION 5: HISTORIAL DE CLIENTE ----------------
    private void generarReporteHistorialCliente() {
        try {
            if (facturas == null || facturas.isEmpty()) {
                throw new IllegalStateException("No hay datos de facturas registrados en el sistema.");
            }

            int totalPersonas = 0;
            double totalConsumo = 0;
            int facturasValidas = 0;

            for (Factura f : facturas) {
                if (f == null || f.getPedido() == null || f.getPedido().getMesa() == null) continue;

                double subtotal = f.getSubtotal();
                int personas = f.getPedido().getMesa().getPersonasOcupando();

                if (personas <= 0) continue;

                totalConsumo += subtotal;
                totalPersonas += personas;
                facturasValidas++;
            }

            if (facturasValidas == 0 || totalPersonas == 0) {
                throw new IllegalStateException("No hay datos suficientes para calcular el promedio de consumo.");
            }

            double consumoPromedioPorPersona = totalConsumo / totalPersonas;

            String resumen = "HISTORIAL Y PROMEDIO DE CONSUMO GENERAL:\n\n" +
                             "• Facturas analizadas: " + facturasValidas + "\n" +
                             "• Personas atendidas: " + totalPersonas + "\n" +
                             "• Consumo total (subtotal): $" + String.format("%.2f", totalConsumo) + "\n" +
                             "• Consumo promedio por persona: $" + String.format("%.2f", consumoPromedioPorPersona);

            System.out.println("\n" + resumen);
            JOptionPane.showMessageDialog(null, resumen, "Historial de Consumo", JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Datos Insuficientes", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al generar historial: " + e.getMessage(), "Error de Reporte", JOptionPane.ERROR_MESSAGE);
        }
    }
}