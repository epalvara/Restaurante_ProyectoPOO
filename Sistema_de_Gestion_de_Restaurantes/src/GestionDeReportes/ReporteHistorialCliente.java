package GestionDeReportes;

import GestionDeClientes.Cliente;
import GestionDeFacturasYPagos.Factura;
import GestionDePedidos.Pedido;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Objects;

public class ReporteHistorialCliente {

    // Fecha y hora de generacion del reporte
    private LocalDateTime fecha;

    // Constructor base
    public ReporteHistorialCliente() {
        this.fecha = LocalDateTime.now();
    }

    // Obtiene la fecha de generacion
    public LocalDateTime getFecha() {
        return fecha;
    }

    // Filtra y devuelve la lista de pedidos realizados por un cliente especifico
    public ArrayList<Pedido> obtenerHistorialCliente(ArrayList<Pedido> pedidos, Cliente cliente) {
        if (pedidos == null || cliente == null) {
            throw new IllegalArgumentException("La lista de pedidos y el cliente no pueden ser nulos.");
        }

        ArrayList<Pedido> resultado = new ArrayList<>();

        for (Pedido p : pedidos) {
            if (p != null && cliente.equals(p.getCliente())) {
                resultado.add(p);
            }
        }

        return resultado;
    }

    // Retorna la representacion textual del historial filtrado
    public String filtrarPedidos(ArrayList<Pedido> pedidos, Cliente cliente) {
        ArrayList<Pedido> historial = obtenerHistorialCliente(pedidos, cliente);
        if (historial.isEmpty()) {
            return "El cliente no registra pedidos en el sistema.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Historial de ").append(cliente.getNombre()).append(" (").append(cliente.getCedula()).append("):\n");
        for (Pedido p : historial) {
            sb.append(" • ").append(p.toString()).append("\n");
        }
        return sb.toString();
    }

    // Genera un resumen global de atencion a clientes y facturacion acumulada
    public String generarReporteGeneral(ArrayList<Pedido> pedidos, ArrayList<Factura> facturas) {
        if (pedidos == null || facturas == null) {
            throw new IllegalArgumentException("Las listas de pedidos y facturas no pueden ser nulas.");
        }

        long clientesAtendidos = pedidos.stream()
                .map(Pedido::getCliente)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        double consumoTotal = facturas.stream()
                .mapToDouble(Factura::getTotal)
                .sum();

        double promedio = facturas.isEmpty() ? 0.0 : consumoTotal / facturas.size();

        StringBuilder sb = new StringBuilder();
        sb.append("===== METRICAS GENERALES DE CLIENTES =====\n");
        sb.append("Clientes unicos atendidos: ").append(clientesAtendidos).append("\n");
        sb.append("Consumo total facturado: $").append(String.format("%.2f", consumoTotal)).append("\n");
        sb.append("Consumo promedio por factura: $").append(String.format("%.2f", promedio)).append("\n");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        sb.append("Fecha de emision: ").append(fecha.format(fmt));

        return sb.toString();
    }
}