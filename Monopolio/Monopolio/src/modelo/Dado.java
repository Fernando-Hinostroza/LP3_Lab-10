package modelo;

import java.util.Random;   // Importamos Random para generar valores aleatorios como en un dado real

public class Dado {
    private Random random;   // Objeto Random que usaremos para simular los lanzamientos del dado

    public Dado() { this.random = new Random(); }   // Constructor que inicializa el generador aleatorio

    public int[] lanzar() {   // Metodo que simula el lanzamiento del dado (o dos dados según la regla)
        int dado1 = random.nextInt(6) + 1;   // Genera un número entre 1 y 6 para el primer dado
        int dado2 = 0;   // El segundo dado empieza en cero (solo se lanza si el primero fue 6)

        if (dado1 == 6) { dado2 = random.nextInt(6) + 1; }   // Si el primer dado saca 6, se habilita un segundo lanzamiento

        int total = dado1 + dado2;   // Suma de ambos dados para saber cuántas casillas avanza el jugador

        return new int[]{dado1, dado2, total};   // Retornamos los resultados en un arreglo: dado1, dado2 y el total
    }
}
