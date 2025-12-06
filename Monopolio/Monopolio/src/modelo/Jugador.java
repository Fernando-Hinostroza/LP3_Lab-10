package modelo;

// importa color para asignar un color representativo a cada jugador
import java.awt.Color;

// importa listas para guardar las propiedades que tiene el jugador
import java.util.ArrayList;
import java.util.List;

public class Jugador {

    private String nombre; // guarda el nombre del jugador en texto
    private int dinero; // almacena cuanto dinero tiene el jugador en este momento
    private int posicion; // posicion actual del jugador en el tablero
    private Color color; // color que identifica visualmente al jugador
    private List<CasillaPropiedad> propiedades; // lista de propiedades que el jugador posee

    public Jugador(String nombre, int dineroInicial, Color color) {
        this.nombre = nombre; // asigna el nombre recibido
        this.dinero = dineroInicial; // asigna el dinero con el que empieza el jugador
        this.color = color; // coloca el color usado en la interfaz del juego
        this.posicion = 0; // todos los jugadores inician en la casilla salida
        this.propiedades = new ArrayList<>(); // crea la lista vacia de propiedades
    }

    public String mover(int pasos) {
        String msg = ""; // mensaje para avisar si paso por salida
        if (posicion + pasos >= 20) { 
            this.dinero += 500; // agrega bono por cruzar la casilla salida
            msg = nombre + " pasó por SALIDA. ¡Ganaste S/500!\n"; // mensaje para avisar el bono recibido
        }
        this.posicion = (this.posicion + pasos) % 20; // mueve al jugador usando modulo para ciclo del tablero
        return msg; // retorna mensaje segun lo que ocurrio
    }

    public void pagar(Jugador propietario, int monto) {
        int pagoReal = Math.min(this.dinero, monto); // calcula cuanto puede pagar sin quedar negativo
        this.dinero -= pagoReal; // resta el dinero que el jugador paga
        propietario.dinero += pagoReal; // aumenta el dinero del jugador que cobra
    }
    
    public int serRobado(int monto) {
        int robado = Math.min(this.dinero, monto); // determina cuanto se puede robar sin que sea mas del dinero actual
        this.dinero -= robado; // descuenta el dinero robado
        return robado; // devuelve cuanto fue robado realmente
    }

    public void cobrar(int monto) { this.dinero += monto; } // suma dinero al jugador cuando recibe un premio

    public boolean comprarPropiedad(CasillaPropiedad propiedad) {
        if (this.dinero >= propiedad.getPrecio()) { // verifica si tiene dinero suficiente para comprar
            this.dinero -= propiedad.getPrecio(); // descuenta el precio de compra
            this.addPropiedad(propiedad); // agrega la propiedad al jugador
            return true; // devuelve true indicando que se compro correctamente
        }
        return false; // devuelve false si el dinero no alcanzo
    }
    
    public boolean mejorarPropiedad(CasillaPropiedad propiedad, int costo) {
        if (this.dinero >= costo) { // revisa si tiene dinero suficiente para mejorar la propiedad
            this.dinero -= costo; // descuenta el costo de la mejora
            return true; // devuelve true indicando que se logro mejorar
        }
        return false; // devuelve false si no alcanza el dinero
    }
    
    public void addPropiedad(CasillaPropiedad propiedad) {
        this.propiedades.add(propiedad); // agrega la propiedad a la lista del jugador
        propiedad.setPropietario(this); // marca la propiedad como propiedad del jugador
    }

    public String getNombre() { return nombre; } // devuelve el nombre del jugador
    public int getDinero() { return dinero; } // devuelve la cantidad de dinero actual
    public int getPosicion() { return posicion; } // devuelve la posicion del jugador en el tablero
    public Color getColor() { return color; } // devuelve el color asignado al jugador
    public List<CasillaPropiedad> getPropiedades() { return propiedades; } // devuelve la lista de propiedades del jugador
    public void setDinero(int dinero) { this.dinero = dinero; } // permite cambiar manualmente el dinero del jugador
    public void setPosicion(int posicion) { this.posicion = posicion; } // setea la posicion manualmente
}
