package controlador;

import modelo.Jugador;   // importamos jugador para poder obtener al jugador actual
import vista.VentanaPrincipal;   // importamos la ventana principal para acceder a la vista del juego
import vista.PanelTablero;   // importamos el panel del tablero para actualizar los dados mostrados

public class ComandoLanzar implements Comando {   // clase que representa el comando para lanzar los dados
    private ControladorJuego controlador;   // guardamos referencia al controlador para operar sobre el juego

    public ComandoLanzar(ControladorJuego controlador) {   // constructor que recibe el controlador para usar sus funciones
        this.controlador = controlador;   // asignamos el controlador recibido a la variable interna
    }

    @Override
    public void ejecutar() {   // metodo que se activa cuando el jugador presiona el boton de lanzar
        Jugador jugador = controlador.getJuego().getJugadorActual();   // obtenemos al jugador que tiene el turno
        int[] dados = controlador.getJuego().getDado().lanzar();   // pedimos al dado que genere valores y los guardamos

        controlador.getVista().getPanelTablero().setValoresDados(   // enviamos los valores al panel del tablero para mostrar los dados
            dados[0],                                                // primer dado siempre existe
            dados[1] > 0 ? dados[1] : 1                              // segundo dado solo existe si fue seis sino se muestra uno
        );
        
        controlador.iniciarMovimiento(jugador, dados[2]);   // iniciamos el movimiento en el tablero segun el total de la suma
    }
}
