package proyectofinal.Widgets;

import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import proyectofinal.Utils.Iconos;
import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;

public class Badge extends JPanel {

  public Badge(String texto, String icono) {
    setOpaque(false);
    setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
    setBorder(new EmptyBorder(4, 8, 4, 10));

    // Icono
    JLabel ic = new JLabel(Iconos.imagen(icono, 14));
    ic.setVerticalAlignment(SwingConstants.CENTER);
    add(ic);

    JLabel lbl = new JLabel(texto);
    lbl.setFont(Tema.fuente(Font.BOLD, 12f));
    lbl.setForeground(Palette.HOME_AZUL);
    lbl.setVerticalAlignment(SwingConstants.CENTER);
    add(lbl);
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    g2.setColor(Palette.HOME_AZUL_SUAVE);
    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

    g2.dispose();
    super.paintComponent(g);
  }
}