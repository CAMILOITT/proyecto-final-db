package proyectofinal.Models;

public class Ciudad {

  private final String id;
  private final String descripcion;

  public Ciudad(String id, String descripcion) {
    this.id = id;
    this.descripcion = descripcion;
  }

  public String getId() {
    return id;
  }

  public String getDescripcion() {
    return descripcion;
  }
}
