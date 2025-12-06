package sonidosEfectos;
//Aplicación Swing que reproduce efectos de sonido al presionar botones específicos.
//Cada botón reproduce un archivo de audio diferente, mostrando cómo manejar varios sonidos cortos
//en una interfaz gráfica.
import javax.sound.sampled.*;
import javax.swing.*;
import java.io.File;

public class AppSonidos {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Efectos de Sonido");
        frame.setSize (300,200);
        frame.setLayout(new java.awt.FlowLayout());
        frame.setDefaultCloseOperation (JFrame.EXIT_ON_CLOSE);

        JButton btnAplausos = new JButton ("Aplausos");
        JButton btnCampana = new JButton("Campana");
        JButton btnExplosion = new JButton("Explosión");

        btnAplausos.addActionListener (e -> reproducir("src/sonidosEfectos/aplausos.wav"));
        btnCampana.addActionListener(e -> reproducir("src/sonidosEfectos/campana.wav"));
        btnExplosion.addActionListener (e -> reproducir ("src/sonidosEfectos/explosion.wav"));

        frame.add(btnAplausos);
        frame.add(btnCampana);
        frame.add(btnExplosion);

        frame.setVisible(true);
    }

    public static void reproducir (String archivo) {
        try {
            File file = new File (archivo);
            AudioInputStream audio = AudioSystem.getAudioInputStream(file);
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}