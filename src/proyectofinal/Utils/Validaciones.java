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
    return cedulaRuc(valor, campo, true);
  }

  public static String cedulaRuc(String valor, String campo, boolean estricto) {
    if (valor == null || valor.trim().isEmpty()) {
      return null;
    }
    String texto = valor.trim();
    if (!texto.matches("\\d{10}(\\d{3})?")) {
      return "El campo " + campo + " debe tener 10 dígitos (cédula) o 13 dígitos (RUC).";
    }
    if (texto.length() == 13 && "000".equals(texto.substring(10))) {
      return "El RUC debe incluir un número de establecimiento válido.";
    }
    if (!estricto) {
      return null;
    }
    String cedula = texto.substring(0, 10);
    int provincia = Integer.parseInt(cedula.substring(0, 2));
    int tercerDigito = Character.digit(cedula.charAt(2), 10);
    if (provincia < 1 || provincia > 24 || tercerDigito > 5) {
      return "El campo " + campo + " no corresponde a una cédula ecuatoriana válida.";
    }
    int suma = 0;
    for (int i = 0; i < 9; i++) {
      int digito = Character.digit(cedula.charAt(i), 10);
      if (i % 2 == 0) {
        digito *= 2;
        if (digito > 9) {
          digito -= 9;
        }
      }
      suma += digito;
    }
    int verificador = (10 - suma % 10) % 10;
    if (verificador != Character.digit(cedula.charAt(9), 10)) {
      return "El campo " + campo + " no corresponde a una cédula ecuatoriana válida.";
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

  public static String numeroCuentaBancaria(String valor, String campo) {
    if (valor == null || valor.trim().isEmpty()) {
      return null;
    }
    if (!valor.trim().matches("\\d{1,34}")) {
      return "El campo " + campo + " debe contener entre 1 y 34 dígitos.";
    }
    return null;
  }

  public static String fecha(String valor, String campo) {
    if (valor == null || valor.trim().isEmpty()) {
      return null;
    }
    try {
      parsearFecha(valor);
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
      fecha = parsearFecha(valor);
    } catch (DateTimeParseException e) {
      return "El campo " + campo + " debe tener formato yyyy-MM-dd.";
    }
    if (fecha.isAfter(LocalDate.now())) {
      return "El campo " + campo + " no puede ser una fecha futura.";
    }
    return null;
  }

  private static LocalDate parsearFecha(String valor) {
    return LocalDate.parse(valor.trim(), FORMATO_FECHA);
  }
}
