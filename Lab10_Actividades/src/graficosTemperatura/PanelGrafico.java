package graficosTemperatura;
//Panel personalizado que dibuja un gráfico de lineas con los valores de temperaturas proporcionados.
//Cada temperatura se representa como un punte y se conectan con lineas para mostrar la evolución
//durante la semana.
import javax.swing.*;
import java.awt.*;

public class PanelGrafico extends JPanel {
    private int[] temps = new int [7];

    public void setTemperaturas (int[] t) {
        this.temps = t;
        repaint();
    }

    @Override
    protected void paintComponent (Graphics g) {
        super.paintComponent (g);
        int xInicial = 50;
        int yBase = 250;
        int espacio = 60;

        g.drawString("LMMJVSD", 50, 270);

        for (int i=0; i<temps.length-1; i++) {
            int x1 = xInicial + i * espacio;
            int y1 = yBase - temps[i];
            int x2 = xInicial + (i+1) * espacio;
            int y2 = yBase - temps [i+1];

            g.fillOval( x1-3, y1-3, 6, 6);
            g.drawLine (x1, y1, x2, y2);
        }
    }
}