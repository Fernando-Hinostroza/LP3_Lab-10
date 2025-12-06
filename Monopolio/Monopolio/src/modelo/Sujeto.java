package modelo;

import java.util.ArrayList;
import java.util.List;

// Clase base que implementa el rol de "Sujeto" en el patron Observador.
// Su funcion es mantener una lista de observadores y avisarles cuando ocurre un cambio.
public class Sujeto {

    // Lista donde se guardan todos los observadores que quieren ser notificados.
    private List<Observador> observadores = new ArrayList<>();

    // Permite registrar un nuevo observador.
    // Se usa cuando una vista o componente quiere enterarse de cambios.
    public void agregarObservador(Observador o) {
        observadores.add(o);
    }

    // Recorre toda la lista y avisa a cada observador que hubo una actualizacion.
    // Se llama tipicamente luego de que el estado del sujeto cambia.
    public void notificarObservadores() {
        for (Observador o : observadores) {
            o.actualizar();   // cada observador decide como reaccionar al cambio
        }
    }
}
