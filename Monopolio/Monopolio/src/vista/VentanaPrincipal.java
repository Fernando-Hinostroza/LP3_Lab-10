package vista;

import modelo.Juego; // importa el modelo del juego
import javax.swing.*; // componentes Swing
import java.awt.*; // layouts y dimensiones

// Ventana principal del juego, contiene el tablero y el panel de control
public class VentanaPrincipal extends JFrame {

    private PanelTablero panelTablero; // panel que dibuja el tablero y fichas
    private PanelControl panelControl; // panel que maneja botones y log del juego
    private Juego juego; // referencia al modelo del juego

    // Constructor principal recibe la instancia del juego
    public VentanaPrincipal(Juego juego) {
        this.juego = juego;
        
        setTitle("Monopolio Avanzado con SQLite"); // título de la ventana
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // cerrar aplicación al cerrar ventana
        setLayout(new BorderLayout(10, 10)); // layout principal con espacios de 10px entre componentes

        // 1. El Tablero (CENTRO) - Se expandirá al agrandar la ventana
        panelTablero = new PanelTablero(juego);
        add(panelTablero, BorderLayout.CENTER); // se coloca en la zona central del BorderLayout

        // 2. El Panel de Control (DERECHA) - Mantendrá su ancho fijo
        panelControl = new PanelControl(juego);
        add(panelControl, BorderLayout.EAST); // se coloca a la derecha del tablero

        // --- CAMBIO: Permitir redimensionar ---
        setResizable(true); // la ventana se puede redimensionar
        setMinimumSize(new Dimension(950, 700)); // tamaño mínimo seguro para no romper el layout

        pack(); // ajusta automáticamente la ventana al tamaño preferido de los componentes
        setLocationRelativeTo(null); // centra la ventana en la pantalla
    }
    
    // Getters para acceder a los paneles desde el controlador
    public PanelTablero getPanelTablero() { return panelTablero; }
    public PanelControl getPanelControl() { return panelControl; }

    // Permite actualizar el juego en la ventana (por ejemplo al cargar partida)
    public void setJuego(Juego nuevoJuego) {
        this.juego = nuevoJuego;
        panelTablero.setJuego(nuevoJuego); // actualiza referencia en panel del tablero
        panelControl.setJuego(nuevoJuego); // actualiza referencia en panel de control
    }
}
