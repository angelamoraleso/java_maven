package inventario.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * ============================================================
 *  Clase: Conexion
 *  CAPA: Infraestructura / Acceso a datos
 *  Responsabilidad: Gestionar la conexión JDBC a MariaDB.
 * ============================================================
 *
 *  ┌────────────────────────────────────────────────────────┐
 *  │  JDBC (Java Database Connectivity)                     │
 *  │  Es la API estándar de Java para conectarse a bases    │
 *  │  de datos relacionales. Funciona con cualquier BD      │
 *  │  que tenga un driver JDBC (MySQL, MariaDB, Oracle...). │
 *  │                                                        │
 *  │  Equivalente Python: mysql.connector                   │
 *  └────────────────────────────────────────────────────────┘
 *
 *  ┌────────────────────────────────────────────────────────┐
 *  │  CHECKLIST ANTES DE EJECUTAR                           │
 *  │  1. XAMPP corriendo con el módulo MySQL activo         │
 *  │  2. BD creada: ejecutar setup_inventario.sql           │
 *  │  3. Dependencia mysql-connector-java en pom.xml        │
 *  │  4. Ajustar URL, USER, PASSWORD si difieren            │
 *  └────────────────────────────────────────────────────────┘
 */
public class Conexion {

    // ── CONSTANTES DE CONFIGURACIÓN ───────────────────────────
    // static final = constante de clase (equivale a DB_CONFIG en Python)
    private static final String URL      =
            "jdbc:mysql://localhost:3306/inventario_db" +
            "?useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true";
    private static final String USER     = "root";
    private static final String PASSWORD = ""; // En XAMPP: vacío por defecto

    /**
     * Obtiene una nueva conexión a MariaDB/MySQL.
     *
     * @return objeto Connection listo para usar, o null si falla.
     *
     * IMPORTANTE: La conexión devuelta DEBE cerrarse en el DAO
     * (en un bloque finally), para no agotar el pool de conexiones.
     */
    public static Connection obtener() {
        try {
            // DriverManager busca el driver adecuado según la URL
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            return conn;
        } catch (SQLException e) {
            System.out.println("\n❌ Error al conectar con MariaDB: " + e.getMessage());
            System.out.println("   Verifica que XAMPP esté activo y la BD exista.");
            return null;
        }
    }

    /**
     * Cierra una conexión de forma segura.
     *
     * @param conn Conexión a cerrar (puede ser null).
     */
    public static void cerrar(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.out.println("⚠️  Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
