package main;

import controlador.ControladorBD; // controlador para operaciones con base de datos SQLite
import controlador.ControladorJuego; // controlador principal del juego (MVC)
import modelo.ConexionSQLite; // clase para inicializar la base de datos
import modelo.Juego; // modelo del juego
import vista.VentanaPrincipal; // vista principal (GUI)
import javax.swing.SwingUtilities; // utilidad para ejecutar código en el hilo de eventos Swing

public class Main {
    public static void main(String[] args) {
        // Se asegura que toda la interfaz gráfica se ejecute en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            // Inicializa la base de datos SQLite si aún no existe
            ConexionSQLite.inicializarDB();
            
            // --- PATRÓN MVC ---
            Juego modelo = new Juego(); // instancia del modelo (estado del juego)
            VentanaPrincipal vista = new VentanaPrincipal(modelo); // instancia de la vista (GUI)
            ControladorBD controladorBD = new ControladorBD(); // controlador para operaciones BD
            
            // Controlador principal que conecta el modelo y la vista
            ControladorJuego controlador = new ControladorJuego(modelo, vista, controladorBD);
            
            // Inicializa el tablero, las casillas y las fichas de los jugadores
            controlador.iniciarJuego();
            
            // Muestra la ventana principal al usuario
            vista.setVisible(true);
        });
    }
}
