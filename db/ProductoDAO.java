package inventario.db;

import inventario.model.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 *  Clase: ProductoDAO
 *  CAPA: Acceso a datos
 *  Responsabilidad: CRUD para la tabla 'productos' con JOIN.
 * ============================================================
 */
public class ProductoDAO {

    // SQL base reutilizable (JOIN con categorias para traer nombre)
    private static final String SQL_BASE =
        "SELECT p.id, p.nombre, p.descripcion, p.precio, p.cantidad, " +
        "       p.categoria_id, c.nombre AS categoria_nombre " +
        "FROM productos p " +
        "JOIN categorias c ON p.categoria_id = c.id ";

    /**
     * Método privado: convierte un ResultSet en un objeto Producto.
     * Centraliza la conversión para no repetir código en cada método.
     */
    private Producto rsAProducto(ResultSet rs) throws SQLException {
        return new Producto(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            rs.getDouble("precio"),
            rs.getInt("cantidad"),
            rs.getInt("categoria_id"),
            rs.getString("categoria_nombre")
        );
    }

    // ── CREATE ────────────────────────────────────────────────
    /**
     * Inserta un nuevo producto en la BD.
     *
     * ┌──────────────────────────────────────────────────────┐
     * │  FK EN ACCIÓN: categoria_id debe existir en         │
     * │  categorias. MariaDB rechaza el INSERT si no existe. │
     * │  Esto garantiza integridad referencial.              │
     * └──────────────────────────────────────────────────────┘
     *
     * @param producto Objeto a persistir (sin id).
     * @return true si el INSERT fue exitoso.
     */
    public boolean crear(Producto producto) {
        String sql = "INSERT INTO productos (nombre, descripcion, precio, cantidad, categoria_id) " +
                     "VALUES (?, ?, ?, ?, ?)";
        Connection conn = Conexion.obtener();
        if (conn == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setDouble(3, producto.getPrecio());
            ps.setInt(4, producto.getCantidad());
            ps.setInt(5, producto.getCategoriaId());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) producto.setId(rs.getInt(1));
                System.out.println("✅ Producto creado con id=" + producto.getId());
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.out.println("❌ Error al crear producto: " + e.getMessage());
            return false;
        } finally {
            Conexion.cerrar(conn);
        }
    }

    // ── READ (todos) ──────────────────────────────────────────
    /**
     * Recupera todos los productos con nombre de categoría (JOIN).
     *
     * @return Lista de objetos Producto.
     */
    public List<Producto> obtenerTodos() {
        List<Producto> lista = new ArrayList<>();
        Connection conn = Conexion.obtener();
        if (conn == null) return lista;

        try (PreparedStatement ps = conn.prepareStatement(SQL_BASE + "ORDER BY p.nombre");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(rsAProducto(rs));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error al consultar productos: " + e.getMessage());
        } finally {
            Conexion.cerrar(conn);
        }
        return lista;
    }

    // ── READ (por id) ─────────────────────────────────────────
    /**
     * Busca un producto por su ID.
     *
     * @param id ID del producto.
     * @return Objeto Producto, o null si no existe.
     */
    public Producto obtenerPorId(int id) {
        Connection conn = Conexion.obtener();
        if (conn == null) return null;

        try (PreparedStatement ps = conn.prepareStatement(SQL_BASE + "WHERE p.id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rsAProducto(rs) : null;
        } catch (SQLException e) {
            System.out.println("❌ Error al buscar producto: " + e.getMessage());
            return null;
        } finally {
            Conexion.cerrar(conn);
        }
    }

    // ── READ (por categoría) ───────────────────────────────────
    /**
     * Filtra productos por categoría.
     *
     * @param categoriaId ID de la categoría.
     * @return Lista de productos de esa categoría.
     */
    public List<Producto> obtenerPorCategoria(int categoriaId) {
        List<Producto> lista = new ArrayList<>();
        Connection conn = Conexion.obtener();
        if (conn == null) return lista;

        try (PreparedStatement ps = conn.prepareStatement(
                SQL_BASE + "WHERE p.categoria_id = ? ORDER BY p.nombre")) {
            ps.setInt(1, categoriaId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(rsAProducto(rs));
        } catch (SQLException e) {
            System.out.println("❌ Error al filtrar: " + e.getMessage());
        } finally {
            Conexion.cerrar(conn);
        }
        return lista;
    }

    // ── UPDATE ────────────────────────────────────────────────
    /**
     * ✏️ EJERCICIO G: Implementa el método actualizar().
     * Similar al CategoriaDAO.actualizar() pero con 5 campos:
     * nombre, descripcion, precio, cantidad, categoria_id.
     * El WHERE filtra por id del producto.
     *
     * @param producto Objeto con id y nuevos datos.
     * @return true si se actualizó correctamente.
     */
    public boolean actualizar(Producto producto) {
        String sql = "UPDATE productos SET nombre=?, descripcion=?, precio=?, " +
                     "cantidad=?, categoria_id=? WHERE id=?";
        Connection conn = Conexion.obtener();
        if (conn == null) return false;

        // ── TU CÓDIGO AQUÍ ──────────────────────────────────────────
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setDouble(3, producto.getPrecio());
            ps.setInt(4, producto.getCantidad());
            ps.setInt(5, producto.getCategoriaId());
            ps.setInt(6, producto.getId());
            boolean ok = ps.executeUpdate() > 0;
            if (ok) System.out.println("✅ Producto id=" + producto.getId() + " actualizado.");
            else    System.out.println("⚠️  No se encontró producto con id=" + producto.getId());
            return ok;
        } catch (SQLException e) {
            System.out.println("❌ Error al actualizar producto: " + e.getMessage());
            return false;
        } finally {
            Conexion.cerrar(conn);
        }
        // ─────────────────────────────────────────────────────────────
    }

    // ── DELETE ────────────────────────────────────────────────
    /**
     * Elimina un producto por su ID.
     *
     * @param id ID del producto a eliminar.
     * @return true si se eliminó correctamente.
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM productos WHERE id = ?";
        Connection conn = Conexion.obtener();
        if (conn == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) System.out.println("✅ Producto id=" + id + " eliminado.");
            else    System.out.println("⚠️  No se encontró producto con id=" + id);
            return ok;
        } catch (SQLException e) {
            System.out.println("❌ Error al eliminar: " + e.getMessage());
            return false;
        } finally {
            Conexion.cerrar(conn);
        }
    }
}
