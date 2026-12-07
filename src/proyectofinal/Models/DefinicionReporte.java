package proyectofinal.Models;

import java.awt.Color;

/**
 * Define un reporte disponible en el entregable P4.4 junto con su vista SQL,
 * columnas de filtro y columnas numéricas a totalizar en el pie de página.
 */
public class DefinicionReporte {

  private final String clave;
  private final String modulo;
  private final String titulo;
  private final String vistaSql;
  private final String[] columnasSql;
  private final String[] encabezados;
  private final String campoBusquedaDefault;
  private final String campoFecha;
  private final String campoEstado;
  private final String ordenDefault;
  private final int[] columnasDerecha;
  private final int[] columnasSumar;
  private final int colEstado;
  private final Color acento;

  public DefinicionReporte(
      String clave,
      String modulo,
      String titulo,
      String vistaSql,
      String[] columnasSql,
      String[] encabezados,
      String campoBusquedaDefault,
      String campoFecha,
      String campoEstado,
      String ordenDefault,
      int[] columnasDerecha,
      int[] columnasSumar,
      int colEstado,
      Color acento) {
    this.clave = clave;
    this.modulo = modulo;
    this.titulo = titulo;
    this.vistaSql = vistaSql;
    this.columnasSql = columnasSql;
    this.encabezados = encabezados;
    this.campoBusquedaDefault = campoBusquedaDefault;
    this.campoFecha = campoFecha;
    this.campoEstado = campoEstado;
    this.ordenDefault = ordenDefault;
    this.columnasDerecha = columnasDerecha == null ? new int[0] : columnasDerecha;
    this.columnasSumar = columnasSumar == null ? new int[0] : columnasSumar;
    this.colEstado = colEstado;
    this.acento = acento;
  }

  public String getClave() {
    return clave;
  }

  public String getModulo() {
    return modulo;
  }

  public String getTitulo() {
    return titulo;
  }

  public String getVistaSql() {
    return vistaSql;
  }

  public String[] getColumnasSql() {
    return columnasSql;
  }

  public String[] getEncabezados() {
    return encabezados;
  }

  public String getCampoBusquedaDefault() {
    return campoBusquedaDefault;
  }

  public String getCampoFecha() {
    return campoFecha;
  }

  public String getCampoEstado() {
    return campoEstado;
  }

  public String getOrdenDefault() {
    return ordenDefault;
  }

  public int[] getColumnasDerecha() {
    return columnasDerecha;
  }

  public int[] getColumnasSumar() {
    return columnasSumar;
  }

  public int getColEstado() {
    return colEstado;
  }

  public Color getAcento() {
    return acento;
  }

  @Override
  public String toString() {
    return "[" + modulo + "] " + titulo;
  }
}
