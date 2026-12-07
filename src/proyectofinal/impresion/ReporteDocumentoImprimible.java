package proyectofinal.impresion;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Vector;

/**
 * Renderiza un reporte P4.4 con cabecera institucional, detalle de registros y pie de totales
 * para mostrarlo en DialogoVistaPreviaImpresion.
 */
public final class ReporteDocumentoImprimible implements DocumentoImprimible {

  private final String tituloReporte;
  private final String modulo;
  private final String fechaGeneracion;
  private final String filtrosAplicados;
  private final String[] encabezados;
  private final List<Vector<Object>> filas;
  private final String resumenPie;

  public ReporteDocumentoImprimible(
      String tituloReporte,
      String modulo,
      String fechaGeneracion,
      String filtrosAplicados,
      String[] encabezados,
      List<Vector<Object>> filas,
      String resumenPie) {
    this.tituloReporte = tituloReporte;
    this.modulo = modulo;
    this.fechaGeneracion = fechaGeneracion;
    this.filtrosAplicados = filtrosAplicados;
    this.encabezados = encabezados;
    this.filas = filas;
    this.resumenPie = resumenPie;
  }

  @Override
  public String titulo() {
    return tituloReporte;
  }

  @Override
  public BufferedImage renderizar() {
    RenderizadorTicket r = RenderizadorTicket.crear();

    // Cabecera del reporte
    r.centrado(ConfiguracionImpresion.NOMBRE_COMERCIO, true, 22);
    r.centrado(ConfiguracionImpresion.SUBTITULO_COMERCIO, false, 14);
    r.separador();
    r.negrita("REPORTE: " + tituloReporte);
    r.texto("Módulo: " + modulo);
    r.texto("Generado: " + fechaGeneracion);
    if (filtrosAplicados != null && !filtrosAplicados.isEmpty()) {
      r.envolver("Filtros: " + filtrosAplicados);
    }
    r.separador();

    // Detalle (hasta 40 filas para vista previa rápida)
    int limite = Math.min(filas.size(), 40);
    for (int i = 0; i < limite; i++) {
      Vector<Object> fila = filas.get(i);
      StringBuilder sb = new StringBuilder();
      int cols = Math.min(fila.size(), 4);
      for (int c = 0; c < cols; c++) {
        if (c > 0) sb.append(" | ");
        sb.append(encabezados[c]).append(": ").append(fila.get(c));
      }
      if (fila.size() > 4) {
        sb.append(" | ").append(encabezados[fila.size() - 1]).append(": ").append(fila.get(fila.size() - 1));
      }
      r.envolver((i + 1) + ". " + sb);
    }
    if (filas.size() > limite) {
      r.texto("... y " + (filas.size() - limite) + " registro(s) más.");
    }

    // Pie de página del reporte
    r.separador();
    r.negrita("Total registros: " + filas.size());
    if (resumenPie != null && !resumenPie.isEmpty()) {
      r.envolver(resumenPie);
    }
    r.centrado("Página 1 de 1 | MiTienda ERP", false, 12);

    return r.render();
  }
}
