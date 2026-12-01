package proyectofinal.Utils;

public final class Estados {

  private Estados() {
  }

  public static String general(String codigo) {
    return "INA".equals(codigo) ? "Inactivo" : "Activo";
  }

  public static String codigoGeneral(String etiqueta) {
    return "Inactivo".equals(etiqueta) ? "INA" : "ACT";
  }

  public static String documento(String codigo) {
    if (codigo == null) {
      return "";
    }
    switch (codigo) {
      case "ABI":
        return "Abierto";
      case "APR":
        return "Aprobado";
      case "ANU":
        return "Anulado";
      case "CER":
        return "Cerrado";
      case "MAY":
        return "Mayorizado";
      default:
        return codigo;
    }
  }

  public static String codigoDocumento(String etiqueta) {
    if (etiqueta == null) {
      return "ABI";
    }
    switch (etiqueta) {
      case "Abierto":
        return "ABI";
      case "Aprobado":
        return "APR";
      case "Anulado":
        return "ANU";
      case "Cerrado":
        return "CER";
      case "Mayorizado":
        return "MAY";
      default:
        return "ABI";
    }
  }
}
