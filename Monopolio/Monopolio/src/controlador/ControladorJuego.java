package controlador;

import modelo.*; // importa todas las clases del modelo
import vista.VentanaPrincipal; // importa la vista principal
import javax.swing.JOptionPane; // para cuadros de dialogo
import javax.swing.SwingWorker; // para mover fichas en segundo plano
import java.awt.event.ActionListener; // para los listeners
import java.util.List; // para listas

public class ControladorJuego {
    
    private Juego juego; // referencia al objeto juego
    private VentanaPrincipal vista; // referencia a la ventana principal
    private ControladorBD controladorBD; // referencia al controlador de base de datos

    public ControladorJuego(Juego juego, VentanaPrincipal vista, ControladorBD cbd) {
        this.juego = juego; // asigna el juego recibido
        this.vista = vista; // asigna la vista recibida
        this.controladorBD = cbd; // asigna el controlador bd recibido

        // agrega observer al panel de control para actualizar interfaz automaticamente
        this.juego.agregarObservador(vista.getPanelControl());
        // agrega observer al panel del tablero para actualizar fichas automaticamente
        this.juego.agregarObservador(vista.getPanelTablero());

        // listener para lanzar dados usando patron command
        this.vista.getPanelControl().addLanzarDadosListener(e -> new ComandoLanzar(this).ejecutar());
        
        // listener para ejecutar accion de comprar propiedad
        this.vista.getPanelControl().addComprarListener(e -> ejecutarAccion());
        // listener para ejecutar accion de vender propiedad
        this.vista.getPanelControl().addVenderListener(e -> venderPropiedad());

        // listener para avanzar al siguiente turno
        this.vista.getPanelControl().addSiguienteTurnoListener(e -> {
            juego.siguienteTurno(); // avanza al siguiente jugador
            // muestra en el log de la interfaz el nombre del jugador en turno
            vista.getPanelControl().logMensaje("Turno de: " + juego.getJugadorActual().getNombre());
        });
        
        // listener para guardar partida
        this.vista.getPanelControl().addGuardarListener(e -> {
            // solicita nombre de la partida al usuario
            String n = JOptionPane.showInputDialog(vista, "Nombre de la partida:");
            // si el nombre no es vacio guarda partida en base de datos
            if(n != null && !n.trim().isEmpty()) controladorBD.guardarPartida(juego, n);
        });
        
        // listener para cargar partida
        this.vista.getPanelControl().addCargarListener(e -> cargarPartida());
    }

    public void iniciarJuego() {
        List<Casilla> casillas = controladorBD.cargarTablero(); // carga todas las casillas desde bd
        juego.getTablero().setCasillas(casillas); // asigna las casillas al tablero del juego
        // inicializa la geometria visual del tablero segun numero de casillas
        vista.getPanelTablero().inicializarGeometria(juego.getTablero().getNumeroCasillas());
        // coloca fichas iniciales de cada jugador en el tablero
        vista.getPanelTablero().colocarFichasIniciales(juego.getJugadores());
        juego.notificarCambio(); // notifica a los observadores para actualizar interfaz
    }

    public Juego getJuego() { return juego; } // getter del juego
    public VentanaPrincipal getVista() { return vista; } // getter de la vista
    public void setEstadoJuego(EstadoJuego estado) { juego.setEstado(estado); } // cambia el estado del juego
    public void habilitarBotonAccion(boolean h, String t) { 
        // habilita o deshabilita el boton de accion en el panel de control con texto t
        vista.getPanelControl().configurarBotonAccion(h, t); 
    }

    public void iniciarMovimiento(Jugador j, int pasos) {
        int inicio = j.getPosicion(); // guarda la posicion inicial del jugador
        String msg = j.mover(pasos); // mueve jugador segun pasos y devuelve mensaje
        vista.getPanelControl().logMensaje("Lanzaste " + pasos + ". " + msg); // muestra mensaje en log
        juego.setEstado(EstadoJuego.ESPERANDO_ACCION); // cambia estado a espera de accion
        new MoverFichaWorker(j, inicio, pasos).execute(); // inicia animacion de movimiento
    }

    private void ejecutarAccion() {
        // obtiene la casilla donde cayo el jugador actual
        Casilla c = juego.getTablero().getCasilla(juego.getJugadorActual().getPosicion());
        
        if(c instanceof CasillaPropiedad) { // si la casilla es una propiedad
            CasillaPropiedad p = (CasillaPropiedad) c;
            Jugador j = juego.getJugadorActual(); // jugador en turno
            
            if (p.getPropietario() == null) { // si propiedad sin dueño
                if (j.comprarPropiedad(p)) { // intenta comprar
                    // muestra mensaje exito
                    vista.getPanelControl().logMensaje("¡ADQUIRIDO! " + p.getNombre() + " por S/" + p.getPrecio());
                } else { 
                    // muestra mensaje no hay dinero
                    vista.getPanelControl().logMensaje("No tienes suficiente dinero.");
                }
            } else if (p.getPropietario() == j) { // si propiedad del jugador
                if (j.mejorarPropiedad(p, p.getCostoMejora())) { // intenta mejorar
                    p.subirNivel(); // incrementa nivel
                    // mensaje de mejora realizada
                    vista.getPanelControl().logMensaje("¡MEJORADO! " + p.getNombre() + " a Nivel " + p.getNivel() + " por S/" + p.getCostoMejora());
                } else { 
                    // mensaje no hay dinero para mejorar
                    vista.getPanelControl().logMensaje("Necesitas S/" + p.getCostoMejora() + " para construir.");
                }
            }
        }
        juego.setEstado(EstadoJuego.TURNO_TERMINADO); // finaliza turno
    }

    private void venderPropiedad() {
        Jugador actual = juego.getJugadorActual(); // jugador en turno
        List<CasillaPropiedad> props = actual.getPropiedades(); // obtiene sus propiedades
        
        if(props.isEmpty()) { 
            // mensaje sin propiedades
            vista.getPanelControl().logMensaje("No tienes propiedades para vender."); 
            return; 
        }

        // muestra cuadro de dialogo para elegir propiedad a vender
        Object sel = JOptionPane.showInputDialog(
            vista, 
            "Selecciona la propiedad a vender (Recibes 50%):", 
            "Vender Propiedad de " + actual.getNombre(),
            JOptionPane.QUESTION_MESSAGE, 
            null, 
            props.stream().map(CasillaPropiedad::getNombre).toArray(), 
            null
        );

        if(sel != null) { // si selecciono una propiedad
            String nombreSel = (String) sel;
            CasillaPropiedad aVender = null;
            
            for(CasillaPropiedad p : props) { // busca propiedad seleccionada
                if(p.getNombre().equals(nombreSel)) { aVender = p; break; }
            }

            if (aVender != null) { 
                if (aVender.getPropietario() != actual) { // valida que sea propietario
                    vista.getPanelControl().logMensaje("ERROR: ¡Esa propiedad no es tuya!");
                    return;
                }

                int valorVenta = aVender.getPrecio() / 2; // calcula 50% del precio
                actual.cobrar(valorVenta); // paga al jugador
                props.remove(aVender); // elimina propiedad de jugador
                aVender.reiniciar(); // reinicia propiedad
                
                // mensaje de venta exitosa
                vista.getPanelControl().logMensaje("¡" + actual.getNombre() + " vendio " + aVender.getNombre() + " por S/" + valorVenta + "!");
                juego.notificarCambio(); // notifica cambio a observadores
            }
        }
    }
    
    private void cargarPartida() {
        // pide id de la partida
        String id = JOptionPane.showInputDialog(vista, "ID de partida:");
        try {
            // carga juego desde bd
            Juego j = controladorBD.cargarPartida(Integer.parseInt(id), juego.getTablero());
            if(j != null) {
                ControladorJuego.this.juego = j; // asigna juego cargado
                j.agregarObservador(vista.getPanelControl()); // agrega observer panel control
                j.agregarObservador(vista.getPanelTablero()); // agrega observer tablero
                vista.setJuego(j); // actualiza juego en vista
                j.notificarCambio(); // notifica cambio a observadores
                vista.getPanelControl().logMensaje("Partida cargada correctamente."); // mensaje exito
            } else {
                vista.getPanelControl().logMensaje("No se encontro la partida."); // mensaje fallo
            }
        } catch(Exception ex) {
            vista.getPanelControl().logMensaje("ID invalido."); // mensaje error formato
        }
    }

    private class MoverFichaWorker extends SwingWorker<Void, Integer> { // clase interna para animacion de movimiento
        private Jugador jugador; // jugador a mover
        private int posInicial, totalPasos; // posicion inicial y pasos totales
        
        public MoverFichaWorker(Jugador j, int inicio, int pasos) { 
            this.jugador = j; this.posInicial = inicio; this.totalPasos = pasos; 
        }
        
        @Override protected Void doInBackground() throws Exception { // animacion en segundo plano
            for (int i = 0; i < totalPasos; i++) { 
                publish((posInicial + 1 + i) % juego.getTablero().getNumeroCasillas()); // envia posicion a process
                Thread.sleep(150); // pausa entre pasos
            }
            return null;
        }
        
        @Override protected void process(List<Integer> chunks) { 
            // actualiza ficha en tablero a la ultima posicion publicada
            vista.getPanelTablero().actualizarPosicionFicha(jugador, chunks.get(chunks.size()-1)); 
        }
        
        @Override protected void done() { 
            Casilla casilla = juego.getTablero().getCasilla(jugador.getPosicion()); // obtiene casilla final
            String msg = casilla.alCaer(ControladorJuego.this); // ejecuta efecto de la casilla
            vista.getPanelControl().logMensaje(msg); // muestra mensaje en log
            juego.notificarCambio(); // notifica cambio a los observadores
        }
    }
}
