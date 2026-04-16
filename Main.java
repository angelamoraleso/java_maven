package inventario;

import inventario.controller.InventarioController;

/**
 * ============================================================
 *  Clase: Main
 *  Responsabilidad: Punto de entrada del sistema.
 *                   Solo crea el controlador y lo inicia.
 * ============================================================
 *
 *  ┌────────────────────────────────────────────────────────┐
 *  │  CHECKLIST ANTES DE EJECUTAR                           │
 *  │  1. XAMPP corriendo con MySQL activo                   │
 *  │  2. BD creada: ejecutar setup_inventario.sql           │
 *  │  3. Maven descargó el conector (Clean & Build)         │
 *  │  4. En NetBeans: Run File (Shift+F6) sobre Main.java   │
 *  └────────────────────────────────────────────────────────┘
 */
public class Main {

    /**
     * Método main: punto de entrada obligatorio en Java.
     * Equivale a if __name__ == '__main__': en Python.
     *
     * @param args Argumentos de línea de comando (no se usan aquí).
     */
    public static void main(String[] args) {
        System.out.println("  Iniciando sistema de inventario...");
        InventarioController controlador = new InventarioController();
        controlador.iniciar();
    }
}
