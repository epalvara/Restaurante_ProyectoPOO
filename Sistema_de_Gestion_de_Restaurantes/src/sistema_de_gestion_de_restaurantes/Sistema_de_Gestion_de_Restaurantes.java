package sistema_de_gestion_de_restaurantes;

import GestionDeClientes.Cliente;
import GestionDeClientes.MenuGestionDeClientes;
import GestionDeFacturasYPagos.Factura;
import GestionDeFacturasYPagos.MenuFacturacionYPagos;
import GestionDeMesasYReservas.Mesa;
import GestionDeMesasYReservas.MenuGestionDeMesasYReservas;
import GestionDeMeseros.Mesero;
import GestionDeMeseros.MenuGestionDeMeseros;
import GestionDePedidos.DetallePedido;
import GestionDePedidos.MenuGestionDePedidos;
import GestionDePedidos.Pedido;
import GestionDelMenu.MenuGestionDelMenu;
import GestionDelMenu.Plato;
import GestionDeReportes.MenuReportes;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.JOptionPane;

public class Sistema_de_Gestion_de_Restaurantes {

    public static void main(String[] args) {

        // Listas globales compartidas por todos los modulos del sistema
        ArrayList<Cliente> clientes = new ArrayList<>();
        ArrayList<Mesero> meseros = new ArrayList<>();
        ArrayList<Mesa> mesas = new ArrayList<>();
        ArrayList<Plato> platos = new ArrayList<>();
        ArrayList<Pedido> pedidos = new ArrayList<>();
        ArrayList<Factura> facturas = new ArrayList<>();
        ArrayList<DetallePedido> detalles = new ArrayList<>();

        // Inicializacion de 10 mesas base con capacidad configurable
        // Se utiliza el constructor parametrizado Mesa(numero, capacidad)
        for (int i = 1; i <= 10; i++) {
            int capacidad = (i % 2 == 0) ? 4 : 2; // Alterna capacidades de 2 y 4 personas
            Mesa mesa = new Mesa(i, capacidad);
            mesas.add(mesa);
        }

        // ===================== INSTANCIACIÓN DE SUBMENÚS =====================

        MenuGestionDeClientes menuClientes = new MenuGestionDeClientes(clientes, mesas);
        MenuGestionDeMeseros menuMeseros = new MenuGestionDeMeseros(meseros, mesas);
        MenuGestionDeMesasYReservas menuMesas = new MenuGestionDeMesasYReservas(mesas, meseros);
        MenuGestionDelMenu menuMenu = new MenuGestionDelMenu(platos);
        MenuGestionDePedidos menuPedidos = new MenuGestionDePedidos(pedidos, clientes, meseros, mesas, platos);
        MenuFacturacionYPagos menuFacturacion = new MenuFacturacionYPagos(pedidos, facturas);
        MenuReportes menuReportes = new MenuReportes(facturas, pedidos, detalles);

        Scanner teclado = new Scanner(System.in);
        int opcion = 0;

        // Bucle principal de navegacion
        do {
            System.out.println("\n======================================");
            System.out.println(" SISTEMA DE GESTION DE RESTAURANTES");
            System.out.println("======================================");
            System.out.println("1. Gestion de Clientes");
            System.out.println("2. Gestion de Meseros");
            System.out.println("3. Gestion de Mesas y Reservas");
            System.out.println("4. Gestion del Menu");
            System.out.println("5. Gestion de Pedidos");
            System.out.println("6. Facturacion y Pagos");
            System.out.println("7. Reportes");
            System.out.println("8. Salir del sistema");
            System.out.print("Seleccione una opcion: ");

            try {
                opcion = Integer.parseInt(teclado.nextLine().trim());

                switch (opcion) {
                    case 1 -> menuClientes.iniciarMenu();
                    case 2 -> menuMeseros.iniciarMenu();
                    case 3 -> menuMesas.iniciarMenu();
                    case 4 -> menuMenu.iniciarMenu();
                    case 5 -> menuPedidos.iniciarMenu();
                    case 6 -> menuFacturacion.iniciarMenu();
                    case 7 -> menuReportes.iniciarMenu();
                    case 8 -> {
                        JOptionPane.showMessageDialog(null, "Gracias por utilizar el sistema.", "Salida", JOptionPane.INFORMATION_MESSAGE);
                        System.out.println("Cerrando el sistema de restaurante...");
                    }
                    default -> JOptionPane.showMessageDialog(null, "Opcion invalida. Ingrese un numero entre 1 y 8.", "Opcion Invalida", JOptionPane.WARNING_MESSAGE);
                }

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Debe ingresar un numero entero valido.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            }

        } while (opcion != 8);

        teclado.close();
    }
}