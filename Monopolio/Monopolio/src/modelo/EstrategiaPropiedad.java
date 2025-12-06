package modelo;

import controlador.ControladorJuego; // importa el controlador para manejar las acciones del turno y decidir que botones activar

// estrategia que maneja la logica al caer en una casilla de propiedad del tablero
public class EstrategiaPropiedad implements EstrategiaCasilla {

    @Override
    public String ejecutar(Casilla casilla, ControladorJuego controlador) {

        CasillaPropiedad propiedad = (CasillaPropiedad) casilla; // convierte la casilla generica en una casilla de propiedad
        Jugador jugadorActual = controlador.getJuego().getJugadorActual(); // obtiene al jugador que esta jugando su turno
        
        if (propiedad.getPropietario() == null) {

            // si la propiedad no tiene propietario habilita el boton para que el jugador pueda comprarla
            controlador.habilitarBotonAccion(true, "Adquirir (S/ " + propiedad.getPrecio() + ")");

            // cambia el estado del juego para esperar la decision del jugador
            controlador.setEstadoJuego(EstadoJuego.ESPERANDO_ACCION);

            // mensaje indicando que la propiedad esta disponible
            return "¡Zona disponible! Puedes adquirir " + propiedad.getNombre();
            
        } else if (propiedad.getPropietario() == jugadorActual) {

            // si el jugador ya es el dueno habilita el boton para construir nivel extra en esa casilla
            int costo = propiedad.getCostoMejora();

            // muestra el costo de la mejora para que el jugador decida si quiere construir
            controlador.habilitarBotonAccion(true, "Construir (S/ " + costo + ")");

            // el juego espera que el jugador confirme si quiere mejorar la propiedad
            controlador.setEstadoJuego(EstadoJuego.ESPERANDO_ACCION);

            // mensaje que avisa sobre el nivel de construccion siguiente
            return "Tu territorio. ¿Construir Nivel " + (propiedad.getNivel() + 1) + "?";
            
        } else {

            // si el jugador cayo en una propiedad ajena se calcula la renta dependiendo del nivel construido
            int renta = propiedad.getAlquilerBase() * (1 + propiedad.getNivel());

            // el jugador paga automaticamente al propietario de la casilla
            jugadorActual.pagar(propiedad.getPropietario(), renta);

            // despues de pagar termina el turno del jugador porque no puede hacer nada mas
            controlador.setEstadoJuego(EstadoJuego.TURNO_TERMINADO);

            // mensaje final indicando cuanto pago y a quien
            return "Pagaste renta a " + propiedad.getPropietario().getNombre() + ": S/ " + renta;
        }
    }
}
