package modelo;

import controlador.ControladorJuego; // importa el controlador del juego para manejar acciones del turno
import java.util.Random; // permite generar numeros aleatorios para eventos sorpresa

// clase que ejecuta eventos especiales segun la casilla donde cae el jugador
public class EstrategiaEspecial implements EstrategiaCasilla {

    private Random random = new Random(); // crea un generador random que se usa para decidir eventos y montos

    @Override
    public String ejecutar(Casilla casilla, ControladorJuego controlador) { // metodo que ejecuta lo que pasa cuando un jugador cae en esta casilla
        controlador.setEstadoJuego(EstadoJuego.TURNO_TERMINADO); // marca que el jugador ya termino su turno despues del evento
        Jugador atacante = controlador.getJuego().getJugadorActual(); // obtiene el jugador que esta jugando este turno

        Jugador victima = null; // inicializa la victima que sera un rival del jugador actual
        for(Jugador j : controlador.getJuego().getJugadores()) { // recorre todos los jugadores
            if(j != atacante) { victima = j; break; } // el primero que no sea el jugador actual sera la victima
        }

        if (casilla.getPosicion() == 5) { // este numero representa la esquina donde ocurre un atraco
            if (victima == null) return "No hay a quien robar."; // si solo juega uno no hay victima
            int robo = random.nextInt(400) + 200; // calcula cantidad robada entre 200 y 600
            int robadoReal = victima.serRobado(robo); // aplica robo real dependiendo si la victima tiene dinero suficiente
            atacante.cobrar(robadoReal); // da el dinero robado al jugador atacante
            return "¡ATRACO BANCARIO! Has robado S/" + robadoReal + " a " + victima.getNombre(); // mensaje que se muestra al jugador
        }
        
        if (casilla.getPosicion() == 15) { // esquina opuesta donde ocurre una demolicion
            if (victima == null) return "No hay rivales."; // si no hay mas jugadores no hay victima
            int danio = 300; // monto fijo que el atacante causa a la victima
            int robadoReal = victima.serRobado(danio); // resta dinero a la victima
            atacante.cobrar(robadoReal); // el atacante recibe el dinero quitado
            return "¡DEMOLICIÓN! Destruiste un edificio de " + victima.getNombre() + ". Ganaste S/" + robadoReal; // mensaje de evento
        }

        if (casilla.getNombre().equals("Suerte") || casilla.getNombre().equals("Cofre")) { // si cae en cartas ejecuta un evento random
            int evento = random.nextInt(4); // numero entre 0 y 3 para decidir que carta toca
            switch(evento) {
                case 0:
                    int premio = 200; // premio de loteria
                    atacante.cobrar(premio); // suma dinero al jugador
                    return "¡Lotería Nacional! Ganaste S/" + premio; // texto mostrado
                case 1:
                    int multa = 100; // cantidad que se le quita al jugador
                    atacante.serRobado(multa); // le quita dinero por multa
                    return "¡Exceso de velocidad! Multa de S/" + multa; // texto mostrado
                case 2:
                    atacante.cobrar(50); // devuelven dinero al jugador
                    return "Devolución de impuestos. Recibes S/50"; // mensaje que explica el evento
                case 3:
                    atacante.cobrar(100); // gana 100 como beneficio por herencia
                    return "Heredaste una chacra en provincias. Recibes S/100"; // mensaje correspondiente
            }
        }

        switch (casilla.getNombre()) { // maneja casillas especiales que no son propiedades
            case "SALIDA": return "¡SALIDA! Bono de sueldo recibido."; // casilla donde siempre se gana dinero
            case "Parking": return "Parking Gratis. ¡Toma un descanso!"; // casilla neutral sin efectos negativos
            default: return "Zona segura: " + casilla.getNombre(); // casilla sin efectos solo mensaje informativo
        }
    }
}
