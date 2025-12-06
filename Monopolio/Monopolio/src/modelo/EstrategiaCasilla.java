package modelo;

import controlador.ControladorJuego;

// Define una estrategia que ejecuta la acción asociada a una casilla cuando un jugador cae en ella.

public interface EstrategiaCasilla {
    String ejecutar(Casilla casilla, ControladorJuego controlador);	// Ejecuta la acción de la casilla usando el controlador del juego

}