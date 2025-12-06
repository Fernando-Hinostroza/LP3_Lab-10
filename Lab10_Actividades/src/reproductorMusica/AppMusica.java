package reproductorMusica;
//Reproductor de música simple usando Swing y javax.sound.sampled.
//Permite reproducir, pausar y reanudar un archivo de audio (.wav) usando un objeto Clip, demostrando
//el manejo de multimedia en Java.
import javax.sound.sampled.*;
import javax.swing.*;
import java.io.File;

public class AppMusica {
    static Clip clip;
    static Long posicion = 0L;

    public static void main(String[] args) {
        JFrame frame = new JFrame ("Reproductor de Música");
        frame.setSize (300,200);
        frame.setLayout(new java.awt.FlowLayout());
        frame.setDefaultCloseOperation (JFrame.EXIT_ON_CLOSE);

        JButton btnPlay = new JButton("Reproducir");
        JButton btnPause = new JButton("Pausar");
        JButton btnResume = new JButton("Reanudar");

        btnPlay.addActionListener(e -> reproducir("src/reproductorMusica/musica.wav"));
        btnPause.addActionListener (e -> pausar());
        btnResume.addActionListener(e -> reanudar());

        frame.add(btnPlay);
        frame.add(btnPause);
        frame.add(btnResume);

        frame.setVisible(true);
    }

    public static void reproducir (String archivo) {
        try {
            File file = new File (archivo);
            AudioInputStream audio = AudioSystem.getAudioInputStream(file);
            clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void pausar() {
        if (clip != null && clip.isRunning()) {
            posicion = clip.getMicrosecondPosition();
            clip.stop();
        }
    }

    public static void reanudar() {
        clip.setMicrosecondPosition (posicion);
        if (clip != null) {
            clip.start();
        }
    }
}