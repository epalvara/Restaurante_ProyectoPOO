# Sistema de Gestión de Restaurantes - Documentación Técnica y README

## 1. Descripción del Sistema
El **Sistema de Gestión de Restaurantes** es una solución modular desarrollada en **Java** bajo el paradigma de Programación Orientada a Objetos (POO). El sistema permite la administración integral de un restaurante mediante el control de clientes, meseros, mesas y reservas, catálogo de menú, comandas/pedidos, facturación/pagos y un motor de reportes analíticos.

Toda la aplicación ha sido refactorizada bajo principios de alta cohesión, bajo acoplamiento, sanitización de caracteres en código ejecutable y programación defensiva para garantizar estabilidad en tiempo de ejecución.

---

## 2. Estructura de Arquitectura y Paquetes

El proyecto está organizado en paquetes independientes por dominio de negocio:

| Paquete | Clases Principales | Responsabilidad |
| :--- | :--- | :--- |
| `sistema_de_gestion_de_restaurantes` | `Sistema_de_Gestion_de_Restaurantes.java` | Punto de entrada del sistema (`main`). Inicializa datos globales, submenús y ciclo principal de navegación. |
| `GestionDeClientes` | `Cliente`, `MenuGestionDeClientes` | Registro, consulta, edición y baja de clientes. |
| `GestionDeMeseros` | `Mesero`, `MenuGestionDeMeseros` | Control del personal de servicio, estado de actividad y carga de trabajo. |
| `GestionDeMesasYReservas` | `Mesa`, `Reserva`, `MenuGestionDeMesasYReservas` | Administración de mesas (número, capacidad, estado LIBRE/OCUPADA) y agendamiento de reservas. |
| `GestionDelMenu` | `Plato`, `CategoriaPlato`, `MenuGestionDelMenu` | Gestión del catálogo de alimentos y bebidas con soporte para categorías. |
| `GestionDePedidos` | `Pedido`, `DetallePedido`, `MenuGestionDePedidos` | Toma de comandas, asignación de mesas/meseros/clientes y flujo de estados del pedido. |
| `GestionDeFacturasYPagos` | `Factura`, `MenuFacturacionYPagos` | Cierre de pedidos, cálculo de totales/impuestos y registro de pagos. |
| `GestionDeReportes` | `ReporteVentas`, `ReportePlatosMasVendidos`, `ReporteMesasMasUtilizadas`, `ReporteConsumoPorMesa`, `ReporteHistorialCliente`, `MenuReportes` | Motor analítico dinámico que calcula métricas del negocio en tiempo real. |
| `Excepciones` | Excepciones personalizadas | Clases de excepción propias para control de reglas de negocio. |

---

## 3. Persistencia de Datos (`java.nio.file` y Archivos `.DAT`)

El sistema implementa persistencia binaria mediante la API `java.nio.file` y flujos de objetos. Los datos se almacenan automáticamente en el directorio `/datos` en la raíz del proyecto.

### Archivos de Almacenamiento
* `datos/clientes.dat`: Almacena el listado persistente de clientes registrados.
* `datos/meseros.dat`: Almacena el listado persistente de meseros.
* `datos/mesas.dat`: Conserva la configuración y estado de las mesas.
* `datos/menu.dat`: Guarda el catálogo completo de platos.
* `datos/pedidos.dat`: Registra las comandas activas e históricas.
* `datos/facturas.dat`: Mantiene el historial de facturación emitido.

### Características del Sistema de Persistencia
1. **Inicio Seguro:** Si la carpeta `datos/` o los archivos `.dat` no existen (primera ejecución), el sistema crea la estructura automáticamente sin lanzar excepciones fatales.
2. **Sincronización Automática:** Toda operación CRUD (alta, modificación o baja) actualiza el archivo `.dat` correspondiente en tiempo real.
3. **Carga en Memoria:** Al arrancar el programa, las listas globales se leen desde los archivos `.dat` recuperando el estado completo de la ejecución anterior.

---

## 4. Arquitectura de Excepciones y Control de Errores

El sistema aplica un esquema defensivo que combina excepciones del lenguaje Java con excepciones personalizadas para proteger el flujo del programa.

### Excepciones Personalizadas Implementadas
* **`ClienteNoEncontradoException`**: Se dispara cuando una consulta o eliminación de cliente por cédula o ID no devuelve coincidencias.
* **`MesaNoDisponibleException`**: Se activa al intentar asignar o reservar una mesa que ya se encuentra ocupada o fuera de servicio.
* **`PlatoInexistenteException`**: Se lanza al intentar agregar a una comanda un código o plato que no está registrado en el menú.
* **`PedidoInvalidoException`**: Controla intentos de procesar comandas vacías, sin mesa o sin cliente asociado.
* **`FacturaYaPagadaException`**: Evita volver a procesar cobros sobre facturas previamente cerradas.

### Manejo de Excepciones de Entrada e Interfaz (UI)
* **Entradas de Teclado:** Captura implícita de `NumberFormatException` al leer enteros y decimales, previniendo cierres abruptos cuando el usuario ingresa letras en campos numéricos.
* **Retroalimentación al Usuario:** Toda excepción (sistema o personalizada) muestra un diálogo de alerta mediante `JOptionPane` (mensajes de tipo `ERROR_MESSAGE` o `WARNING_MESSAGE`) e imprime una entrada explicativa en la consola, permitiendo al usuario reintentar la operación inmediatamente.

---

## 5. Motor de Reportes Analíticos (`GestionDeReportes`)

El módulo de reportes no utiliza serialización propia sobre los resultados, respetando el principio de **cálculo bajo demanda**. Procesa directamente en memoria las listas deserializadas de `Factura`, `Pedido` y `Plato`:

1. **`ReporteVentas`**: Totales de ingresos monetarios, volumen de facturas emitidas y consumo promedio.
2. **`ReportePlatosMasVendidos`**: Ranking descendente global o filtrado por `CategoriaPlato` utilizando ordenamiento con comparadores de mapa.
3. **`ReporteMesasMasUtilizadas`**: Contabilización de ocupación por mesa y ordenamiento por frecuencia de uso.
4. **`ReporteConsumoPorMesa`**: Acumulado monetario total y promedio de gasto por mesa.
5. **`ReporteHistorialCliente`**: Conteo de clientes únicos atendidos, historial de pedidos individuales y métricas generales.

---

## 6. Guía de Ejecución y Compilación

### Requisitos Previos
* Java Development Kit (JDK) 17 o superior.
* Entorno de Desarrollo (IDE) como VS Code, NetBeans, IntelliJ IDEA, Eclipse o compilador mediante CLI.

### Instrucciones de Compilación y Ejecución (CLI)
1. Abrir la terminal en la carpeta raíz del proyecto (`src`).
2. Compilar todas las clases del proyecto:
   ```bash
   javac sistema_de_gestion_de_restaurantes/Sistema_de_Gestion_de_Restaurantes.java