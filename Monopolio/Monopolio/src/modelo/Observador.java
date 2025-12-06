package modelo;

// esta interfaz define el comportamiento basico que debe tener cualquier clase que quiera recibir avisos de cambios
// se usa en el patron observador donde un sujeto notifica a varios observadores sobre un cambio en su estado
// esto ayuda a separar la logica del juego de la interfaz grafica o de otros componentes evitando dependencias fuertes
public interface Observador {

    // este metodo se ejecuta cada vez que el sujeto cambia su estado y quiere avisar a sus observadores
    void actualizar();   // metodo que permite refrescar datos o redibujar componentes segun sea necesario
}
