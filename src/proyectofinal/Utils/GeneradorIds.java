package proyectofinal.Utils;

import java.util.Locale;

public final class GeneradorIds {

  private GeneradorIds() {
  }

  public static String siguienteDesdeMaximo(String maximo, String prefijo, int digitos) {
    if (prefijo == null || prefijo.isBlank()) {
      throw new IllegalArgumentException("El prefijo del ID es obligatorio");
    }
    if (digitos < 1) {
      throw new IllegalArgumentException("La cantidad de dígitos debe ser positiva");
    }
    if (maximo == null || !maximo.startsWith(prefijo)) {
      throw new IllegalArgumentException("El ID máximo no corresponde al prefijo " + prefijo);
    }

    int consecutivo;
    try {
      consecutivo = Integer.parseInt(maximo.substring(prefijo.length()));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("El ID máximo no tiene un consecutivo válido", e);
    }
    if (consecutivo == Integer.MAX_VALUE) {
      throw new IllegalStateException("Se agotó el rango de consecutivos para " + prefijo);
    }

    return String.format(Locale.ROOT, "%s%0" + digitos + "d", prefijo, consecutivo + 1);
  }
}
