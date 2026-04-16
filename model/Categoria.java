package inventario.model;

/**
 * ============================================================
 *  Clase: Categoria
 *  CAPA: Modelo (M en MVC)
 *  Responsabilidad: Representa la entidad Categoria.
 *                   Solo datos y encapsulamiento. Sin SQL.
 * ============================================================
 *
 *  ┌─────────────────────────────────────────────────────┐
 *  │  PATRÓN MVC - EL MODELO EN JAVA                    │
 *  │  En Java, el Modelo es un POJO (Plain Old Java      │
 *  │  Object): una clase con atributos privados,         │
 *  │  constructor y getters/setters. Sin herencias       │
 *  │  especiales, sin anotaciones de framework.          │
 *  └─────────────────────────────────────────────────────┘
 */
public class Categoria {

    // ── ATRIBUTOS PRIVADOS ────────────────────────────────────
    // En Java: private = solo accesible dentro de esta clase.
    // En Python: self.__nombre (doble guión, por convención).
    private int    id;
    private String nombre;
    private String descripcion;
    private boolean activa;

    // ── CONSTRUCTOR PRINCIPAL ─────────────────────────────────
    /**
     * Crea una nueva Categoria SIN id (para insertar en BD).
     * El id lo asigna la base de datos (AUTO_INCREMENT).
     *
     * @param nombre      Nombre de la categoría.
     * @param descripcion Descripción breve.
     * @param activa      true si está activa.
     */
    public Categoria(String nombre, String descripcion, boolean activa) {
        this.nombre      = nombre;
        this.descripcion = descripcion;
        this.activa      = activa;
        this.id          = 0; // 0 = sin id asignado aún
    }

    // ── CONSTRUCTOR CON ID (para datos recuperados de la BD) ──
    /**
     * Crea una Categoria con todos sus datos ya definidos.
     * Se usa al recuperar registros existentes de la BD.
     *
     * @param id          Identificador de la BD.
     * @param nombre      Nombre de la categoría.
     * @param descripcion Descripción breve.
     * @param activa      Estado de la categoría.
     */
    public Categoria(int id, String nombre, String descripcion, boolean activa) {
        this(nombre, descripcion, activa); // Llama al constructor anterior
        this.id = id;
    }

    // ── GETTERS ───────────────────────────────────────────────
    // Getters: métodos de solo lectura. Equivalen a @property en Python.

    /** @return El id de la categoría (0 si no está en BD aún). */
    public int getId()          { return id; }

    /** @return El nombre de la categoría. */
    public String getNombre()   { return nombre; }

    /** @return La descripción de la categoría. */
    public String getDescripcion() { return descripcion; }

    /** @return true si la categoría está activa. */
    public boolean isActiva()   { return activa; }

    // ── SETTERS ───────────────────────────────────────────────
    // Setters: permiten modificar con validación. Equivalen a @xxx.setter en Python.

    /** Asigna el id (llamado por el DAO después de un INSERT). */
    public void setId(int id)             { this.id = id; }

    /**
     * Asigna el nombre con validación básica.
     * @param nombre No puede ser null ni vacío.
     */
    public void setNombre(String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            this.nombre = nombre;
        } else {
            System.out.println("Error: el nombre no puede estar vacío.");
        }
    }

    /** Asigna la descripción. */
    public void setDescripcion(String descripcion) {
        this.descripcion = (descripcion != null) ? descripcion : "Sin descripción";
    }

    /** Cambia el estado activo/inactivo. */
    public void setActiva(boolean activa) { this.activa = activa; }

    // ── toString() ────────────────────────────────────────────
    /**
     * Representación legible del objeto.
     * Equivale a __str__ en Python.
     * Se llama automáticamente en System.out.println(categoria).
     */
    @Override
    public String toString() {
        String estado = activa ? "Activa" : "Inactiva";
        return String.format("[%d] %-20s (%s) - %s", id, nombre, estado, descripcion);
    }
}
