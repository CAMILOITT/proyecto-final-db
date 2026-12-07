package proyectofinal.Widgets;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JLabel;
import javax.swing.SwingConstants;

import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;

public class Avatar extends JLabel {

  public Avatar(String iniciales) {
    super(iniciales, SwingConstants.CENTER);
    setOpaque(false);
    setPreferredSize(new Dimension(56, 56));
    setMinimumSize(new Dimension(56, 56));
    setFont(Tema.fuente(Font.BOLD, 20f));
    setForeground(Palette.HOME_AZUL);
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(Palette.HOME_AZUL_SUAVE);
    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 56, 56);
    g2.dispose();
    super.paintComponent(g);
  }
}
