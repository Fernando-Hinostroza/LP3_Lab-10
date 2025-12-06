package modelo;

import controlador.ControladorJuego;	// Importamos ControladorJuego
import java.util.Random;	// Importamos para numeros aleatorios

public class CasillaEspecial extends Casilla {	// Extendemos la clase Casilla para darle funciones especiales a ciertas casillas
    private Random random = new Random();

    public CasillaEspecial(String nombre, int posicion) {	// Inicializamos una casilla especial con nombre y posicion
        super(nombre, posicion);	// Llamamos al constructor de la clase padre Casilla
    }

    @Override
    public String alCaer(ControladorJuego controlador) {	// Sobreescribimos el metodo de la clase padre para impletar comportamientos nuevos
        controlador.setEstadoJuego(EstadoJuego.TURNO_TERMINADO);	// Cambia el estado del juego a TURNO_TERMINADO
        Jugador jugador = controlador.getJuego().getJugadorActual();	// Obtenemos el jugador que esta en turno

        // IMPLEMTACIÓN LÓGICA DE MONOPOLIO CLÁSICO
        
        if (posicion == 15) {	// Verificamos que la casilla en la que estamos sea la 15(A LA CARCEL)
            jugador.setPosicion(5);	// Movemos al jugador a la posicion 5(CARCEL)
            return "¡A LA CÁRCEL! Vas directo a la prisión (Retrocede casilla)";
        }

        // Evaluamos elresto de casilla con un switch para mostrar por pantalla sus comportamientos
        switch (nombre) {
            case "GO":
                return "¡GO! Cobras tu salario.";
            case "EN LA CARCEL":
                return "Solo de visita.";
            case "PARADA LIBRE":
                return "Parada Libre. Descansa.";
            
            // Cartas de Suerte/Cofre con eventos aleatorios
            case "Suerte":
            case "Cofre":
                int evento = random.nextInt(3);	// Generamos un numero aleatorio en 0 y 2
                if (evento == 0) {
                    jugador.cobrar(200);
                    return "El banco te paga un dividendo de S/200.";	// Evento positivo cobrar dinero.
                } else if (evento == 1) {
                    jugador.serRobado(100);	// Evento positivo pagar multa
                    return "Multa por exceso de velocidad: S/100.";
                } else {
                    return "Avanzas hasta la casilla de Salida (GO).";	// El juador avanzara hasta la casilla GO

                }
                
            default:
                return "Casilla especial: " + nombre;
        }
    }
}