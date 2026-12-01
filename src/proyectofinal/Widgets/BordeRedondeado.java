package proyectofinal.Widgets;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.border.AbstractBorder;

public class BordeRedondeado extends AbstractBorder {

  private final int radio;
  private final Color color;
  private final int grosor;

  public BordeRedondeado(int radio, Color color) {
    this(radio, color, 1);
  }

  public BordeRedondeado(int radio, Color color, int grosor) {
    this.radio = radio;
    this.color = color == null ? new Color(214, 217, 223) : color;
    this.grosor = Math.max(1, grosor);
  }

  @Override
  public void paintBorder(Component c, Graphics g, int x, int y, int ancho, int alto) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(color);
    g2.setStroke(new BasicStroke(grosor));
    g2.drawRoundRect(x + grosor / 2, y + grosor / 2,
        ancho - grosor, alto - grosor, radio, radio);
    g2.dispose();
  }

  @Override
  public Insets getBorderInsets(Component c) {
    return new Insets(grosor + 2, grosor + 4, grosor + 2, grosor + 4);
  }

  @Override
  public Insets getBorderInsets(Component c, Insets insets) {
    insets.left = grosor + 4;
    insets.right = grosor + 4;
    insets.top = grosor + 2;
    insets.bottom = grosor + 2;
    return insets;
  }
}