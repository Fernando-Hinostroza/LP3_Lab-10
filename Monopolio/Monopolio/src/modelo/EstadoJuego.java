package modelo;
// Representa los diferentes estados por los que puede pasar el flujo del juego durante la partida.
public enum EstadoJuego { INICIO_TURNO, ESPERANDO_ACCION, TURNO_TERMINADO }
// INICIO_TURNO, 	Estado cuando un jugador comienza su turno
// TIRAR_DADOS,		Estado en el que el jugador debe lanzar los dados
// MOVER_JUGADOR,   Estado que indica que el jugador debe moverse en el tablero
// ACCION_CASILLA,  Estado donde se ejecuta la acción de la casilla donde cayó
// FIN_TURNO        Estado que marca el final del turno del jugador
