package modelo;

import java.awt.Color; // color para diferenciar visualmente a cada jugador en el tablero
import java.util.ArrayList; // permite crear listas de jugadores de forma dinamica
import java.util.List; // interfaz general usada para manejar colecciones de jugadores

// clase juego que controla el flujo principal del juego y notifica cambios a los observadores
public class Juego extends Sujeto { 
    
    private Tablero tablero; // tablero del juego contiene casillas y posiciones
    private List<Jugador> jugadores; // lista con todos los jugadores de la partida
    private int indiceJugadorActual; // indica que jugador esta en su turno actual
    private Dado dado; // dado usado para generar movimientos aleatorios
    private EstadoJuego estado; // estado actual del turno para controlar lo que se permite hacer

    public Juego() {
        this.tablero = new Tablero(); // crea el tablero de juego con todas sus casillas
        this.jugadores = new ArrayList<>(); // crea la lista donde se agregaran los jugadores
        this.jugadores.add(new Jugador("Jugador 1", 3200, Color.RED)); // jugador inicial con dinero y color
        this.jugadores.add(new Jugador("Jugador 2", 3200, Color.BLUE)); // segundo jugador con su color
        this.indiceJugadorActual = 0; // el juego empieza con el jugador 1 como turno inicial
        this.dado = new Dado(); // crea el dado que se usara para mover a los jugadores
        this.estado = EstadoJuego.INICIO_TURNO; // define que el turno comienza en estado inicial
    }

    public void siguienteTurno() {
        if (estado == EstadoJuego.INICIO_TURNO) return; // evita avanzar turno si aun no se termino el actual
        
        indiceJugadorActual = (indiceJugadorActual + 1) % jugadores.size(); // avanza al siguiente jugador en ciclo
        
        estado = EstadoJuego.INICIO_TURNO; // reinicia el estado al inicio del turno siguiente
        
        notificarObservadores(); // avisa a la interfaz que hubo un cambio en el turno
    }

    public Tablero getTablero() { return tablero; } // retorna el tablero para acceder a casillas
    public List<Jugador> getJugadores() { return jugadores; } // retorna la lista completa de jugadores
    public Jugador getJugadorActual() { return jugadores.get(indiceJugadorActual); } // devuelve el jugador del turno
    public Dado getDado() { return dado; } // retorna el dado para lanzar desde el controlador
    public EstadoJuego getEstado() { return estado; } // devuelve el estado del turno actual

    public void setEstado(EstadoJuego estado) {
        this.estado = estado; // actualiza el estado del juego
        notificarObservadores(); // avisa cambios a la vista
    }
    
    public void setJugadores(List<Jugador> jugadores) {
        this.jugadores = jugadores; // reemplaza la lista de jugadores por otra
        notificarObservadores(); // avisa a la interfaz que hay cambios
    }
    
    public void setIndiceJugadorActual(int indice) {
        this.indiceJugadorActual = indice; // cambia manualmente el jugador activo
        notificarObservadores(); // notifica el cambio
    }
    
    public void notificarCambio() { notificarObservadores(); } // metodo para disparar notificaciones manuales
}
