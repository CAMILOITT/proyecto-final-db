package proyectofinal.Models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ImportacionTabla {

  public enum TipoColumna {
    STRING,
    INT,
    DECIMAL,
    BOOLEAN,
    EMAIL,
    RUC,
    TELEFONO,
    ESTADO_ACT_INA,
    FECHA
  }

  public static class Columna {
    private final String nombre;
    private final String etiqueta;
    private final boolean requerida;
    private final TipoColumna tipo;
    private final boolean id;
    private final String tablaFk;

    public Columna(String nombre, String etiqueta, boolean requerida, TipoColumna tipo, boolean id) {
      this(nombre, etiqueta, requerida, tipo, id, null);
    }

    public Columna(String nombre, String etiqueta, boolean requerida, TipoColumna tipo, boolean id, String tablaFk) {
      this.nombre = nombre;
      this.etiqueta = etiqueta;
      this.requerida = requerida;
      this.tipo = tipo;
      this.id = id;
      this.tablaFk = tablaFk;
    }

    public String getNombre() {
      return nombre;
    }

    public String getEtiqueta() {
      return etiqueta;
    }

    public boolean isRequerida() {
      return requerida;
    }

    public TipoColumna getTipo() {
      return tipo;
    }

    public boolean isId() {
      return id;
    }

    public String getTablaFk() {
      return tablaFk;
    }
  }

  private final String nombreTabla;
  private final String nombreVisible;
  private final String columnaId;
  private final String prefijoId;
  private final int digitosId;
  private final List<Columna> columnas;

  public ImportacionTabla(String nombreTabla, String nombreVisible, String columnaId, String prefijoId, int digitosId,
      List<Columna> columnas) {
    this.nombreTabla = nombreTabla;
    this.nombreVisible = nombreVisible;
    this.columnaId = columnaId;
    this.prefijoId = prefijoId;
    this.digitosId = digitosId;
    this.columnas = Collections.unmodifiableList(new ArrayList<>(columnas));
  }

  public String getNombreTabla() {
    return nombreTabla;
  }

  public String getNombreVisible() {
    return nombreVisible;
  }

  public String getColumnaId() {
    return columnaId;
  }

  public String getPrefijoId() {
    return prefijoId;
  }

  public int getDigitosId() {
    return digitosId;
  }

  public List<Columna> getColumnas() {
    return columnas;
  }
}
