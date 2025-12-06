package bindingProducto;
//Aplicación con interfaz gráfica (Swing) que permite al usuario ingresar datos de un producto y
//actualizarlos.
//Al presionar el botón "Actualizar Producto", los valores ingresados se guardan en un objeto Producto
//y se muestran en un JLabel, mostrando un ejemplo de binding manual de datos en Java.
import javax.swing.*;
import java.awt.*;

public class AppProducto {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Gestión de Producto");
        frame.setSize (350, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout (new FlowLayout());

        Producto p = new Producto ("Sin nombre", 0.0, 0, "Sin categoría");

        JTextField txtNombre = new JTextField(15);
        JTextField txtPrecio = new JTextField (15);
        JTextField txtStock = new JTextField(15);
        JTextField txtCategoria = new JTextField(15);
        JButton btnActualizar = new JButton("Actualizar Producto");
        JLabel lblResultado = new JLabel("Información del producto aparecerá aqui");

        btnActualizar.addActionListener(e -> {
            try {
                p.setNombre (txtNombre.getText());
                p.setPrecio (Double.parseDouble (txtPrecio.getText()));
                p.setCantidadStock (Integer.parseInt(txtStock.getText()));
                p.setCategoria (txtCategoria.getText());

                lblResultado.setText("<html>Nombre: " + p.getNombre() +
                                     "<br>Precio: " + p.getPrecio () +
                                     "<br>Stock: " + p.getCantidadStock() +
                                     "<br>Categoria: " + p.getCategoria () + "</html>");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog (frame, "Datos inválidos.");
            }
        });

        frame.add(new JLabel("Nombre:"));
        frame.add(txtNombre);
        frame.add(new JLabel("Precio:"));
        frame.add(txtPrecio);
        frame.add(new JLabel ("Stock:"));
        frame.add(txtStock);
        frame.add(new JLabel ("Categoría:"));
        frame.add(txtCategoria);
        frame.add(btnActualizar);
        frame.add(lblResultado);

        frame.setVisible(true);
    }
}