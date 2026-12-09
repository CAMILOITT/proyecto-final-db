package proyectofinal.impresion;

import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Ticket de factura listo para imprimir en la térmica. */
public final class FacturaDocumentoImprimible implements DocumentoImprimible {

  /** Una línea de detalle con los textos ya formateados por el llamador. */
  public record Linea(String cantidad, String descripcion, String precioUnitario, String subtotal) {
  }

  private final String numero;
  private final String fecha;
  private final String estado;
  private final String cliente;
  private final String ruc;
  private final String direccion;
  private final String telefono;
  private final String ciudad;
  private final String vendedor;
  private final String formaPago;
  private final String descripcion;
  private final List<Linea> lineas;
  private final BigDecimal subtotal15;
  private final BigDecimal subtotal0;
  private final BigDecimal descuento;
  private final BigDecimal iva;
  private final BigDecimal total;

  public FacturaDocumentoImprimible(String numero, String fecha, String estado,
      String cliente, String ruc, String direccion, String telefono, String ciudad,
      String vendedor, String formaPago, String descripcion,
      List<Linea> lineas,
      BigDecimal subtotal15, BigDecimal subtotal0,
      BigDecimal descuento, BigDecimal iva, BigDecimal total) {
    this.numero = numero;
    this.fecha = fecha;
    this.estado = estado;
    this.cliente = cliente;
    this.ruc = ruc;
    this.direccion = direccion;
    this.telefono = telefono;
    this.ciudad = ciudad;
    this.vendedor = vendedor;
    this.formaPago = formaPago;
    this.descripcion = descripcion;
    this.lineas = new ArrayList<>();
    if (lineas != null) {
      this.lineas.addAll(lineas);
    }
    this.subtotal15 = valor(subtotal15);
    this.subtotal0 = valor(subtotal0);
    this.descuento = valor(descuento);
    this.iva = valor(iva);
    this.total = valor(total);
  }

  @Override
  public String titulo() {
    return "Factura " + texto(numero);
  }

  /** Genera el ticket de texto plano (32 columnas) para impresión térmica RAW. */
  public String generarTicket() {
    BigDecimal subtotalBase = valor(subtotal15).add(valor(subtotal0));
    BigDecimal totalCalculado = subtotalBase.subtract(valor(descuento)).add(valor(iva));
    // Si el total almacenado es cero pero hay componentes, usar el calculado.
    BigDecimal totalTicket = valor(total).compareTo(BigDecimal.ZERO) == 0 ? totalCalculado : valor(total);
    boolean mostrarIva = valor(iva).compareTo(BigDecimal.ZERO) > 0;

    String direccionCompleta = texto(direccion);
    if (!texto(ciudad).isEmpty()) {
      direccionCompleta = direccionCompleta.isEmpty()
          ? texto(ciudad)
          : direccionCompleta + ", " + texto(ciudad);
    }

    return TicketFormatter.formatearFactura(
        texto(numero),
        texto(fecha),
        texto(cliente),
        texto(ruc),
        direccionCompleta,
        texto(telefono),
        texto(vendedor),
        texto(formaPago),
        texto(descripcion),
        lineas,
        subtotalBase,
        valor(descuento),
        valor(iva),
        totalTicket,
        mostrarIva);
  }

  @Override
  public BufferedImage renderizar() {
    RenderizadorTicket r = RenderizadorTicket.crear();

    r.centrado(ConfiguracionImpresion.NOMBRE_COMERCIO, true, 22);
    r.centrado(ConfiguracionImpresion.SUBTITULO_COMERCIO, false, 14);
    r.separador();

    r.negrita("FACTURA No. " + texto(numero));
    r.texto("Fecha: " + texto(fecha) + "   Estado: " + texto(estado));
    r.espacio(4);

    if (!texto(cliente).isEmpty()) {
      r.envolver("Cliente: " + texto(cliente));
    }
    if (!texto(ruc).isEmpty()) {
      r.envolver("RUC/Cédula: " + texto(ruc));
    }
    if (!texto(direccion).isEmpty()) {
      r.envolver("Dirección: " + texto(direccion));
    }
    String contacto = "";
    if (!texto(telefono).isEmpty()) {
      contacto = "Teléfono: " + texto(telefono);
    }
    if (!texto(ciudad).isEmpty()) {
      contacto = contacto.isEmpty() ? "Ciudad: " + texto(ciudad)
          : contacto + "   Ciudad: " + texto(ciudad);
    }
    if (!contacto.isEmpty()) {
      r.envolver(contacto);
    }
    if (!texto(vendedor).isEmpty()) {
      r.envolver("Vendedor: " + texto(vendedor));
    }
    if (!texto(formaPago).isEmpty()) {
      r.envolver("Forma pago: " + texto(formaPago));
    }
    if (!texto(descripcion).isEmpty()) {
      r.espacio(4);
      r.envolver(texto(descripcion));
    }

    r.separador();
    r.columnas("CANT", "DESCRIPCION", "SUBTOTAL");

    int anchoCantidad = r.ancho("M") * 5;
    int anchoDescripcion = Math.max(r.ancho("M") * 8, r.anchoUtil() - anchoCantidad - 6);
    for (Linea linea : lineas) {
      if (linea == null) {
        continue;
      }
      String cantidad = ajustar(texto(linea.cantidad()), 4);
      List<String> partes = r.partir(texto(linea.descripcion()), anchoDescripcion);
      if (partes.isEmpty()) {
        partes = new ArrayList<>();
        partes.add("");
      }
      r.texto(cantidad + " " + partes.get(0));
      for (int i = 1; i < partes.size(); i++) {
        r.texto(partes.get(i), anchoCantidad + 6);
      }
      r.par("  P.Unit " + texto(linea.precioUnitario()), texto(linea.subtotal()));
    }

    r.separador();
    r.par("Subtotal 15%", moneda(subtotal15));
    r.par("Subtotal 0%", moneda(subtotal0));
    r.par("Descuento", moneda(descuento));
    r.par("IVA 15%", moneda(iva));
    r.par("TOTAL A PAGAR", moneda(total), true);
    r.separador();
    r.centrado("¡Gracias por su compra!", false, 15);

    return r.render();
  }

  private static String texto(String valor) {
    return valor == null ? "" : valor.trim();
  }

  private static String ajustar(String valor, int largo) {
    String v = texto(valor);
    if (v.length() >= largo) {
      return v;
    }
    return v + " ".repeat(largo - v.length());
  }

  private static String moneda(BigDecimal monto) {
    return "$ " + String.format(Locale.US, "%.2f", valor(monto));
  }

  private static BigDecimal valor(BigDecimal monto) {
    return monto == null ? BigDecimal.ZERO : monto;
  }
}

