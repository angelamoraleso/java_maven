package inventario.model;

/**
 * ============================================================
 *  Clase: Producto
 *  CAPA: Modelo (M en MVC)
 *  Responsabilidad: Representa un Producto con FK a Categoria.
 * ============================================================
 */
public class Producto {

    // ── ATRIBUTOS PRIVADOS ────────────────────────────────────
    private int    id;
    private String nombre;
    private String descripcion;
    private double precio;
    private int    cantidad;
    private int    categoriaId;       // FK → categorias.id
    private String categoriaNombre;   // Solo para mostrar en vista (no persiste aquí)

    // ── CONSTRUCTOR sin id (para nuevos productos) ────────────
    /**
     * Constructor para crear un producto nuevo (sin ID de BD aún).
     *
     * @param nombre       Nombre del producto.
     * @param descripcion  Descripción breve.
     * @param precio       Precio unitario (>= 0).
     * @param cantidad     Unidades en stock (>= 0).
     * @param categoriaId  FK a la tabla categorias.
     */
    public Producto(String nombre, String descripcion,
                    double precio, int cantidad, int categoriaId) {
        this.nombre       = nombre;
        this.descripcion  = descripcion;
        this.categoriaId  = categoriaId;
        // Validaciones: precio y cantidad no pueden ser negativos
        this.precio    = Math.max(0.0, precio);
        this.cantidad  = Math.max(0, cantidad);
    }

    // ── CONSTRUCTOR con id (para registros de la BD) ──────────
    /**
     * Constructor completo para productos recuperados de la BD.
     *
     * @param id              ID en la base de datos.
     * @param nombre          Nombre del producto.
     * @param descripcion     Descripción breve.
     * @param precio          Precio unitario.
     * @param cantidad        Unidades en stock.
     * @param categoriaId     FK a categorias.
     * @param categoriaNombre Nombre de la categoría (de un JOIN).
     */
    public Producto(int id, String nombre, String descripcion,
                    double precio, int cantidad,
                    int categoriaId, String categoriaNombre) {
        this(nombre, descripcion, precio, cantidad, categoriaId);
        this.id              = id;
        this.categoriaNombre = categoriaNombre;
    }

    // ── MÉTODOS DE NEGOCIO ────────────────────────────────────

    /**
     * Indica si el producto está agotado en stock.
     * @return true si cantidad == 0.
     */
    public boolean estaAgotado() {
        return this.cantidad == 0;
    }

    /**
     * Calcula el valor total del inventario para este producto.
     * @return precio * cantidad.
     */
    public double valorTotalStock() {
        return this.precio * this.cantidad;
    }

    // ── GETTERS ───────────────────────────────────────────────
    public int    getId()              { return id; }
    public String getNombre()          { return nombre; }
    public String getDescripcion()     { return descripcion; }
    public double getPrecio()          { return precio; }
    public int    getCantidad()        { return cantidad; }
    public int    getCategoriaId()     { return categoriaId; }
    public String getCategoriaNombre() { return categoriaNombre; }

    // ── SETTERS ───────────────────────────────────────────────
    public void setId(int id)          { this.id = id; }
    public void setNombre(String n)    { if (n != null && !n.isBlank()) this.nombre = n; }
    public void setDescripcion(String d) { this.descripcion = d; }
    public void setPrecio(double p)    { this.precio = Math.max(0, p); }
    public void setCantidad(int c)     { this.cantidad = Math.max(0, c); }
    public void setCategoriaId(int c)  { this.categoriaId = c; }
    public void setCategoriaNombre(String cn) { this.categoriaNombre = cn; }

    // ── toString() ────────────────────────────────────────────
    @Override
    public String toString() {
        String agotado = estaAgotado() ? " [AGOTADO]" : "";
        String cat = (categoriaNombre != null) ? categoriaNombre : "cat_id=" + categoriaId;
        return String.format("[%d] %-25s $%,12.0f  Stock: %3d%-9s  Cat: %s",
                id, nombre, precio, cantidad, agotado, cat);
    }
}
