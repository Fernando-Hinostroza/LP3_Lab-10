package vista;

import modelo.*; // importa todas las clases del modelo
import javax.swing.*; // importa swing para interfaz
import javax.swing.border.EmptyBorder; // importa bordes vacios
import java.awt.*; // importa awt para colores y dimension
import java.awt.event.ActionListener; // importa listeners
import java.util.stream.Collectors; // importa para procesar listas

public class PanelControl extends JPanel implements Observador {
    private Juego juego; // referencia al juego
    private JTextArea areaInfoJugador, areaLog; // areas de texto para info y log
    private JButton botonLanzarDados, botonAccion, botonSiguienteTurno, botonGuardar, botonCargar, botonVender; // botones de control

    public PanelControl(Juego juego) {
        this.juego = juego; // asigna juego
        setLayout(null); // layout manual
        setPreferredSize(new Dimension(300, 620)); // tamaño preferido
        setBackground(new Color(50, 50, 50)); // color de fondo gris oscuro

        // contenedor para la info del jugador
        JPanel panelInfoContainer = new JPanel(new BorderLayout());
        panelInfoContainer.setBounds(15, 15, 270, 220); // posicion y tamaño
        panelInfoContainer.setBackground(new Color(220, 53, 69)); // rojo
        panelInfoContainer.setBorder(new EmptyBorder(0, 0, 0, 0)); // sin borde

        // titulo del area de info
        JLabel tituloInfo = new JLabel("ESTADO DEL JUGADOR", SwingConstants.CENTER);
        tituloInfo.setOpaque(true); 
        tituloInfo.setBackground(new Color(180, 30, 45)); // rojo oscuro
        tituloInfo.setForeground(Color.WHITE); // texto blanco
        tituloInfo.setFont(new Font("SansSerif", Font.BOLD, 14)); // fuente
        tituloInfo.setPreferredSize(new Dimension(270, 35)); // tamaño

        areaInfoJugador = new JTextArea(); 
        areaInfoJugador.setEditable(false); // no editable
        areaInfoJugador.setFont(new Font("Monospaced", Font.BOLD, 12)); // fuente monoespaciada
        areaInfoJugador.setForeground(new Color(50, 50, 50)); // texto gris oscuro
        areaInfoJugador.setBorder(new EmptyBorder(10, 10, 10, 10)); // margen interno

        panelInfoContainer.add(tituloInfo, BorderLayout.NORTH); 
        panelInfoContainer.add(areaInfoJugador, BorderLayout.CENTER); // agrega componentes
        add(panelInfoContainer); // agrega al panel principal

        // area de mensajes log
        areaLog = new JTextArea(); 
        areaLog.setEditable(false); // no editable
        areaLog.setLineWrap(true); // salto de linea automatico
        areaLog.setWrapStyleWord(true); // salto por palabra
        areaLog.setFont(new Font("SansSerif", Font.PLAIN, 11)); // fuente
        areaLog.setBackground(new Color(230, 230, 230)); // color gris claro

        JScrollPane scrollLog = new JScrollPane(areaLog); 
        scrollLog.setBounds(15, 250, 270, 90); // posicion y tamaño
        scrollLog.setBorder(BorderFactory.createLineBorder(Color.GRAY)); // borde gris
        add(scrollLog); // agrega al panel

        // creacion de botones
        botonLanzarDados = crearBotonVistoso("¡LANZAR DADOS!", 15, 360, 270, 45, new Color(40, 167, 69)); add(botonLanzarDados); // verde
        botonAccion = crearBotonVistoso("ACCIÓN", 15, 420, 130, 35, new Color(0, 123, 255)); add(botonAccion); // azul
        botonVender = crearBotonVistoso("VENDER", 155, 420, 130, 35, new Color(255, 140, 0)); add(botonVender); // naranja
        botonSiguienteTurno = crearBotonVistoso("SIGUIENTE TURNO", 15, 470, 270, 45, new Color(23, 162, 184)); add(botonSiguienteTurno); // celeste
        botonGuardar = crearBotonVistoso("Guardar", 15, 530, 130, 30, Color.GRAY); add(botonGuardar); // gris
        botonCargar = crearBotonVistoso("Cargar", 155, 530, 130, 30, Color.GRAY); add(botonCargar); // gris
    }

    // metodo auxiliar para crear botones con estilo
    private JButton crearBotonVistoso(String t, int x, int y, int w, int h, Color bg) {
        JButton b = new JButton(t); 
        b.setBounds(x, y, w, h); // posicion y tamaño
        b.setBackground(bg); // color de fondo
        b.setForeground(Color.WHITE); // color de texto
        b.setFocusPainted(false); // sin borde de foco
        b.setFont(new Font("SansSerif", Font.BOLD, 12)); // fuente
        b.setBorder(BorderFactory.createRaisedBevelBorder()); // borde elevado
        return b;
    }

    // metodos para que el controlador asigne acciones
    public void setJuego(Juego j) { this.juego = j; } // asigna juego
    public void addLanzarDadosListener(ActionListener l) { botonLanzarDados.addActionListener(l); } // listener lanzar
    public void addComprarListener(ActionListener l) { botonAccion.addActionListener(l); } // listener comprar
    public void addVenderListener(ActionListener l) { botonVender.addActionListener(l); } // listener vender
    public void addSiguienteTurnoListener(ActionListener l) { botonSiguienteTurno.addActionListener(l); } // listener siguiente turno
    public void addGuardarListener(ActionListener l) { botonGuardar.addActionListener(l); } // listener guardar
    public void addCargarListener(ActionListener l) { botonCargar.addActionListener(l); } // listener cargar
    
    // escribe mensaje en el area de log
    public void logMensaje(String m) { areaLog.setText(m); }

    // habilita o deshabilita boton accion con texto
    public void configurarBotonAccion(boolean h, String t) { 
        botonAccion.setEnabled(h); 
        botonAccion.setText(t); 
        botonAccion.setBackground(h ? new Color(0, 123, 255) : Color.GRAY); 
    }

    // metodo que se ejecuta cuando cambia el modelo
    @Override
    public void actualizar() {
        if (juego == null || juego.getJugadores().isEmpty()) return; // si no hay juego o jugadores, salir
        Jugador j = juego.getJugadorActual(); // jugador en turno
        
        // lista de propiedades con nivel y precio
        String props = j.getPropiedades().stream()
                .map(p -> p.getNombre() + " (Nvl " + p.getNivel() + " | S/" + p.getPrecio() + ")")
                .collect(Collectors.joining("\n- "));
        
        // muestra info del jugador
        areaInfoJugador.setText("Jugador: " + j.getNombre() + "\nSaldo: S/ " + j.getDinero() + "\nPropiedades:\n" + (props.isEmpty()?"(Ninguna)":"- "+props));
        
        // habilita boton lanzar dados si es inicio de turno
        botonLanzarDados.setEnabled(juego.getEstado() == EstadoJuego.INICIO_TURNO);
        botonLanzarDados.setBackground(juego.getEstado() == EstadoJuego.INICIO_TURNO ? new Color(40, 167, 69) : Color.GRAY);

        // deshabilita boton accion si no esta esperando accion
        if (juego.getEstado() != EstadoJuego.ESPERANDO_ACCION) { 
            botonAccion.setEnabled(false); 
            botonAccion.setText("---"); 
            botonAccion.setBackground(Color.GRAY); 
        }
        
        // habilita boton vender solo si es turno inicio o esperando accion y tiene propiedades
        boolean puedeVender = (juego.getEstado() == EstadoJuego.INICIO_TURNO || juego.getEstado() == EstadoJuego.ESPERANDO_ACCION) && !j.getPropiedades().isEmpty();
        botonVender.setEnabled(puedeVender);
        botonVender.setBackground(puedeVender ? new Color(255, 140, 0) : Color.GRAY);

        // habilita boton siguiente turno si turno terminado o esperando accion
        boolean finTurno = (juego.getEstado() == EstadoJuego.TURNO_TERMINADO || juego.getEstado() == EstadoJuego.ESPERANDO_ACCION);
        botonSiguienteTurno.setEnabled(finTurno);
        botonSiguienteTurno.setBackground(finTurno ? new Color(23, 162, 184) : Color.GRAY);
        
        repaint(); // repinta panel
    }
}
