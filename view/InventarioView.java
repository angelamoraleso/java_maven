package inventario.view;

import inventario.model.Categoria;
import inventario.model.Producto;
import java.util.List;
import java.util.Scanner;

/**
 * ============================================================
 *  Clase: InventarioView
 *  CAPA: Vista (V en MVC)
 *  Responsabilidad: Presentar datos al usuario y capturar entradas.
 *                   Sin lógica de negocio. Sin SQL.
 * ============================================================
 *
 *  ┌────────────────────────────────────────────────────────┐
 *  │  Scanner en Java                                       │
 *  │  Es la clase estándar para leer del teclado.           │
 *  │  Equivale a input() en Python.                         │
 *  │  scanner.nextLine()  → lee una línea completa          │
 *  │  scanner.nextInt()   → lee un entero (¡cuidado!)       │
 *  │  MEJOR PRÁCTICA: siempre usar nextLine() + parseInt()  │
 *  └────────────────────────────────────────────────────────┘
 */
public class InventarioView {

    // Scanner compartido por toda la vista (se crea una sola vez)
    private final Scanner scanner = new Scanner(System.in);

    // ── MENÚS ─────────────────────────────────────────────────

    /** Muestra el menú principal y retorna la opción elegida. */
    public String mostrarMenuPrincipal() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("   🏪  SISTEMA DE INVENTARIO - MVC (Java)");
        System.out.println("=".repeat(50));
        System.out.println("  1. Gestionar Categorías");
        System.out.println("  2. Gestionar Productos");
        System.out.println("  0. Salir");
        System.out.println("=".repeat(50));
        System.out.print("  Selecciona una opción: ");
        return scanner.nextLine().trim();
    }

    /** Muestra el submenú de categorías. */
    public String mostrarMenuCategorias() {
        System.out.println("\n--- CATEGORÍAS ---");
        System.out.println("  1. Ver todas");
        System.out.println("  2. Crear nueva");
        System.out.println("  3. Actualizar");
        System.out.println("  4. Eliminar");
        System.out.println("  0. Volver");
        System.out.print("  Opción: ");
        return scanner.nextLine().trim();
    }

    /** Muestra el submenú de productos. */
    public String mostrarMenuProductos() {
        System.out.println("\n--- PRODUCTOS ---");
        System.out.println("  1. Ver todos");
        System.out.println("  2. Crear nuevo");
        System.out.println("  3. Actualizar");
        System.out.println("  4. Eliminar");
        System.out.println("  5. Filtrar por categoría");
        System.out.println("  0. Volver");
        System.out.print("  Opción: ");
        return scanner.nextLine().trim();
    }

    // ── MOSTRAR LISTAS ────────────────────────────────────────

    /**
     * Muestra la lista de categorías en formato tabla.
     *
     * @param categorias Lista de objetos Categoria a mostrar.
     */
    public void mostrarCategorias(List<Categoria> categorias) {
        if (categorias.isEmpty()) {
            System.out.println("\n  ⚠️  No hay categorías registradas.");
            return;
        }
        System.out.printf("%n%-5s %-20s %-10s %s%n", "ID", "NOMBRE", "ESTADO", "DESCRIPCIÓN");
        System.out.println("-".repeat(65));

        // ✏️ EJERCICIO H: Completa el for-each para imprimir cada categoría.
        // Usa String.format() con el mismo formato del encabezado.
        // Muestra "Activa" o "Inactiva" según cat.isActiva().
        // ── TU CÓDIGO AQUÍ ──────────────────────────────────────────
        for (Categoria cat : categorias) {
            String estado = cat.isActiva() ? "Activa" : "Inactiva";
            System.out.printf("%-5d %-20s %-10s %s%n",
                cat.getId(), cat.getNombre(), estado, cat.getDescripcion());
        }
        // ─────────────────────────────────────────────────────────────
        System.out.println("-".repeat(65));
        System.out.printf("  Total: %d categoría(s)%n", categorias.size());
    }

    /**
     * Muestra la lista de productos en formato tabla.
     *
     * @param productos Lista de objetos Producto a mostrar.
     */
    public void mostrarProductos(List<Producto> productos) {
        if (productos.isEmpty()) {
            System.out.println("\n  ⚠️  No hay productos registrados.");
            return;
        }
        System.out.printf("%n%-5s %-25s %12s %8s %-20s%n",
                "ID", "NOMBRE", "PRECIO", "STOCK", "CATEGORÍA");
        System.out.println("-".repeat(75));

        // ✏️ EJERCICIO I: Completa el for-each para imprimir cada producto.
        // El precio debe mostrarse con formato: String.format("%,12.0f", p.getPrecio())
        // Si está agotado, agrega "[AGOT]" al stock.
        // ── TU CÓDIGO AQUÍ ──────────────────────────────────────────
        for (Producto p : productos) {
            String agotado = p.estaAgotado() ? "[AGOT]" : "";
            System.out.printf("%-5d %-25s $%,11.0f %5d%-4s %-20s%n",
                p.getId(), p.getNombre(), p.getPrecio(),
                p.getCantidad(), agotado,
                p.getCategoriaNombre() != null ? p.getCategoriaNombre() : "");
        }
        // ─────────────────────────────────────────────────────────────
        System.out.println("-".repeat(75));
        System.out.printf("  Total: %d producto(s)%n", productos.size());
    }

    // ── FORMULARIOS DE ENTRADA ────────────────────────────────

    /**
     * Solicita los datos de una categoría.
     *
     * @return array de String: [nombre, descripcion, activa("s"/"n")]
     */
    public String[] pedirDatosCategoria() {
        System.out.println("\n  -- Datos de la categoría --");
        System.out.print("  Nombre: ");
        String nombre = scanner.nextLine().trim();

        System.out.print("  Descripción (Enter para omitir): ");
        String descripcion = scanner.nextLine().trim();
        if (descripcion.isEmpty()) descripcion = "Sin descripción";

        System.out.print("  ¿Activa? (s/n, default s): ");
        String activa = scanner.nextLine().trim().toLowerCase();

        return new String[]{nombre, descripcion, activa};
    }

    /**
     * Solicita los datos de un producto.
     *
     * @param categorias Lista de categorías disponibles para mostrar.
     * @return array de String: [nombre, descripcion, precio, cantidad, categoriaId]
     *         o null si el usuario cancela o ingresa datos inválidos.
     */
    public String[] pedirDatosProducto(List<Categoria> categorias) {
        System.out.println("\n  -- Datos del producto --");

        System.out.println("  Categorías disponibles:");
        for (Categoria cat : categorias) {
            System.out.printf("    [%d] %s%n", cat.getId(), cat.getNombre());
        }

        System.out.print("\n  Nombre: ");
        String nombre = scanner.nextLine().trim();

        // ✏️ EJERCICIO J: Pide descripcion, precio, cantidad y categoriaId.
        // Usa try-catch para validar que precio, cantidad y categoriaId sean numéricos.
        // Retorna null si el usuario ingresa valores no numéricos.
        // ── TU CÓDIGO AQUÍ ──────────────────────────────────────────
        System.out.print("  Descripción: ");
        String descripcion = scanner.nextLine().trim();
        if (descripcion.isEmpty()) descripcion = "Sin descripción";

        try {
            System.out.print("  Precio: ");
            String precio = scanner.nextLine().trim();
            Double.parseDouble(precio); // Valida que sea número

            System.out.print("  Cantidad: ");
            String cantidad = scanner.nextLine().trim();
            Integer.parseInt(cantidad);

            System.out.print("  ID de categoría: ");
            String catId = scanner.nextLine().trim();
            Integer.parseInt(catId);

            return new String[]{nombre, descripcion, precio, cantidad, catId};
        } catch (NumberFormatException e) {
            System.out.println("  ❌ Precio, cantidad y categoría deben ser números.");
            return null;
        }
        // ─────────────────────────────────────────────────────────────
    }

    /**
     * Pide un ID numérico al usuario.
     *
     * @param entidad Nombre de la entidad (para el mensaje).
     * @return int con el ID, o -1 si no es válido.
     */
    public int pedirId(String entidad) {
        System.out.print("  ID del " + entidad + ": ");
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("  ❌ El ID debe ser un número entero.");
            return -1;
        }
    }

    // ── MENSAJES ──────────────────────────────────────────────

    /** Imprime un mensaje informativo. */
    public void mostrarMensaje(String msg) {
        System.out.println("\n  " + msg);
    }

    /** Imprime un mensaje de error. */
    public void mostrarError(String msg) {
        System.out.println("\n  ❌ Error: " + msg);
    }

    /** Pide confirmación al usuario (s/n). */
    public boolean confirmar(String pregunta) {
        System.out.print("  " + pregunta + " (s/n): ");
        return scanner.nextLine().trim().equalsIgnoreCase("s");
    }

    /** Mensaje de cierre. */
    public void despedida() {
        System.out.println("\n  👋 Sistema cerrado. ¡Hasta luego!\n");
        scanner.close();
    }
}
