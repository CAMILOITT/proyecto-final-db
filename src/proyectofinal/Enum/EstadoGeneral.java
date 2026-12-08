package proyectofinal.Enum;

public enum EstadoGeneral {
  ACTIVO("ACT", "Activo"),
  INACTIVO("INA", "Inactivo");

  private final String codigo;
  private final String etiqueta;

  EstadoGeneral(String codigo, String etiqueta) {
    this.codigo = codigo;
    this.etiqueta = etiqueta;
  }

  public String getCodigo() {
    return codigo;
  }

  public String getEtiqueta() {
    return etiqueta;
  }

  public static EstadoGeneral fromCodigo(String codigo) {
    return "INA".equalsIgnoreCase(codigo) ? INACTIVO : ACTIVO;
  }

  public static EstadoGeneral fromEtiqueta(String etiqueta) {
    return "Inactivo".equalsIgnoreCase(etiqueta) ? INACTIVO : ACTIVO;
  }
}
