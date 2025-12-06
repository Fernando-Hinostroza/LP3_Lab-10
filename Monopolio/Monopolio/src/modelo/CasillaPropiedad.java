package modelo;

import controlador.ControladorJuego;	// Importamos ControladorJuego
import java.awt.Color;	// Importamos la clase Color del paquete java.awt para asignar los colores visuales

public class CasillaPropiedad extends Casilla {	// La casilla propiedad se usara para comprar, vender y mejorar segun niveles
    private int precio;	//Precio de la propiedad
    private int alquilerBase;
    private String grupoColor;	// Identificador del grupo de color al que pertenece
    private Jugador propietario;	// Jugador que posee la propiedad
    private int nivel = 0;	// Nivel de construccion y mejoras

    public CasillaPropiedad(String nombre, int posicion, int precio, int alquilerBase, String grupoColor) {	// Incializamos propiedad con todos sus atributos
        super(nombre, posicion);
        this.precio = precio;
        this.alquilerBase = alquilerBase;
        this.grupoColor = grupoColor;
        this.propietario = null;	// Comienza sin propietario
    }

    @Override
    public String alCaer(ControladorJuego controlador) {	// Sobreescribimos el metodo de la clase padre.
        Jugador jugadorActual = controlador.getJuego().getJugadorActual();	// Recibimos el jugador que esta en turno
        
        if (propietario == null) {
            controlador.habilitarBotonAccion(true, "Adquirir (S/ " + precio + ")");	// Habilitamos el boton de Adquirir en la interfaz
            controlador.setEstadoJuego(EstadoJuego.ESPERANDO_ACCION);	// Cambia el estado del juego para esperar la desicion del jugador
            return "¡Zona disponible! Puedes adquirir " + nombre;	// Retornamos el mensaje informativo
            
        } else if (propietario == jugadorActual) {	// Si el jugador es el propietario 
            int costo = getCostoMejora();	// Calculamos el costo para mejorar
            controlador.habilitarBotonAccion(true, "Construir (S/ " + costo + ")");	// Se habilita el boton de construccion
            controlador.setEstadoJuego(EstadoJuego.ESPERANDO_ACCION);	// Se cambia el estado del juego para esperar la desicion del juador
            return "Tu territorio. ¿Construir Nivel " + (nivel + 1) + "? (Cuesta S/" + costo + ")";	// Retornamos el mensaje informativo
            
        } else {	// Pero si otro jugador es el propietario 
            int renta = alquilerBase * (1 + nivel);		// Calcula la renta segun el nivel de la propiedad
            jugadorActual.pagar(propietario, renta);	// Se le entrega el pago al jugador propietario
            controlador.setEstadoJuego(EstadoJuego.TURNO_TERMINADO);	// Se cambia el estado del juego para terminar el turno automaticamente
            return "Pagaste renta a " + propietario.getNombre() + ": S/ " + renta;	// Retornamos el mensaje confirmando el pago
        }
    }

    public void reiniciar() { this.propietario = null; this.nivel = 0; }	// Reinicia la propiedad a su estado inicial sin propietario ni mejoras
    public void subirNivel() { this.nivel++; }	// Incrementa el nivel de construcción de la propiedad en uno
    public int getNivel() { return nivel; }	// Geter para obtener el nivel actual de mejoras de la propiedad.
    public int getCostoMejora() { return precio / 2; }	// Geter para calcular el costo de construir una mejora en una propiedad
    public int getAlquilerBase() { return alquilerBase; }	// Geter obtener la renta base sin mejoras.
    public int getPrecio() { return precio; }	// Geter para obtener el precio de compra de la propiedad.
    public Jugador getPropietario() { return propietario; }	// Geter que nos permite obtener el jugador que posee actualmente esta propiedad.
    public void setPropietario(Jugador propietario) { this.propietario = propietario; }	// Seter para establecer un nuevo propietario para esta propiedad.
    public void limpiarPropietario() { this.propietario = null; }	// Elimina al propietario actual de la propiedad.

    public Color getColorGrupo() {	// Con este geter asiganmos a los nombres de los grupos a colores específicos para su visualización
        switch (grupoColor) {
            case "AZUL_CLARO": return new Color(0, 0, 139);
            case "ROSA": return new Color(255, 105, 180);
            case "NARANJA": return Color.ORANGE;
            case "VERDE": return Color.GREEN;
            default: return Color.LIGHT_GRAY;	// Color por defecto para grupos no especificados
        }
    }
}