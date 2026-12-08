package proyectofinal.Enum;

public enum EstadoDocumento {
  ABIERTO("ABI", "Abierto"),
  APROBADO("APR", "Aprobado"),
  ANULADO("ANU", "Anulado"),
  CERRADO("CER", "Cerrado"),
  MAYORIZADO("MAY", "Mayorizado");

  private final String codigo;
  private final String etiqueta;

  EstadoDocumento(String codigo, String etiqueta) {
    this.codigo = codigo;
    this.etiqueta = etiqueta;
  }

  public String getCodigo() {
    return codigo;
  }

  public String getEtiqueta() {
    return etiqueta;
  }

  public static EstadoDocumento fromCodigo(String codigo) {
    if (codigo == null)
      return ABIERTO;
    for (EstadoDocumento doc : values()) {
      if (doc.codigo.equalsIgnoreCase(codigo.trim())) {
        return doc;
      }
    }
    return ABIERTO;
  }

  public static EstadoDocumento fromEtiqueta(String etiqueta) {
    if (etiqueta == null)
      return ABIERTO;
    for (EstadoDocumento e : values()) {
      if (e.etiqueta.equalsIgnoreCase(etiqueta.trim()))
        return e;
    }
    return ABIERTO;
  }
}
