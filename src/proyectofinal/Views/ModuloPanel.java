package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import proyectofinal.Utils.Palette;

public class ModuloPanel extends JPanel {

  public ModuloPanel(MainFrame padre, String titulo) {
    setLayout(new BorderLayout());
    setBackground(new Color(244, 244, 244));
    JLabel mensaje = new JLabel(titulo + " - modulo en construccion", SwingConstants.CENTER);
    mensaje.setFont(new Font("Segoe UI", Font.BOLD, 18));
    mensaje.setForeground(Palette.TITULO);
    add(mensaje, BorderLayout.CENTER);
  }
}