package inventario.db;

import inventario.model.Categoria;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 *  Clase: CategoriaDAO
 *  CAPA: Acceso a datos (DAO = Data Access Object)
 *  Responsabilidad: CRUD para la tabla 'categorias' en MariaDB.
 * ============================================================
 *
 *  ┌────────────────────────────────────────────────────────┐
 *  │  PreparedStatement vs Statement                        │
 *  │  SIEMPRE usa PreparedStatement con parámetros (?).     │
 *  │  Nunca concatenes: "SELECT * WHERE id=" + id           │
 *  │  Eso es INYECCIÓN SQL — vulnerabilidad crítica.        │
 *  │  PreparedStatement escapa los valores automáticamente. │
 *  └────────────────────────────────────────────────────────┘
 */
public class CategoriaDAO {

    // ── CREATE ────────────────────────────────────────────────
    /**
     * Inserta una nueva categoría en la BD.
     *
     * @param categoria Objeto a persistir (sin id).
     * @return true si el INSERT fue exitoso.
     */
    public boolean crear(Categoria categoria) {
        String sql = "INSERT INTO categorias (nombre, descripcion, activa) VALUES (?, ?, ?)";
        Connection conn = Conexion.obtener();
        if (conn == null) return false;

        // Statement.RETURN_GENERATED_KEYS: permite recuperar el AUTO_INCREMENT
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, categoria.getNombre());
            ps.setString(2, categoria.getDescripcion());
            ps.setBoolean(3, categoria.isActiva());

            int filas = ps.executeUpdate();   // Ejecuta el INSERT

            if (filas > 0) {
                // Recuperar el ID generado por AUTO_INCREMENT
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    categoria.setId(rs.getInt(1));
                }
                System.out.println("✅ Categoría creada con id=" + categoria.getId());
                return true;
            }
            return false;

        } catch (SQLException e) {
            System.out.println("❌ Error al crear categoría: " + e.getMessage());
            return false;
        } finally {
            Conexion.cerrar(conn);  // Siempre cerrar
        }
    }

    // ── READ (todos) ──────────────────────────────────────────
    /**
     * Recupera todas las categorías de la BD.
     *
     * @return Lista de objetos Categoria (vacía si no hay datos).
     */
    public List<Categoria> obtenerTodos() {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT * FROM categorias ORDER BY nombre";
        Connection conn = Conexion.obtener();
        if (conn == null) return lista;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // ┌──────────────────────────────────────────────┐
            // │  ResultSet: cursor sobre las filas resultado │
            // │  rs.next() avanza una fila (como iterador)  │
            // │  rs.getString("col") lee el valor de columna│
            // └──────────────────────────────────────────────┘
            while (rs.next()) {
                lista.add(new Categoria(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getBoolean("activa")
                ));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error al consultar categorías: " + e.getMessage());
        } finally {
            Conexion.cerrar(conn);
        }
        return lista;
    }

    // ── READ (por id) ─────────────────────────────────────────
    /**
     * Busca una categoría por su ID primario.
     *
     * @param id Identificador a buscar.
     * @return Objeto Categoria, o null si no existe.
     */
    public Categoria obtenerPorId(int id) {
        String sql = "SELECT * FROM categorias WHERE id = ?";
        Connection conn = Conexion.obtener();
        if (conn == null) return null;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {   // Si hay resultado...
                return new Categoria(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("descripcion"),
                    rs.getBoolean("activa")
                );
            }
            return null;       // No existe

        } catch (SQLException e) {
            System.out.println("❌ Error al buscar categoría: " + e.getMessage());
            return null;
        } finally {
            Conexion.cerrar(conn);
        }
    }

    // ── UPDATE ────────────────────────────────────────────────
    /**
     * Actualiza los datos de una categoría existente.
     *
     * @param categoria Objeto con id y nuevos datos.
     * @return true si se actualizó al menos 1 fila.
     *
     * ✏️ EJERCICIO F: Completa este método.
     * Pasos:
     *   1. Escribe el SQL UPDATE con 4 parámetros (?, ?, ?, ?)
     *   2. Usa ps.setString / ps.setBoolean / ps.setInt para asignarlos
     *   3. Ejecuta con executeUpdate() y verifica rowcount > 0
     */
    public boolean actualizar(Categoria categoria) {
        String sql = "UPDATE categorias SET nombre=?, descripcion=?, activa=? WHERE id=?";
        Connection conn = Conexion.obtener();
        if (conn == null) return false;

        // ── TU CÓDIGO AQUÍ ─────────────────────────────────────────
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categoria.getNombre());
            ps.setString(2, categoria.getDescripcion());
            ps.setBoolean(3, categoria.isActiva());
            ps.setInt(4, categoria.getId());
            boolean ok = ps.executeUpdate() > 0;
            if (ok) System.out.println("✅ Categoría id=" + categoria.getId() + " actualizada.");
            else    System.out.println("⚠️  No se encontró categoría con id=" + categoria.getId());
            return ok;
        } catch (SQLException e) {
            System.out.println("❌ Error al actualizar: " + e.getMessage());
            return false;
        } finally {
            Conexion.cerrar(conn);
        }
        // ─────────────────────────────────────────────────────────────
    }

    // ── DELETE ────────────────────────────────────────────────
    /**
     * Elimina una categoría por su ID.
     *
     * ⚠️ Si tiene productos asociados, MariaDB rechaza el borrado
     *    (clave foránea con RESTRICT). Esto protege la integridad.
     *
     * @param id ID de la categoría a eliminar.
     * @return true si se eliminó correctamente.
     */
    public boolean eliminar(int id) {
        String sql = "DELETE FROM categorias WHERE id = ?";
        Connection conn = Conexion.obtener();
        if (conn == null) return false;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) System.out.println("✅ Categoría id=" + id + " eliminada.");
            else    System.out.println("⚠️  No se encontró categoría con id=" + id);
            return ok;
        } catch (SQLException e) {
            System.out.println("❌ Error al eliminar: " + e.getMessage());
            System.out.println("   (¿Tiene productos asociados? Elimínalos primero.)");
            return false;
        } finally {
            Conexion.cerrar(conn);
        }
    }
}
