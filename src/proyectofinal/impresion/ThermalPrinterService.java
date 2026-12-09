package proyectofinal.impresion;

import java.nio.charset.Charset;
import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintException;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.SimpleDoc;

/**
 * Envía tickets de texto plano a la impresora térmica configurada en Windows.
 */
public final class ThermalPrinterService {

  public static final String NOMBRE_IMPRESORA = "Impresora P7";
  public static final Charset CHARSET_TICKET = Charset.forName("CP850");

  /**
   * Imprime un ticket de texto. Nunca lanza excepciones; devuelve el resultado.
   */
  public ResultadoImpresion imprimir(String ticket) {
    if (ticket == null || ticket.isBlank()) {
      return new ResultadoImpresion(false, "No hay contenido para imprimir.");
    }
    try {
      PrintService impresora = buscarImpresora();
      if (impresora == null) {
        return new ResultadoImpresion(false,
            "No se encontró la impresora \"" + NOMBRE_IMPRESORA + "\". "
                + "Verifique que esté encendida y conectada.");
      }

      byte[] bytes = ticket.getBytes(CHARSET_TICKET);
      DocFlavor flavor = DocFlavor.BYTE_ARRAY.AUTOSENSE;
      DocPrintJob job = impresora.createPrintJob();
      Doc documento = new SimpleDoc(bytes, flavor, null);
      job.print(documento, null);
      return new ResultadoImpresion(true, "Ticket enviado a la impresora \"" + NOMBRE_IMPRESORA + "\".");
    } catch (PrintException e) {
      return new ResultadoImpresion(false,
          "No se pudo imprimir en \"" + NOMBRE_IMPRESORA + "\": " + mensajeError(e)
              + ". Verifique que la impresora esté encendida y conectada.");
    } catch (Exception e) {
      return new ResultadoImpresion(false,
          "No se pudo imprimir en \"" + NOMBRE_IMPRESORA + "\": " + mensajeError(e) + ".");
    }
  }

  private PrintService buscarImpresora() {
    PrintService[] servicios = PrintServiceLookup.lookupPrintServices(null, null);
    if (servicios == null) {
      return null;
    }
    PrintService alternativaParcial = null;
    for (PrintService servicio : servicios) {
      if (servicio == null || servicio.getName() == null) {
        continue;
      }
      String nombre = servicio.getName().trim();
      if (NOMBRE_IMPRESORA.equalsIgnoreCase(nombre)) {
        return servicio;
      }
      if (alternativaParcial == null && nombre.toLowerCase().contains("impresora p7")) {
        alternativaParcial = servicio;
      }
    }
    return alternativaParcial;
  }

  private static String mensajeError(Exception e) {
    if (e == null || e.getMessage() == null || e.getMessage().isBlank()) {
      return "error desconocido";
    }
    String mensaje = e.getMessage().trim().replace('\n', ' ').replace('\r', ' ');
    return mensaje.length() > 180 ? mensaje.substring(0, 180) : mensaje;
  }
}