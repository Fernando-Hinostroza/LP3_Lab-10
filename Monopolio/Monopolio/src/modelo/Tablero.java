package modelo;
import java.util.ArrayList;   // importamos arraylist para manejar listas dinamicas
import java.util.List;        // importamos la interfaz list para trabajar con colecciones

public class Tablero {   // clase que representa el tablero principal del juego
    private List<Casilla> casillas;   // lista que guarda todas las casillas que forman el tablero

    public Tablero() { 
        this.casillas = new ArrayList<>(20);   // creamos una lista vacia con espacio inicial para veinte casillas
    }

    // metodo que permite reemplazar por completo la lista de casillas del tablero
    public void setCasillas(List<Casilla> casillas) { 
        this.casillas = casillas;   // asignamos la nueva lista recibida como parametro
    }

    // metodo para obtener todas las casillas del tablero
    public List<Casilla> getCasillas() { 
        return casillas;   // retornamos la lista completa sin cambios
    }

    // metodo para obtener una casilla especifica segun su posicion dentro de la lista
    public Casilla getCasilla(int posicion) {
        if (posicion >= 0 && posicion < casillas.size())   // verificamos que la posicion este dentro del rango permitido
            return casillas.get(posicion);   // devolvemos la casilla ubicada en la posicion pedida
        return null;   // si la posicion no existe retornamos null como indicador de error
    }

    // metodo para saber cuantas casillas contiene el tablero
    public int getNumeroCasillas() { 
        return casillas.size();   // devolvemos el tamaño actual de la lista de casillas
    }
}
