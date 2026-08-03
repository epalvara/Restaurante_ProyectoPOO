package GestionDeReportes;

import GestionDeFacturasYPagos.Factura;
import GestionDeMesasYReservas.Mesa;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ReporteConsumoPorMesa {

    // Fecha y hora de generacion del reporte
    private LocalDateTime fecha;

    // Constructor: inicializa con la fecha y hora actual
    public ReporteConsumoPorMesa() {
        this.fecha = LocalDateTime.now();
    }

    // Obtiene la fecha de generacion
    public LocalDateTime getFecha() {
        return fecha;
    }

    // Acumula el dinero total consumido por cada mesa
    public HashMap<Mesa, Double> calcularConsumoPorMesa(ArrayList<Factura> facturas) {
        if (facturas == null) {
            throw new IllegalArgumentException("La lista de facturas no puede ser nula.");
        }

        HashMap<Mesa, Double> mapa = new HashMap<>();

        for (Factura f : facturas) {
            if (f == null || f.getPedido() == null || f.getPedido().getMesa() == null) {
                continue;
            }

            Mesa m = f.getPedido().getMesa();
            mapa.put(m, mapa.getOrDefault(m, 0.0) + f.getTotal());
        }

        return mapa;
    }

    // Calcula el promedio de consumo por uso individual de cada mesa
    public HashMap<Mesa, Double> calcularPromedio(HashMap<Mesa, Double> consumo, HashMap<Mesa, Integer> usos) {
        if (consumo == null || usos == null) {
            throw new IllegalArgumentException("Los mapas de entrada no pueden ser nulos.");
        }

        HashMap<Mesa, Double> promedio = new HashMap<>();

        for (Mesa m : consumo.keySet()) {
            double total = consumo.getOrDefault(m, 0.0);
            int count = usos.getOrDefault(m, 1);
            promedio.put(m, count > 0 ? total / count : 0.0);
        }

        return promedio;
    }

    // Genera la representacion en texto estructurada del reporte
    public String generarReporte(ArrayList<Factura> facturas) {
        HashMap<Mesa, Double> consumo = calcularConsumoPorMesa(facturas);
        StringBuilder sb = new StringBuilder();

        sb.append("===== CONSUMO ACUMULADO POR MESA =====\n");

        if (consumo.isEmpty()) {
            sb.append("No hay registros de consumo para mostrar.\n");
        } else {
            for (Map.Entry<Mesa, Double> entry : consumo.entrySet()) {
                Mesa m = entry.getKey();
                Double total = entry.getValue();

                sb.append("Mesa #").append(m.getNumero())
                  .append(" (Capacidad: ").append(m.getCapacidad()).append("p)")
                  .append(" -> Consumo Total: $").append(String.format("%.2f", total))
                  .append("\n");
            }
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        sb.append("Fecha de emision: ").append(fecha.format(fmt));

        return sb.toString();
    }
}