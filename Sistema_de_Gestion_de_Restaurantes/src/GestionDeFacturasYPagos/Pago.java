package GestionDeFacturasYPagos;

import java.io.Serializable;
import java.util.Objects;

public class Pago implements Serializable {

    private static final long serialVersionUID = 1L;

    // Dinero abonado en efectivo
    private double efectivo;

    // Dinero abonado con tarjeta
    private double tarjeta;

    // Dinero abonado por transferencia bancaria
    private double transferencia;

    // Total acumulado de todos los metodos de pago
    private double totalPagado;

    // Constructor base
    public Pago() {
        this.efectivo = 0.0;
        this.tarjeta = 0.0;
        this.transferencia = 0.0;
        this.totalPagado = 0.0;
    }

    // Constructor completo
    public Pago(double efectivo, double tarjeta, double transferencia) {
        this();
        if (efectivo > 0) registrarPagoEfectivo(efectivo);
        if (tarjeta > 0) registrarPagoTarjeta(tarjeta);
        if (transferencia > 0) registrarPagoTransferencia(transferencia);
    }

    // Obtiene el monto pagado en efectivo
    public double getEfectivo() {
        return efectivo;
    }

    // Obtiene el monto pagado con tarjeta
    public double getTarjeta() {
        return tarjeta;
    }

    // Obtiene el monto pagado por transferencia
    public double getTransferencia() {
        return transferencia;
    }

    // Obtiene el total acumulado pagado
    public double getTotalPagado() {
        return totalPagado;
    }

    // Registra abono en efectivo con validacion
    public void registrarPagoEfectivo(double monto) {
        if (monto < 0) {
            throw new IllegalArgumentException("El monto ingresado no puede ser negativo.");
        }
        this.efectivo += monto;
        calcularTotalPagado();
    }

    // Registra abono con tarjeta con validacion
    public void registrarPagoTarjeta(double monto) {
        if (monto < 0) {
            throw new IllegalArgumentException("El monto ingresado no puede ser negativo.");
        }
        this.tarjeta += monto;
        calcularTotalPagado();
    }

    // Registra abono por transferencia con validacion
    public void registrarPagoTransferencia(double monto) {
        if (monto < 0) {
            throw new IllegalArgumentException("El monto ingresado no puede ser negativo.");
        }
        this.transferencia += monto;
        calcularTotalPagado();
    }

    // Recalcula la suma total de los abonos
    public double calcularTotalPagado() {
        this.totalPagado = efectivo + tarjeta + transferencia;
        return totalPagado;
    }

    // Comprueba si el monto abonado cubre o excede el total de la factura
    public boolean esPagoCompleto(double totalFactura) {
        return totalPagado >= totalFactura;
    }

    // Representacion en texto
    @Override
    public String toString() {
        return "Efectivo: $" + String.format("%.2f", efectivo) +
               ", Tarjeta: $" + String.format("%.2f", tarjeta) +
               ", Transferencia: $" + String.format("%.2f", transferencia) +
               ", Total Pagado: $" + String.format("%.2f", totalPagado);
    }

    // Hash code basado en los saldos de pago
    @Override
    public int hashCode() {
        return Objects.hash(efectivo, tarjeta, transferencia);
    }

    // Dos pagos son iguales si coinciden en todos sus saldos por metodo
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Pago other = (Pago) obj;
        return Double.compare(efectivo, other.efectivo) == 0 &&
               Double.compare(tarjeta, other.tarjeta) == 0 &&
               Double.compare(transferencia, other.transferencia) == 0;
    }
}