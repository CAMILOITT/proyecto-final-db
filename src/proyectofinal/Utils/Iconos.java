package proyectofinal.Utils;

import java.awt.Image;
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
