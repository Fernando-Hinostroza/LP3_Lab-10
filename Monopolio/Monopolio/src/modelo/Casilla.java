package modelo;

import controlador.ControladorJuego;	// Importamos la clase ControladorJuego

// Colocamos una clase abstracta para definir todos los tipos de casillas del tablero
public abstract class Casilla {
    protected String nombre;	// Nombre descriptivo de la casilla
    protected int posicion;	// Posición numerica de la casilla en el tablero
    protected EstrategiaCasilla estrategia; // Referencia a la estrategia que definiera el comportamiento de la casilla

    public Casilla(String nombre, int posicion) {	// Creación de objetos nombre(identificador textual) y posicion (ubicación numerica)
        this.nombre = nombre;
        this.posicion = posicion;
    }

    // Geters para obtener el nombre y posicion
    public String getNombre() { return nombre; }
    public int getPosicion() { return posicion; }
    
    // Seter que nos permitira asignar o cambiar el comportamiento de la casilla mediante el patron Strategy
    public void setEstrategia(EstrategiaCasilla estrategia) {
        this.estrategia = estrategia;
    }

    // Ejecuta una accion al caer en una casilla
    public String alCaer(ControladorJuego controlador) {
        if (estrategia != null) {	// Verificamos si ya hay una strategia asignada antes de jecutar
            return estrategia.ejecutar(this, controlador);	// Reasignamos la ejecución a la estrategia
        }
        return "Sin efecto.";	// Mensaje por defecto si no hay una estrategia asignada
    }
}