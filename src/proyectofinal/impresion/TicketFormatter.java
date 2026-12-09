package proyectofinal.impresion;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Formatea tickets de texto plano para impresora térmica de 57mm (32 columnas).
 */
public final class TicketFormatter {

  public static final int ANCHO = 32;
  private static final DateTimeFormatter FECHA_HORA =
      DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

  private TicketFormatter() {
  }

  /** Normaliza acentos y caracteres especiales a ASCII seguro para CP850/ASCII. */
  public static String limpiarAcentos(String texto) {
    if (texto == null) {
      return "";
    }
    String valor = texto.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ');
    valor = valor.replace("ñ", "n").replace("Ñ", "N")
        .replace("°", "o").replace("º", "o").replace("ª", "a");
    String normalizado = Normalizer.normalize(valor, Normalizer.Form.NFD);
    StringBuilder limpio = new StringBuilder(normalizado.length());
    for (int i = 0; i < normalizado.length(); i++) {
      char c = normalizado.charAt(i);
      if (Character.getType(c) == Character.NON_SPACING_MARK) {
        continue;
      }
      if (c >= 32 && c <= 126) {
        limpio.append(c);
      } else if (c == ' ') {
        limpio.append(' ');
      } else {
        // Caracter no imprimible/no ASCII: se omite para evitar basura en la impresora.
      }
    }
    return limpio.toString().trim().replaceAll(" +", " ");
  }

  /** Centra un texto dentro de 32 columnas. */
  public static String centrar(String texto) {
    String limpio = recortar(limpiarAcentos(texto), ANCHO);
    int espacios = ANCHO - limpio.length();
    int izquierda = espacios / 2;
    int derecha = espacios - izquierda;
    return " ".repeat(Math.max(0, izquierda)) + limpio + " ".repeat(Math.max(0, derecha));
  }

  /** Alinea texto izquierdo y derecho en una sola línea de 32 columnas. */
  public static String alinearExtremos(String izquierda, String derecha) {
    String izq = limpiarAcentos(izquierda);
    String der = limpiarAcentos(derecha);
    if (der.length() > ANCHO) {
      der = der.substring(der.length() - ANCHO);
    }
    int espacio = ANCHO - der.length();
    if (espacio <= 0) {
      return recortar(der, ANCHO);
    }
    if (izq.length() > espacio - 1 && !der.isEmpty()) {
      izq = recortar(izq, Math.max(1, espacio - 1));
    } else {
      izq = recortar(izq, espacio);
    }
    int relleno = ANCHO - izq.length() - der.length();
    if (relleno < 0) {
      izq = recortar(izq, Math.max(0, ANCHO - der.length()));
      relleno = ANCHO - izq.length() - der.length();
    }
    return izq + " ".repeat(Math.max(0, relleno)) + der;
  }

  /** Envuelve texto por palabras a un ancho máximo. */
  public static List<String> envolverTexto(String texto, int max) {
    List<String> lineas = new ArrayList<>();
    int ancho = Math.max(1, max);
    String limpio = limpiarAcentos(texto);
    if (limpio.isEmpty()) {
      return lineas;
    }
    String[] palabras = limpio.split("\\s+");
    StringBuilder actual = new StringBuilder();
    for (String palabra : palabras) {
      if (palabra.isEmpty()) {
        continue;
      }
      if (palabra.length() > ancho) {
        if (actual.length() > 0) {
          lineas.add(actual.toString());
          actual.setLength(0);
        }
        int inicio = 0;
        while (inicio < palabra.length()) {
          int fin = Math.min(palabra.length(), inicio + ancho);
          lineas.add(palabra.substring(inicio, fin));
          inicio = fin;
        }
        continue;
      }
      if (actual.length() == 0) {
        actual.append(palabra);
      } else if (actual.length() + 1 + palabra.length() <= ancho) {
        actual.append(' ').append(palabra);
      } else {
        lineas.add(actual.toString());
        actual.setLength(0);
        actual.append(palabra);
      }
    }
    if (actual.length() > 0) {
      lineas.add(actual.toString());
    }
    return lineas;
  }

  public static String separador() {
    return "-".repeat(ANCHO);
  }

  /** Genera el ticket de factura en texto plano a 32 columnas. */
  public static String formatearFactura(String numero, String fechaHora, String cliente,
      String rucCedula, String direccion, String telefono, String vendedor, String formaPago,
      String descripcion, List<FacturaDocumentoImprimible.Linea> lineas,
      BigDecimal subtotal, BigDecimal descuento, BigDecimal iva, BigDecimal total,
      boolean mostrarIva) {
    StringBuilder sb = new StringBuilder();

    agregarLinea(sb, centrar(ConfiguracionImpresion.NOMBRE_COMERCIO));
    agregarEnvueltoCentrado(sb, ConfiguracionImpresion.SUBTITULO_COMERCIO);
    agregarEnvueltoCentrado(sb, ConfiguracionImpresion.RUC_COMERCIO);
    agregarEnvueltoCentrado(sb, ConfiguracionImpresion.DIRECCION_COMERCIO);
    agregarLinea(sb, centrar("Fecha: " + formatearFechaHora(fechaHora)));
    agregarLinea(sb, separador());

    agregarEtiquetaValor(sb, "Factura No", numero);
    agregarEtiquetaValor(sb, "Cliente", cliente);
    agregarEtiquetaValor(sb, "Cedula/RUC", rucCedula);
    agregarEtiquetaValor(sb, "Direccion", direccion);
    agregarEtiquetaValor(sb, "Telefono", telefono);
    agregarEtiquetaValor(sb, "Vendedor", vendedor);
    agregarEtiquetaValor(sb, "Forma pago", formaPago);
    if (!limpiarAcentos(descripcion).isEmpty()) {
      agregarEtiquetaValor(sb, "Detalle", descripcion);
    }

    agregarLinea(sb, separador());
    agregarLinea(sb, recortar(limpiarAcentos("Detalle de productos"), ANCHO));

    if (lineas == null || lineas.isEmpty()) {
      agregarLinea(sb, recortar(limpiarAcentos("(Sin productos)"), ANCHO));
    } else {
      for (FacturaDocumentoImprimible.Linea linea : lineas) {
        if (linea == null) {
          continue;
        }
        String descripcionLinea = limpiarAcentos(linea.descripcion());
        if (descripcionLinea.isEmpty()) {
          descripcionLinea = "Producto";
        }
        for (String parte : envolverTexto(descripcionLinea, ANCHO)) {
          agregarLinea(sb, recortar(parte, ANCHO));
        }
        String cantidad = limpiarEntero(linea.cantidad());
        String precio = moneda(linea.precioUnitario());
        String izquierda = cantidad + " x " + precio;
        String derecha = moneda(linea.subtotal());
        agregarLinea(sb, alinearExtremos(izquierda, derecha));
      }
    }

    agregarLinea(sb, separador());
    agregarLinea(sb, alinearExtremos("Subtotal", moneda(subtotal)));
    if (descuento != null && descuento.compareTo(BigDecimal.ZERO) != 0) {
      agregarLinea(sb, alinearExtremos("Descuento", moneda(descuento)));
    }
    if (mostrarIva) {
      agregarLinea(sb, alinearExtremos("IVA 15%", moneda(iva)));
    }
    agregarLinea(sb, alinearExtremos("TOTAL A PAGAR", moneda(total)));
    agregarLinea(sb, separador());
    agregarEnvueltoCentrado(sb, ConfiguracionImpresion.MENSAJE_PIE);
    sb.append("\n\n\n\n");
    return sb.toString();
  }

  /** Envuelve el ticket para verificación en consola, mostrando bordes |...| de 32 columnas. */
  public static String enmarcarParaConsola(String ticket) {
    String texto = ticket == null ? "" : ticket.replace("\r\n", "\n").replace("\r", "\n");
    String[] lineas = texto.split("\n", -1);
    StringBuilder sb = new StringBuilder();
    String borde = "+" + "-".repeat(ANCHO) + "+";
    sb.append(borde).append('\n');
    for (String linea : lineas) {
      String limpia = linea == null ? "" : linea;
      if (limpia.length() > ANCHO) {
        // Mantener visible el exceso partido para depuración, aunque no debería ocurrir.
        int inicio = 0;
        while (inicio < limpia.length()) {
          int fin = Math.min(limpia.length(), inicio + ANCHO);
          sb.append('|').append(padDerecha(limpia.substring(inicio, fin), ANCHO)).append('|').append('\n');
          inicio = fin;
        }
      } else {
        sb.append('|').append(padDerecha(limpia, ANCHO)).append('|').append('\n');
      }
    }
    sb.append(borde);
    return sb.toString();
  }

  public static void imprimirEnConsola(String ticket) {
    System.out.println(enmarcarParaConsola(ticket));
  }

  private static void agregarEtiquetaValor(StringBuilder sb, String etiqueta, String valor) {
    String valorLimpio = limpiarAcentos(valor);
    if (valorLimpio.isEmpty()) {
      return;
    }
    String prefijo = limpiarAcentos(etiqueta) + ": ";
    List<String> partes = envolverTexto(valorLimpio, Math.max(1, ANCHO - prefijo.length()));
    if (partes.isEmpty()) {
      return;
    }
    agregarLinea(sb, recortar(prefijo + partes.get(0), ANCHO));
    String sangria = "  ";
    for (int i = 1; i < partes.size(); i++) {
      agregarLinea(sb, recortar(sangria + partes.get(i), ANCHO));
    }
  }

  private static void agregarEnvueltoCentrado(StringBuilder sb, String texto) {
    List<String> partes = envolverTexto(texto, ANCHO);
    if (partes.isEmpty()) {
      return;
    }
    for (String parte : partes) {
      agregarLinea(sb, centrar(parte));
    }
  }

  private static void agregarLinea(StringBuilder sb, String linea) {
    sb.append(recortar(linea, ANCHO)).append('\n');
  }

  private static String recortar(String texto, int max) {
    String valor = texto == null ? "" : texto;
    if (valor.length() <= max) {
      return valor;
    }
    return valor.substring(0, Math.max(0, max));
  }

  private static String padDerecha(String texto, int ancho) {
    String valor = texto == null ? "" : texto;
    if (valor.length() >= ancho) {
      return valor.substring(0, ancho);
    }
    return valor + " ".repeat(ancho - valor.length());
  }

  private static String limpiarEntero(String valor) {
    String limpio = limpiarAcentos(valor);
    if (limpio.isEmpty()) {
      return "0";
    }
    try {
      return String.valueOf(Integer.parseInt(limpio.replaceAll("[^0-9-]", "")));
    } catch (NumberFormatException e) {
      return recortar(limpio, 6);
    }
  }

  private static String moneda(String valor) {
    String limpio = limpiarAcentos(valor).replace("$", "").replace(" ", "").replace(",", ".");
    if (limpio.isEmpty()) {
      limpio = "0";
    }
    try {
      return moneda(new BigDecimal(limpio));
    } catch (NumberFormatException e) {
      return "$" + recortar(limpio, 10);
    }
  }

  private static String moneda(BigDecimal valor) {
    BigDecimal monto = valor == null ? BigDecimal.ZERO : valor;
    return "$" + String.format(Locale.US, "%.2f", monto);
  }

  private static String formatearFechaHora(String fechaHora) {
    String limpio = limpiarAcentos(fechaHora);
    if (limpio.isEmpty()) {
      return LocalDateTime.now().format(FECHA_HORA);
    }
    // Acepta yyyy-MM-dd, yyyy-MM-dd HH:mm:ss, etc.
    String soloFecha = limpio.length() >= 10 ? limpio.substring(0, 10) : limpio;
    try {
      LocalDateTime dt = LocalDateTime.parse(limpio.replace('T', ' '),
          DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
      return dt.format(FECHA_HORA);
    } catch (Exception ignorada) {
      // intentar solo fecha
    }
    try {
      LocalDateTime dt = LocalDateTime.parse(soloFecha + " 00:00",
          DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
      // Si no venía hora, mostrar solo fecha.
      if (limpio.length() <= 10) {
        return soloFecha;
      }
      return dt.format(FECHA_HORA);
    } catch (Exception ignorada) {
      return recortar(limpio, 16);
    }
  }
}