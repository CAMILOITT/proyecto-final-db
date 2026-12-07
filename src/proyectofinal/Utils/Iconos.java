package proyectofinal.Utils;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.InputStream;

import javax.swing.Icon;
import javax.swing.ImageIcon;

public final class Iconos {

  private static final String RUTA = "/proyectofinal/Resources/icons/";

  private Iconos() {
  }

  public static ImageIcon imagen(String nombre, int tam) {
    return crear(nombre, tam, tam);
  }

  /**
   * Devuelve una copia del icono donde los píxeles no transparentes del original
   * se
   * pintan del color dado, preservando la transparencia. Útil para iconos blancos
   * sobre fondos de color.
   */
  public static ImageIcon imagenColor(String nombre, int tam, Color color) {
    ImageIcon base = imagen(nombre, tam);
    if (base == null) {
      return null;
    }
    Image img = base.getImage();
    BufferedImage bi = new BufferedImage(tam, tam, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = bi.createGraphics();
    g2.drawImage(img, 0, 0, tam, tam, null);
    g2.dispose();
    int colorRgb = color == null ? Color.WHITE.getRGB() : color.getRGB();
    int colorRgbSinAlpha = colorRgb & 0x00FFFFFF;
    for (int y = 0; y < tam; y++) {
      for (int x = 0; x < tam; x++) {
        int rgb = bi.getRGB(x, y);
        int alpha = rgb >>> 24;
        if (alpha != 0) {
          bi.setRGB(x, y, colorRgbSinAlpha | (alpha << 24));
        }
      }
    }
    return new ImageIcon(bi);
  }

  public static ImageIcon crear(String nombre, int ancho, int alto) {
    if (nombre == null || nombre.isBlank() || ancho <= 0 || alto <= 0) {
      return null;
    }

    String ruta = RUTA + nombre + ".png";
    try (InputStream entrada = Iconos.class.getResourceAsStream(ruta)) {
      if (entrada == null) {
        return null;
      }
      ImageIcon original = new ImageIcon(entrada.readAllBytes());
      Image escalada = original.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
      return new ImageIcon(escalada);
    } catch (Exception e) {
      return null;
    }
  }

  public static Icon accion(String nombre) {
    return crear(nombre, 24, 24);
  }
}
