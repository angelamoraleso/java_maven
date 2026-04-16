package inventario.controller;

import inventario.db.CategoriaDAO;
import inventario.db.ProductoDAO;
import inventario.model.Categoria;
import inventario.model.Producto;
import inventario.view.InventarioView;
import java.util.List;

/**
 * ============================================================
 *  Clase: InventarioController
 *  CAPA: Controlador (C en MVC)
 *  Responsabilidad: Orquesta Vista ↔ DAOs. No escribe SQL.
 *                   No hace System.out.println directamente.
 * ============================================================
 *
 *  ┌────────────────────────────────────────────────────────┐
 *  │  FLUJO MVC EN CADA OPERACIÓN                           │
 *  │                                                        │
 *  │  1. Vista pide datos al usuario                        │
 *  │  2. Controlador recibe los datos crudos                │
 *  │  3. Controlador construye objetos del Modelo           │
 *  │  4. Controlador llama al DAO (que toca la BD)          │
 *  │  5. Controlador envía resultados a la Vista            │
 *  │  6. Vista presenta los resultados                      │
 *  └────────────────────────────────────────────────────────┘
 */
public class InventarioController {

    // Dependencias del controlador (inyección manual)
    private final InventarioView view;
    private final CategoriaDAO   categoriaDAO;
    private final ProductoDAO    productoDAO;

    /** Constructor: inicializa vista y DAOs. */
    public InventarioController() {
        this.view         = new InventarioView();
        this.categoriaDAO = new CategoriaDAO();
        this.productoDAO  = new ProductoDAO();
    }

    // ── BUCLE PRINCIPAL ───────────────────────────────────────

    /**
     * Punto de entrada: ejecuta el bucle principal del menú.
     * Se llama desde Main.main().
     */
    public void iniciar() {
        boolean corriendo = true;
        while (corriendo) {
            String opcion = view.mostrarMenuPrincipal();
            switch (opcion) {
                case "1" -> menuCategorias();
                case "2" -> menuProductos();
                case "0" -> { view.despedida(); corriendo = false; }
                default  -> view.mostrarError("Opción inválida.");
            }
        }
    }

    // ── SUBMENÚ CATEGORÍAS ────────────────────────────────────

    private void menuCategorias() {
        boolean enMenu = true;
        while (enMenu) {
            String op = view.mostrarMenuCategorias();
            switch (op) {
                case "1" -> listarCategorias();
                case "2" -> crearCategoria();
                case "3" -> actualizarCategoria();
                case "4" -> eliminarCategoria();
                case "0" -> enMenu = false;
                default  -> view.mostrarError("Opción inválida.");
            }
        }
    }

    private void listarCategorias() {
        List<Categoria> lista = categoriaDAO.obtenerTodos();
        view.mostrarCategorias(lista);
    }

    private void crearCategoria() {
        String[] datos = view.pedirDatosCategoria();
        if (datos[0].isEmpty()) {
            view.mostrarError("El nombre no puede estar vacío.");
            return;
        }
        Categoria nueva = new Categoria(
            datos[0],                          // nombre
            datos[1],                          // descripcion
            !datos[2].equals("n")              // activa: true a menos que digan "n"
        );
        categoriaDAO.crear(nueva);
    }

    private void actualizarCategoria() {
        listarCategorias();
        int id = view.pedirId("categoría a actualizar");
        if (id == -1) return;

        Categoria cat = categoriaDAO.obtenerPorId(id);
        if (cat == null) {
            view.mostrarError("No existe categoría con id=" + id);
            return;
        }
        String[] datos = view.pedirDatosCategoria();
        cat.setNombre(datos[0]);
        cat.setDescripcion(datos[1]);
        cat.setActiva(!datos[2].equals("n"));
        categoriaDAO.actualizar(cat);
    }

    private void eliminarCategoria() {
        listarCategorias();
        int id = view.pedirId("categoría a eliminar");
        if (id == -1) return;
        if (view.confirmar("¿Eliminar categoría id=" + id + "?")) {
            categoriaDAO.eliminar(id);
        }
    }

    // ── SUBMENÚ PRODUCTOS ─────────────────────────────────────

    private void menuProductos() {
        boolean enMenu = true;
        while (enMenu) {
            String op = view.mostrarMenuProductos();
            switch (op) {
                case "1" -> listarProductos();
                case "2" -> crearProducto();
                case "3" -> actualizarProducto();
                case "4" -> eliminarProducto();
                case "5" -> filtrarPorCategoria();
                case "0" -> enMenu = false;
                default  -> view.mostrarError("Opción inválida.");
            }
        }
    }

    private void listarProductos() {
        view.mostrarProductos(productoDAO.obtenerTodos());
    }

    private void crearProducto() {
        List<Categoria> cats = categoriaDAO.obtenerTodos();
        if (cats.isEmpty()) {
            view.mostrarError("No hay categorías. Crea una primero.");
            return;
        }
        String[] datos = view.pedirDatosProducto(cats);
        if (datos == null) return;

        Producto nuevo = new Producto(
            datos[0],                          // nombre
            datos[1],                          // descripcion
            Double.parseDouble(datos[2]),      // precio
            Integer.parseInt(datos[3]),        // cantidad
            Integer.parseInt(datos[4])         // categoriaId
        );
        productoDAO.crear(nuevo);
    }

    /**
     * ✏️ EJERCICIO K: Implementa actualizarProducto().
     * Flujo:
     *  1. Listar productos
     *  2. Pedir ID del producto a actualizar
     *  3. Buscar el producto con productoDAO.obtenerPorId(id)
     *  4. Si no existe, mostrar error y retornar
     *  5. Pedir nuevos datos con view.pedirDatosProducto()
     *  6. Actualizar los atributos del objeto
     *  7. Llamar a productoDAO.actualizar(producto)
     */
    private void actualizarProducto() {
        // ── TU CÓDIGO AQUÍ ──────────────────────────────────────────
        listarProductos();
        int id = view.pedirId("producto a actualizar");
        if (id == -1) return;

        Producto prod = productoDAO.obtenerPorId(id);
        if (prod == null) {
            view.mostrarError("No existe producto con id=" + id);
            return;
        }
        List<Categoria> cats = categoriaDAO.obtenerTodos();
        String[] datos = view.pedirDatosProducto(cats);
        if (datos == null) return;

        prod.setNombre(datos[0]);
        prod.setDescripcion(datos[1]);
        prod.setPrecio(Double.parseDouble(datos[2]));
        prod.setCantidad(Integer.parseInt(datos[3]));
        prod.setCategoriaId(Integer.parseInt(datos[4]));
        productoDAO.actualizar(prod);
        // ─────────────────────────────────────────────────────────────
    }

    private void eliminarProducto() {
        listarProductos();
        int id = view.pedirId("producto a eliminar");
        if (id == -1) return;
        if (view.confirmar("¿Eliminar producto id=" + id + "?")) {
            productoDAO.eliminar(id);
        }
    }

    private void filtrarPorCategoria() {
        listarCategorias();
        int id = view.pedirId("categoría");
        if (id == -1) return;
        view.mostrarProductos(productoDAO.obtenerPorCategoria(id));
    }
}
