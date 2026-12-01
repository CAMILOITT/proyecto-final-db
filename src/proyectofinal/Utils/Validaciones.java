package proyectofinal.Utils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class Validaciones {

  private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");

  private Validaciones() {
  }

  public static String requerido(String valor, String campo) {
    if (valor == null || valor.trim().isEmpty()) {
      return "El campo " + campo + " es obligatorio.";
    }
    return null;
  }

  public static String maximo(String valor, int max, String campo) {
    if (valor != null && valor.length() > max) {
      return "El campo " + campo + " no puede superar " + max + " caracteres.";
    }
    return null;
  }

  public static String entero(String valor, String campo, int min, int max) {
    if (valor == null || valor.trim().isEmpty()) {
      return null;
    }
    String texto = valor.trim();
    int numero;
    try {
      numero = Integer.parseInt(texto);
    } catch (NumberFormatException e) {
      return "El campo " + campo + " debe ser un número entero.";
    }
    if (numero < min || numero > max) {
      return "El campo " + campo + " debe estar entre " + min + " y " + max + ".";
    }
    return null;
  }

  public static String decimal(String valor, String campo, boolean permitirCero) {
    if (valor == null || valor.trim().isEmpty()) {
      return null;
    }
    String texto = valor.trim().replace(",", ".");
    BigDecimal numero;
    try {
      numero = new BigDecimal(texto);
    } catch (NumberFormatException e) {
      return "El campo " + campo + " debe ser un número válido.";
    }
    if (numero.compareTo(BigDecimal.ZERO) < 0) {
      return "El campo " + campo + " no puede ser negativo.";
    }
    if (!permitirCero && numero.compareTo(BigDecimal.ZERO) == 0) {
      return "El campo " + campo + " debe ser mayor que cero.";
    }
    if (numero.scale() > 4) {
      return "El campo " + campo + " tiene demasiados decimales.";
    }
    return null;
  }

  public static String cedulaRuc(String valor, String campo) {
    if (valor == null || valor.trim().isEmpty()) {
      return null;
    }
    String texto = valor.trim();
    if (!texto.matches("\\d+")) {
      return "El campo " + campo + " debe contener solo dígitos.";
    }
    if (texto.length() != 10 && texto.length() != 13) {
      return "El campo " + campo + " debe tener 10 o 13 dígitos.";
    }
    return null;
  }

  public static String email(String valor, String campo) {
    if (valor == null || valor.trim().isEmpty()) {
      return null;
    }
    String texto = valor.trim();
    if (!texto.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
      return "El campo " + campo + " no tiene un formato de correo válido.";
    }
    return null;
  }

  public static String telefono(String valor, String campo) {
    if (valor == null || valor.trim().isEmpty()) {
      return null;
    }
    String texto = valor.trim().replaceAll("[\\s\\-()]", "");
    if (!texto.matches("\\d+")) {
      return "El campo " + campo + " debe contener solo dígitos.";
    }
    if (texto.length() < 7 || texto.length() > 15) {
      return "El campo " + campo + " debe tener entre 7 y 15 dígitos.";
    }
    return null;
  }

  public static String fecha(String valor, String campo) {
    if (valor == null || valor.trim().isEmpty()) {
      return null;
    }
    try {
      LocalDate.parse(valor.trim(), FORMATO_FECHA);
    } catch (DateTimeParseException e) {
      return "El campo " + campo + " debe tener formato yyyy-MM-dd.";
    }
    return null;
  }

  public static String fechaNoFutura(String valor, String campo) {
    if (valor == null || valor.trim().isEmpty()) {
      return null;
    }
    LocalDate fecha;
    try {
      fecha = LocalDate.parse(valor.trim(), FORMATO_FECHA);
    } catch (DateTimeParseException e) {
      return "El campo " + campo + " debe tener formato yyyy-MM-dd.";
    }
    if (fecha.isAfter(LocalDate.now())) {
      return "El campo " + campo + " no puede ser una fecha futura.";
    }
    return null;
  }

  public static String codigoCiudad(String valor, String campo) {
    String msg = requerido(valor, campo);
    if (msg != null) {
      return msg;
    }
    String texto = valor.trim();
    if (texto.length() > 5) {
      return "El campo " + campo + " no puede superar 5 caracteres.";
    }
    if (!texto.matches("[A-Z0-9]+")) {
      return "El campo " + campo + " solo puede contener letras mayúsculas y números.";
    }
    return null;
  }
}
