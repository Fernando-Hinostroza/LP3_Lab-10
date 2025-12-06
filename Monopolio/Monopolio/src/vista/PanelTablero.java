package vista;

import modelo.*; // importa todas las clases del modelo
import javax.swing.*; // para componentes swing
import java.awt.*; // para colores, dimension, graficos
import java.awt.geom.AffineTransform; // para transformaciones graficas 2d
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.IOException; // manejo de excepciones de lectura de archivos
import javax.imageio.ImageIO; // para cargar imagenes
import java.net.URL; // para ubicar recursos de imagen

public class PanelTablero extends JPanel implements Observador {
    private Juego juego; // referencia al juego para obtener informacion de jugadores y tablero
    private Map<Jugador, Point> posicionesFichas = new HashMap<>(); // guarda coordenadas de cada ficha en el tablero
    private Map<Integer, Rectangle> geometriaCasillas = new HashMap<>(); // guarda coordenadas y tamaño de cada casilla
    private int ultimoDado1 = 1, ultimoDado2 = 1; // valores de los dados para mostrar en el centro
    private Map<String, Image> imagenes = new HashMap<>(); // imagenes precargadas de casillas y elementos especiales

    // constantes de dimensiones y margenes del tablero para calcular posiciones
    private static final int MARGEN = 10;
    private static final int CONTENIDO_W = 800;
    private static final int CONTENIDO_H = 800;
    private static final int ANCHO_TOTAL = CONTENIDO_W + MARGEN*2;
    private static final int ALTO_TOTAL = CONTENIDO_H + MARGEN*2;
    private static final int ANCHO_ESQUINA = 120; // casillas esquinas grandes
    private static final int ALTO_ESQUINA = 120;
    private static final int W_NORMAL = (CONTENIDO_W - 2*ANCHO_ESQUINA)/4; // casillas normales

    public PanelTablero(Juego juego) {
        this.juego = juego; // asigna la referencia al juego
        setPreferredSize(new Dimension(650, 650)); // tamaño inicial del panel
        setBackground(new Color(1, 214, 84)); // color de fondo verde
        cargarImagenes(); // precarga imagenes para dibujar rapido
    }

    // carga las imagenes en memoria para optimizar el renderizado
    private void cargarImagenes() {
        String[] nombres = { "salida","carcel","parking","ir_carcel","suerte","cofre",
                             "demoler","atraco","tumbes","piura","lambayeque","ica","huancayo",
                             "cajamarca","puno","trujillo","arequipa","loreto","tacna","cusco" };
        for (String nombre : nombres) {
            try {
                // busca la imagen en formato png o jpg dentro de la carpeta /imagenes/
                URL url = getClass().getResource("/imagenes/" + nombre + ".png");
                if (url == null) url = getClass().getResource("/imagenes/" + nombre + ".jpg");
                if (url != null) imagenes.put(nombre, ImageIO.read(url)); // carga la imagen
            } catch (IOException e) {
                System.err.println("Error imagen: " + nombre); // error si no se puede leer
            }
        }
    }

    // metodo que se ejecuta cuando el modelo notifica un cambio
    @Override
    public void actualizar() {
        if (juego != null && !juego.getJugadores().isEmpty())
            colocarFichasIniciales(juego.getJugadores()); // ubica fichas segun posicion inicial
        repaint(); // solicita redibujado del tablero
    }

    public void setJuego(Juego j) { this.juego = j; actualizar(); } // asigna un juego nuevo y actualiza
    public void setValoresDados(int d1, int d2) { this.ultimoDado1 = d1; this.ultimoDado2 = d2; repaint(); } // actualiza dados

    // calcula la geometria de cada casilla en coordenadas x,y,width,height
    public void inicializarGeometria(int num) {
        if(num!=20) return; // solo acepta tablero de 20 casillas
        geometriaCasillas.clear();
        int x, y;

        // fila superior (izquierda a derecha)
        x=MARGEN; y=MARGEN;
        geometriaCasillas.put(0, new Rectangle(x,y,ANCHO_ESQUINA,ALTO_ESQUINA));
        x+=ANCHO_ESQUINA; 
        for(int i=1;i<=4;i++) { geometriaCasillas.put(i, new Rectangle(x,y,W_NORMAL,ALTO_ESQUINA)); x+=W_NORMAL; }
        geometriaCasillas.put(5, new Rectangle(x,y,ANCHO_ESQUINA,ALTO_ESQUINA));

        // columna derecha (arriba a abajo)
        x=MARGEN+CONTENIDO_W-ANCHO_ESQUINA; y=MARGEN+ALTO_ESQUINA;
        for(int i=6;i<=9;i++) { geometriaCasillas.put(i, new Rectangle(x,y,ANCHO_ESQUINA,W_NORMAL)); y+=W_NORMAL; }

        // fila inferior (derecha a izquierda)
        x=MARGEN+CONTENIDO_W-ANCHO_ESQUINA; y=MARGEN+CONTENIDO_H-ALTO_ESQUINA;
        geometriaCasillas.put(10, new Rectangle(x,y,ANCHO_ESQUINA,ALTO_ESQUINA));
        x-=W_NORMAL; 
        for(int i=11;i<=14;i++) { geometriaCasillas.put(i, new Rectangle(x,y,W_NORMAL,ALTO_ESQUINA)); x-=W_NORMAL; }
        geometriaCasillas.put(15, new Rectangle(MARGEN, y, ANCHO_ESQUINA, ALTO_ESQUINA));

        // columna izquierda (abajo a arriba)
        x=MARGEN; y=MARGEN+CONTENIDO_H-ALTO_ESQUINA-W_NORMAL;
        for(int i=19;i>=16;i--) { geometriaCasillas.put(i, new Rectangle(x,y,ANCHO_ESQUINA,W_NORMAL)); y-=W_NORMAL; }
    }

    // calcula el punto central de una casilla para ubicar la ficha
    private Point calcularCoordenadasCentro(int pos) {
        Rectangle r = geometriaCasillas.get(pos);
        return (r==null) ? new Point(50,50) : new Point((int)r.getCenterX(), (int)r.getCenterY());
    }

    // coloca las fichas al inicio segun la posicion de cada jugador
    public void colocarFichasIniciales(List<Jugador> js) {
        posicionesFichas.clear(); 
        for(Jugador j:js) posicionesFichas.put(j, calcularCoordenadasCentro(j.getPosicion()));
    }

    // actualiza la posicion de una ficha cuando el jugador se mueve
    public void actualizarPosicionFicha(Jugador j, int p) { 
        posicionesFichas.put(j, calcularCoordenadasCentro(p)); 
        repaint(); 
    }

    // metodo principal que dibuja el tablero
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // suavizado bordes
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); // suavizado texto

        AffineTransform oldTransform = g2d.getTransform(); // guarda estado original
        double escalaX = (double) getWidth() / ANCHO_TOTAL;
        double escalaY = (double) getHeight() / ALTO_TOTAL;
        double escala = Math.min(escalaX, escalaY); 
        double xCentrado = (getWidth() - (ANCHO_TOTAL * escala)) / 2;
        double yCentrado = (getHeight() - (ALTO_TOTAL * escala)) / 2;
        g2d.translate(xCentrado, yCentrado); // centra tablero
        g2d.scale(escala, escala); // aplica escalado proporcional

        dibujarTablero(g2d); // dibuja casillas
        dibujarCentro(g2d); // dibuja area central con logo y dados
        g2d.setColor(Color.BLACK); g2d.setStroke(new BasicStroke(2)); 
        g2d.drawRect(MARGEN, MARGEN, CONTENIDO_W, CONTENIDO_H); // contorno tablero
        dibujarFichas(g2d); // dibuja fichas de jugadores
        
        g2d.setTransform(oldTransform); // restaura transformacion original
    }

    // dibuja cada casilla segun tipo y propiedades
    private void dibujarTablero(Graphics2D g2d) {
        List<Casilla> casillas = juego.getTablero().getCasillas(); 
        if(casillas.isEmpty()) return;

        for(int i=0; i<casillas.size(); i++) {
            Casilla c = casillas.get(i); 
            Rectangle r = geometriaCasillas.get(i); 
            if(r==null) continue;

            String nombreKey = c.getNombre().toLowerCase(); // para buscar imagen
            // normaliza nombres especiales
            if (c instanceof CasillaEspecial) {
                if (nombreKey.equals("go") || nombreKey.equals("salida")) nombreKey = "salida";
                else if (nombreKey.equals("en la carcel")) nombreKey = "carcel";
                else if (nombreKey.equals("parada libre") || nombreKey.equals("parking")) nombreKey = "parking";
                else if (nombreKey.equals("a la carcel")) nombreKey = "ir_carcel";
            }
            if (nombreKey.equals("chiclayo")) nombreKey = "puno"; // correccion nombre imagen

            Image img = imagenes.get(nombreKey);

            // 1. dibuja fondo de la casilla
            Color colorFondo = Color.WHITE;
            if(c instanceof CasillaEspecial) {
                if(nombreKey.contains("suerte") || nombreKey.contains("cofre")) colorFondo = new Color(255,228,181);
                else if(nombreKey.contains("salida")) colorFondo = new Color(220,220,220);
                else if(nombreKey.contains("carcel")) colorFondo = new Color(255,160,122);
                else if(nombreKey.contains("ir_carcel") || nombreKey.contains("demoler") || nombreKey.contains("atraco")) colorFondo = new Color(255,100,100);
                else if(nombreKey.contains("parking")) colorFondo = new Color(255,255,200);
            }
            g2d.setColor(colorFondo); g2d.fill(r);

            // 2. dibuja imagen de la casilla
            if (img != null) {
                AffineTransform saved = g2d.getTransform();
                double angle = 0;
                if(i==0 || i==5 || i==10 || i==15) angle = 0; 
                else if(i>=1 && i<=4) angle = 0; 
                else if(i>=6 && i<=9) angle = Math.toRadians(-90);
                else if(i>=16 && i<=19) angle = Math.toRadians(90);
                g2d.translate(r.getCenterX(), r.getCenterY());
                g2d.rotate(angle);
                int paddingX = 15; int paddingY = 15;
                if (c instanceof CasillaPropiedad) paddingY = 35;
                int imgW = r.width - paddingX; int imgH = r.height - paddingY;
                if ((i>=6 && i<=9) || (i>=16 && i<=19)) { int temp = imgW; imgW = imgH; imgH = temp; }
                int offsetY = (c instanceof CasillaPropiedad) ? 10 : 0;
                g2d.drawImage(img, -imgW/2, -imgH/2 + offsetY, imgW, imgH, this);
                g2d.setTransform(saved);
            }

            // 3. dibuja borde negro
            g2d.setColor(Color.BLACK); g2d.setStroke(new BasicStroke(1)); g2d.draw(r);

            // 4. si es propiedad dibuja barra de color y dueño
            if(c instanceof CasillaPropiedad) {
                CasillaPropiedad p = (CasillaPropiedad)c; g2d.setColor(p.getColorGrupo());
                if(i>=1 && i<=4) g2d.fillRect(r.x, r.y, r.width, 20);
                if(i>=6 && i<=9) g2d.fillRect(r.x, r.y, 20, r.height);
                if(i>=11 && i<=14) g2d.fillRect(r.x, r.y, r.width, 20);
                if(i>=16 && i<=19) g2d.fillRect(r.x+r.width-20, r.y, 20, r.height);

                // dibuja triangulo si hay dueño
                if(p.getPropietario()!=null) {
                    g2d.setColor(p.getPropietario().getColor());
                    int cx = r.x + r.width / 2;
                    int cy = r.y + r.height / 2;
                    int[] xPoints = { cx, cx - 10, cx + 10 };
                    int[] yPoints = { cy - 10, cy + 10, cy + 10 };
                    int nPoints = 3;
                    g2d.fillPolygon(xPoints, yPoints, nPoints);
                    g2d.setColor(Color.BLACK);
                    g2d.drawPolygon(xPoints, yPoints, nPoints);
                }
            }
        }
    }

    // dibuja zona central con logo y dados
    private void dibujarCentro(Graphics2D g2d) {
        int x=MARGEN+ANCHO_ESQUINA, y=MARGEN+ALTO_ESQUINA;
        int w=CONTENIDO_W-2*ANCHO_ESQUINA, h=CONTENIDO_H-2*ALTO_ESQUINA;
        g2d.setColor(getBackground()); g2d.fillRect(x,y,w,h); // fondo centro
        g2d.setColor(Color.BLACK); g2d.setStroke(new BasicStroke(2)); g2d.drawRect(x,y,w,h); // borde
        AffineTransform old = g2d.getTransform();
        g2d.translate(MARGEN+CONTENIDO_W/2, MARGEN+CONTENIDO_H/2); g2d.rotate(Math.toRadians(-45));
        g2d.setColor(Color.RED); g2d.fillRect(-200,-40,400,80);
        g2d.setColor(Color.BLACK); g2d.drawRect(-200,-40,400,80);
        g2d.setColor(Color.WHITE); g2d.setFont(new Font("Arial", Font.BOLD, 50));
        g2d.drawString("MONOPOLY", -150, 20);
        g2d.setTransform(old);

        int cx = MARGEN+CONTENIDO_W/2; int cy = MARGEN+CONTENIDO_H/2;
        dibujarPuntosDado(g2d, ultimoDado1, cx-60, cy+80); // dado 1
        dibujarPuntosDado(g2d, ultimoDado2, cx+10, cy+80); // dado 2
    }

    // dibuja los puntos de un dado
    private void dibujarPuntosDado(Graphics2D g2d, int val, int x, int y) {
        int s=50; 
        g2d.setColor(Color.WHITE); g2d.fillRect(x, y, s, s); // fondo blanco
        g2d.setColor(Color.BLACK); g2d.setStroke(new BasicStroke(1)); g2d.drawRect(x, y, s, s); // borde negro
        int dot=8, c=s/2, q1=s/4, q3=s*3/4; g2d.setColor(Color.BLACK);
        if(val%2!=0) g2d.fillOval(x+c-4, y+c-4, dot, dot);
        if(val>1) { g2d.fillOval(x+q3-4, y+q1-4, dot, dot); g2d.fillOval(x+q1-4, y+q3-4, dot, dot); }
        if(val>3) { g2d.fillOval(x+q1-4, y+q1-4, dot, dot); g2d.fillOval(x+q3-4, y+q3-4, dot, dot); }
        if(val==6) { g2d.fillOval(x+q1-4, y+c-4, dot, dot); g2d.fillOval(x+q3-4, y+c-4, dot, dot); }
    }

    // dibuja todas las fichas de los jugadores
    private void dibujarFichas(Graphics2D g2d) {
        int off=0; 
        for(Map.Entry<Jugador,Point> e:posicionesFichas.entrySet()){
            g2d.setColor(e.getKey().getColor()); 
            g2d.fillOval(e.getValue().x+off-12, e.getValue().y+off-12, 24, 24); // circulo relleno
            g2d.setColor(Color.BLACK); 
            g2d.drawOval(e.getValue().x+off-12, e.getValue().y+off-12, 24, 24); // borde negro
            off+=10; // separa fichas que caen en la misma casilla
        }
    }
}
