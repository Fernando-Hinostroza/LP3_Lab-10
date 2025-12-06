package graficosTemperatura;
//Aplicación Swing que permite ingresar las temperaturas de los siete dias de la semana en campos
//de texto y, al presionar "Mostrar Gráfico", envía estos datos al PanelGrafico para dibujar un gráfico
//visual.
import javax.swing.*;
import java.awt.*;

public class AppTemperatura {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Temperaturas Semanales");
        frame.setSize (500, 400);
        frame.setDefaultCloseOperation (JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new FlowLayout());

        JTextField [] campos = new JTextField [7];
        String[] dias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};

        for (int i=0;i<7;i++) {
            frame.add(new JLabel (dias[i]));
            campos [i] = new JTextField(5);
            frame.add(campos[i]);
        }

        JButton btnMostrar = new JButton("Mostrar Gráfico");
        PanelGrafico grafico = new PanelGrafico();

        btnMostrar.addActionListener (e -> {
            try {
                int[] t = new int [7];
                for (int i=0;i<7;i++)
                    t[i]= Integer.parseInt(campos[i].getText());
                grafico.setTemperaturas (t);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog (frame, "Datos inválidos.");
            }
        });

        frame.add(btnMostrar);
        grafico.setPreferredSize (new Dimension (450, 300));
        frame.add(grafico);

        frame.setVisible(true);
    }
}