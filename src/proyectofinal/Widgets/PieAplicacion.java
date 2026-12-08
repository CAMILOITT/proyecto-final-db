package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import proyectofinal.Utils.Palette;

/**
 * Pie común para mantener una identidad visual consistente en todas las vistas.
 */
public class PieAplicacion extends JPanel {

  public PieAplicacion() {
    setLayout(new BorderLayout());
    setOpaque(true);
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 0, 0, 0, Palette.BORDE_SUAVE),
        new EmptyBorder(5, 16, 5, 16)));
    setPreferredSize(new Dimension(0, 30));

    JLabel texto = new JLabel("Hecho con <3 por Camilo Torres", SwingConstants.CENTER);
    texto.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    texto.setForeground(Palette.TEXTO_SUAVE);
    add(texto, BorderLayout.CENTER);
  }
}
