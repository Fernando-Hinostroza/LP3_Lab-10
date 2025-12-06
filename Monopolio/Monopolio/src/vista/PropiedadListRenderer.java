package vista;

import modelo.CasillaPropiedad; // importa la clase de propiedad del modelo
import javax.swing.*; // componentes swing
import java.awt.*; // para colores y layouts

// clase que personaliza la visualizacion de un JList para mostrar propiedades
public class PropiedadListRenderer extends JPanel implements ListCellRenderer<CasillaPropiedad> {

    private JLabel etiquetaNombre; // etiqueta que muestra el nombre de la propiedad
    private JPanel panelColor; // pequeño panel que muestra el color del grupo de la propiedad

    // constructor: inicializa componentes y layout del renderer
    public PropiedadListRenderer() {
        setLayout(new BorderLayout(5, 5)); // usa BorderLayout con espacios de 5 px
        setOpaque(true); // hace que el fondo sea visible
        
        panelColor = new JPanel(); // crea panel de color
        panelColor.setPreferredSize(new Dimension(20, 20)); // tamaño fijo del panel de color
        
        etiquetaNombre = new JLabel(); // crea etiqueta para el nombre
        
        add(panelColor, BorderLayout.WEST); // panel de color a la izquierda
        add(etiquetaNombre, BorderLayout.CENTER); // nombre al centro
        setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5)); // margenes internos del panel
    }

    // metodo que Swing llama para dibujar cada celda del JList
    @Override
    public Component getListCellRendererComponent(JList<? extends CasillaPropiedad> list,
                                                  CasillaPropiedad propiedad,
                                                  int index,
                                                  boolean isSelected,
                                                  boolean cellHasFocus) {
        // actualiza el nombre y el color de la propiedad en la celda
        etiquetaNombre.setText(propiedad.getNombre());
        panelColor.setBackground(propiedad.getColorGrupo());

        // cambia el fondo y el texto si la celda esta seleccionada
        if (isSelected) {
            setBackground(list.getSelectionBackground());
            setForeground(list.getSelectionForeground());
        } else { // si no esta seleccionada
            setBackground(list.getBackground());
            setForeground(list.getForeground());
        }
        
        return this; // devuelve el panel personalizado para que Swing lo dibuje
    }
}
