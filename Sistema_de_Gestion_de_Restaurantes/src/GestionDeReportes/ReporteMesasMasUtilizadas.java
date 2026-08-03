package GestionDeReportes;

import GestionDeMesasYReservas.Mesa;
import GestionDePedidos.Pedido;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ReporteMesasMasUtilizadas {

    // Fecha y hora de generacion del reporte
    private LocalDateTime fecha;

    // Constructor base
    public ReporteMesasMasUtilizadas() {
        this.fecha = LocalDateTime.now();
    }

    // Obtiene la fecha de generacion
    public LocalDateTime getFechaGeneracion() {
        return fecha;
    }

    // Cuenta las comandas asociadas a cada mesa
    public HashMap<Mesa, Integer> calcularUsoMesas(ArrayList<Pedido> pedidos) {
        if (pedidos == null) {
            throw new IllegalArgumentException("La lista de pedidos no puede ser nula.");
        }

        HashMap<Mesa, Integer> mapa = new HashMap<>();

        for (Pedido p : pedidos) {
            if (p == null || p.getMesa() == null) continue;
            Mesa m = p.getMesa();
            mapa.put(m, mapa.getOrDefault(m, 0) + 1);
        }

        return mapa;
    }

    // Incrementa el contador de uso de una mesa especificamente
    public void incrementarUsoMesa(HashMap<Mesa, Integer> mapa, Mesa mesa) {
        if (mapa == null || mesa == null) {
            throw new IllegalArgumentException("El mapa y la mesa no pueden ser nulos.");
        }
        mapa.put(mesa, mapa.getOrDefault(mesa, 0) + 1);
    }

    // Ordena y retorna las entradas del mapa en orden descendente por cantidad de usos
    public ArrayList<Map.Entry<Mesa, Integer>> obtenerRankingMesas(HashMap<Mesa, Integer> mapa) {
        if (mapa == null) {
            throw new IllegalArgumentException("El mapa de uso de mesas no puede ser nulo.");
        }

        ArrayList<Map.Entry<Mesa, Integer>> lista = new ArrayList<>(mapa.entrySet());
        lista.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        return lista;
    }

    // Genera el informe textual del uso de mesas
    public String generarReporte(ArrayList<Pedido> pedidos) {
        HashMap<Mesa, Integer> mapa = calcularUsoMesas(pedidos);
        ArrayList<Map.Entry<Mesa, Integer>> ranking = obtenerRankingMesas(mapa);

        StringBuilder sb = new StringBuilder();
        sb.append("===== RANKING DE USO DE MESAS =====\n");

        if (ranking.isEmpty()) {
            sb.append("No hay registros de comandas para calcular el uso de mesas.\n");
        } else {
            int posicion = 1;
            for (Map.Entry<Mesa, Integer> entry : ranking) {
                Mesa m = entry.getKey();
                Integer veces = entry.getValue();

                sb.append(posicion++).append(". Mesa #").append(m.getNumero())
                  .append(" -> Numero de veces ocupada: ").append(veces)
                  .append("\n");
            }
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        sb.append("Fecha de emision: ").append(fecha.format(fmt));

        return sb.toString();
    }
}