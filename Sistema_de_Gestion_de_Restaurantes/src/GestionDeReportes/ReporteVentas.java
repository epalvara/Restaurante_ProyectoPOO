package GestionDeReportes;

import GestionDeFacturasYPagos.Factura;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class ReporteVentas {

    // Fecha y hora de generacion del reporte
    private LocalDateTime fecha;

    // Constructor base
    public ReporteVentas() {
        this.fecha = LocalDateTime.now();
    }

    // Obtiene la fecha de generacion
    public LocalDateTime getFechaGeneracion() {
        return fecha;
    }

    // Acumula el valor monetario total de todas las facturas emitidas
    public double calcularTotalVentas(ArrayList<Factura> facturas) {
        if (facturas == null) {
            throw new IllegalArgumentException("La lista de facturas no puede ser nula.");
        }

        double total = 0.0;

        for (Factura f : facturas) {
            if (f != null) {
                total += f.getTotal();
            }
        }

        return total;
    }

    // Cuenta el numero total de facturas validas registradas
    public int contarVentas(ArrayList<Factura> facturas) {
        if (facturas == null) {
            throw new IllegalArgumentException("La lista de facturas no puede ser nula.");
        }

        int count = 0;

        for (Factura f : facturas) {
            if (f != null) {
                count++;
            }
        }

        return count;
    }

    // Genera el informe textual consolidado de ventas
    public String generarResumenVentas(ArrayList<Factura> facturas) {
        int totalFacturas = contarVentas(facturas);
        double totalDinero = calcularTotalVentas(facturas);
        double promedio = totalFacturas > 0 ? totalDinero / totalFacturas : 0.0;

        StringBuilder sb = new StringBuilder();
        sb.append("===== RESUMEN CONSOLIDADO DE VENTAS =====\n");
        sb.append("Facturas emitidas: ").append(totalFacturas).append("\n");
        sb.append("Total ingresado: $").append(String.format("%.2f", totalDinero)).append("\n");
        sb.append("Promedio por factura: $").append(String.format("%.2f", promedio)).append("\n");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        sb.append("Fecha de emision: ").append(fecha.format(fmt));

        return sb.toString();
    }
}