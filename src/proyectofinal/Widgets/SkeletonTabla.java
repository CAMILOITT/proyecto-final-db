package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;
import javax.swing.Timer;

import proyectofinal.Utils.Palette;

public class SkeletonTabla extends JPanel {

  private final int filas;
  private int offset = 0;
  private final Timer timer;

  public SkeletonTabla(int filas) {
    this.filas = Math.max(3, filas);
    setOpaque(true);
    setBackground(Color.WHITE);
    setPreferredSize(new Dimension(600, this.filas * 44));
    timer = new Timer(60, e -> {
      offset = (offset + 8) % 200;
      repaint();
    });
    timer.start();
  }

  public void detener() {
    if (timer != null && timer.isRunning()) {
      timer.stop();
    }
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    int w = getWidth();
    int h = getHeight();
    int rowH = 44;
    int y = 12;
    for (int i = 0; i < filas && y + 28 <= h; i++) {
      // barra avatar/circulo
      g2.setColor(new Color(230, 232, 236));
      g2.fillRoundRect(16, y + 6, 32, 32, 16, 16);
      // barra titulo
      int barW = Math.max(80, (w - 80) / 3);
      g2.fillRoundRect(64, y + 8, barW, 12, 6, 6);
      // barra subtitulo
      g2.fillRoundRect(64, y + 24, barW - 20, 10, 6, 6);
      // barra derecha
      g2.fillRoundRect(w - 120, y + 12, 90, 10, 6, 6);
      y += rowH;
    }
    // shimmer
    g2.setColor(new Color(255, 255, 255, 90));
    int shimmerX = offset - 100;
    g2.fillRect(shimmerX, 0, 100, h);
    g2.dispose();
  }
}