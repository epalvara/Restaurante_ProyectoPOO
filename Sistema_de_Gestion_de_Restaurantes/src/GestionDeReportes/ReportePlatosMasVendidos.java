package GestionDeReportes;

import GestionDelMenu.CategoriaPlato;
import GestionDelMenu.Plato;
import GestionDePedidos.DetallePedido;
import GestionDePedidos.Pedido;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportePlatosMasVendidos {

    // Fecha y hora de generacion del reporte
    private LocalDateTime fecha;

    // Constructor base
    public ReportePlatosMasVendidos() {
        this.fecha = LocalDateTime.now();
    }

    // Obtiene la fecha de generacion
    public LocalDateTime getFechaGeneracion() {
        return fecha;
    }

    // Calcula las unidades totales vendidas de cada plato
    public HashMap<Plato, Integer> calcularPlatosVendidos(List<Pedido> pedidos) {
        if (pedidos == null) {
            throw new IllegalArgumentException("La lista de pedidos no puede ser nula.");
        }

        HashMap<Plato, Integer> mapa = new HashMap<>();

        for (Pedido p : pedidos) {
            if (p == null || p.getDetalles() == null) continue;

            for (DetallePedido d : p.getDetalles()) {
                if (d == null || d.getPlato() == null) continue;
                Plato plato = d.getPlato();
                mapa.put(plato, mapa.getOrDefault(plato, 0) + d.getCantidad());
            }
        }

        return mapa;
    }

    // Retorna el listado completo de platos ordenados por unidades vendidas descendentemente
    public ArrayList<Map.Entry<Plato, Integer>> obtenerRanking(HashMap<Plato, Integer> mapa) {
        if (mapa == null) {
            throw new IllegalArgumentException("El mapa de platos no puede ser nulo.");
        }

        ArrayList<Map.Entry<Plato, Integer>> lista = new ArrayList<>(mapa.entrySet());
        lista.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        return lista;
    }

    // Retorna unicamente las primeras N posiciones del ranking
    public ArrayList<Map.Entry<Plato, Integer>> obtenerTopPlatos(HashMap<Plato, Integer> mapa, int top) {
        if (top <= 0) {
            throw new IllegalArgumentException("El parametro top debe ser mayor a cero.");
        }

        ArrayList<Map.Entry<Plato, Integer>> ranking = obtenerRanking(mapa);
        int limite = Math.min(top, ranking.size());

        return new ArrayList<>(ranking.subList(0, limite));
    }

    // Genera el reporte general del top N de platos mas vendidos
    public String generarReporte(List<Pedido> pedidos, int top) {
        HashMap<Plato, Integer> mapa = calcularPlatosVendidos(pedidos);
        ArrayList<Map.Entry<Plato, Integer>> topLista = obtenerTopPlatos(mapa, top);

        StringBuilder sb = new StringBuilder();
        sb.append("===== TOP ").append(top).append(" PLATOS MAS VENDIDOS =====\n");

        if (topLista.isEmpty()) {
            sb.append("No hay registros de platos vendidos.\n");
        } else {
            int pos = 1;
            for (Map.Entry<Plato, Integer> entry : topLista) {
                sb.append(pos++).append(". ").append(entry.getKey().getNombre())
                  .append(" - Unidades vendidas: ").append(entry.getValue()).append("\n");
            }
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        sb.append("Fecha de emision: ").append(fecha.format(fmt));

        return sb.toString();
    }

    // Genera el reporte filtrado segun una categoria especifica del menu
    public String generarReportePorCategoria(List<Pedido> pedidos, CategoriaPlato categoria, int top) {
        if (pedidos == null || categoria == null || top <= 0) {
            throw new IllegalArgumentException("Parametros de consulta no validos.");
        }

        Map<Plato, Integer> contador = new HashMap<>();

        for (Pedido p : pedidos) {
            if (p == null || p.getDetalles() == null) continue;

            for (DetallePedido d : p.getDetalles()) {
                if (d == null || d.getPlato() == null) continue;
                Plato plato = d.getPlato();

                if (plato.getCategoria() == categoria) {
                    contador.put(plato, contador.getOrDefault(plato, 0) + d.getCantidad());
                }
            }
        }

        List<Map.Entry<Plato, Integer>> lista = new ArrayList<>(contador.entrySet());
        lista.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        StringBuilder sb = new StringBuilder();
        sb.append("===== TOP ").append(top).append(" PLATOS MAS VENDIDOS (").append(categoria).append(") =====\n");

        int limite = Math.min(top, lista.size());

        if (limite == 0) {
            sb.append("No existen ventas registradas para la categoria ").append(categoria).append(".\n");
        } else {
            for (int i = 0; i < limite; i++) {
                Map.Entry<Plato, Integer> entry = lista.get(i);
                sb.append((i + 1)).append(". ").append(entry.getKey().getNombre())
                  .append(" - Vendidos: ").append(entry.getValue()).append(" unidades\n");
            }
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        sb.append("Fecha de emision: ").append(fecha.format(fmt));

        return sb.toString();
    }
}