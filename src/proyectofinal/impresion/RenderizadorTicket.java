package proyectofinal.impresion;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Dibuja tickets angostos sobre un lienzo blanco del ancho del cabezal.
 *
 * <p>El alto del lienzo crece automáticamente y al final se recorta a lo utilizado. Se usa con
 * llamadas encadenadas: {@code r.centrado(...).texto(...).render()}.
 */
public final class RenderizadorTicket {

  private static final int ALTO_INICIAL = 2000;
  private static final int TAM_BASE = 15;
  private static final String FAMILIA = "Monospaced";

  private final int anchoUtil;
  private BufferedImage lienzo;
  private Graphics2D g;
  private int y;

  private RenderizadorTicket() {
    anchoUtil = ConfiguracionImpresion.ANCHO_PX - 2 * ConfiguracionImpresion.MARGEN_PX;
    lienzo = new BufferedImage(ConfiguracionImpresion.ANCHO_PX, ALTO_INICIAL,
        BufferedImage.TYPE_INT_RGB);
    g = lienzo.createGraphics();
    prepararGrafico();
    g.setColor(Color.WHITE);
    g.fillRect(0, 0, lienzo.getWidth(), lienzo.getHeight());
    g.setColor(Color.BLACK);
    y = ConfiguracionImpresion.MARGEN_PX;
  }

  public static RenderizadorTicket crear() {
    return new RenderizadorTicket();
  }

  /** Texto centrado con la negrita y el tamaño indicados. */
  public RenderizadorTicket centrado(String texto, boolean negrita, float tam) {
    return dibujar(texto, fuente(negrita ? Font.BOLD : Font.PLAIN, Math.round(tam)), null);
  }

  /** Línea de texto normal, alineada a la izquierda. */
  public RenderizadorTicket texto(String texto) {
    return dibujar(texto, fuente(Font.PLAIN, TAM_BASE), ConfiguracionImpresion.MARGEN_PX);
  }

  /** Línea de texto normal con sangría en píxeles. */
  public RenderizadorTicket texto(String texto, int sangriaPx) {
    return dibujar(texto, fuente(Font.PLAIN, TAM_BASE),
        ConfiguracionImpresion.MARGEN_PX + Math.max(0, sangriaPx));
  }

  /** Línea de texto en negrita. */
  public RenderizadorTicket negrita(String texto) {
    return dibujar(texto, fuente(Font.BOLD, TAM_BASE), ConfiguracionImpresion.MARGEN_PX);
  }

  /** Izquierda a la izquierda y derecha pegada al margen derecho. */
  public RenderizadorTicket par(String izquierda, String derecha) {
    return par(izquierda, derecha, false);
  }

  /** Versión de {@link #par(String, String)} con negrita opcional. */
  public RenderizadorTicket par(String izquierda, String derecha, boolean negrita) {
    Font f = fuente(negrita ? Font.BOLD : Font.PLAIN, TAM_BASE);
    asegurarAlto(f.getSize() * 3 + 6);
    g.setFont(f);
    FontMetrics fm = g.getFontMetrics();
    int base = y + fm.getAscent();
    g.drawString(nulo(izquierda), ConfiguracionImpresion.MARGEN_PX, base);
    String der = nulo(derecha);
    int x = ConfiguracionImpresion.MARGEN_PX + anchoUtil - fm.stringWidth(der);
    g.drawString(der, Math.max(ConfiguracionImpresion.MARGEN_PX, x), base);
    y += fm.getHeight();
    return this;
  }

  /** Tres columnas aproximadas: 40 %, 40 % y 20 % (la última a la derecha). */
  public RenderizadorTicket columnas(String a, String b, String c) {
    Font f = fuente(Font.BOLD, TAM_BASE);
    asegurarAlto(f.getSize() * 3 + 6);
    g.setFont(f);
    FontMetrics fm = g.getFontMetrics();
    int base = y + fm.getAscent();
    int anchoA = anchoUtil * 40 / 100;
    int anchoB = anchoUtil * 40 / 100;
    g.drawString(nulo(a), ConfiguracionImpresion.MARGEN_PX, base);
    g.drawString(nulo(b), ConfiguracionImpresion.MARGEN_PX + anchoA, base);
    String tercero = nulo(c);
    int x = ConfiguracionImpresion.MARGEN_PX + anchoUtil - fm.stringWidth(tercero);
    g.drawString(tercero, Math.max(ConfiguracionImpresion.MARGEN_PX + anchoA + anchoB, x), base);
    y += fm.getHeight();
    return this;
  }

  /** Word-wrap simple por caracteres al ancho útil del ticket. */
  public RenderizadorTicket envolver(String contenido) {
    for (String linea : partir(contenido, anchoUtil)) {
      texto(linea);
    }
    return this;
  }

  /** Parte un texto en líneas que caben en {@code anchoPx} píxeles. */
  public List<String> partir(String texto, int anchoPx) {
    List<String> lineas = new ArrayList<>();
    String limpio = nulo(texto).trim();
    if (limpio.isEmpty()) {
      return lineas;
    }
    g.setFont(fuente(Font.PLAIN, TAM_BASE));
    FontMetrics fm = g.getFontMetrics();
    int anchoCaracter = Math.max(1, fm.charWidth('M'));
    int maximo = Math.max(1, Math.max(1, anchoPx) / anchoCaracter);
    for (String parrafo : limpio.split("\\R")) {
      String p = parrafo.trim();
      int i = 0;
      while (i < p.length()) {
        int fin = Math.min(p.length(), i + maximo);
        lineas.add(p.substring(i, fin));
        i = fin;
      }
    }
    return lineas;
  }

  /** Ancho en píxeles de un texto con la fuente base. */
  public int ancho(String texto) {
    g.setFont(fuente(Font.PLAIN, TAM_BASE));
    return g.getFontMetrics().stringWidth(nulo(texto));
  }

  /** Ancho útil entre márgenes. */
  public int anchoUtil() {
    return anchoUtil;
  }

  /** Línea de guiones de lado a lado. */
  public RenderizadorTicket separador() {
    Font f = fuente(Font.PLAIN, TAM_BASE);
    asegurarAlto(f.getSize() * 2 + 6);
    g.setFont(f);
    FontMetrics fm = g.getFontMetrics();
    int anchoGuion = Math.max(1, fm.charWidth('-'));
    int cantidad = Math.max(1, anchoUtil / anchoGuion);
    g.drawString("-".repeat(cantidad), ConfiguracionImpresion.MARGEN_PX, y + fm.getAscent());
    y += fm.getHeight();
    return this;
  }

  /** Espacio vertical en píxeles. */
  public RenderizadorTicket espacio(int px) {
    y += Math.max(0, px);
    return this;
  }

  /** Recorta el lienzo a la altura usada y devuelve la imagen final. */
  public BufferedImage render() {
    int alto = Math.min(lienzo.getHeight(), Math.max(1, y + ConfiguracionImpresion.MARGEN_PX));
    BufferedImage recorte = lienzo.getSubimage(0, 0, ConfiguracionImpresion.ANCHO_PX, alto);
    BufferedImage salida = new BufferedImage(recorte.getWidth(), recorte.getHeight(),
        BufferedImage.TYPE_INT_RGB);
    Graphics2D salidaG = salida.createGraphics();
    salidaG.drawImage(recorte, 0, 0, null);
    salidaG.dispose();
    g.dispose();
    return salida;
  }

  private RenderizadorTicket dibujar(String texto, Font fuente, Integer x) {
    asegurarAlto(fuente.getSize() * 3 + 6);
    g.setFont(fuente);
    FontMetrics fm = g.getFontMetrics();
    int puntoX = x != null ? x
        : ConfiguracionImpresion.MARGEN_PX
            + Math.max(0, (anchoUtil - fm.stringWidth(nulo(texto))) / 2);
    g.drawString(nulo(texto), puntoX, y + fm.getAscent());
    y += fm.getHeight();
    return this;
  }

  private void asegurarAlto(int extra) {
    int necesario = y + extra + ConfiguracionImpresion.MARGEN_PX;
    if (necesario <= lienzo.getHeight()) {
      return;
    }
    int alto = lienzo.getHeight();
    while (alto < necesario) {
      alto *= 2;
    }
    BufferedImage nuevo = new BufferedImage(ConfiguracionImpresion.ANCHO_PX, alto,
        BufferedImage.TYPE_INT_RGB);
    Graphics2D nuevoG = nuevo.createGraphics();
    nuevoG.setColor(Color.WHITE);
    nuevoG.fillRect(0, 0, nuevo.getWidth(), nuevo.getHeight());
    nuevoG.drawImage(lienzo, 0, 0, null);
    nuevoG.dispose();
    g.dispose();
    lienzo = nuevo;
    g = lienzo.createGraphics();
    prepararGrafico();
  }

  private void prepararGrafico() {
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setColor(Color.BLACK);
  }

  private static Font fuente(int estilo, int tam) {
    return new Font(FAMILIA, estilo, Math.max(1, tam));
  }

  private static String nulo(String texto) {
    return texto == null ? "" : texto;
  }
}
