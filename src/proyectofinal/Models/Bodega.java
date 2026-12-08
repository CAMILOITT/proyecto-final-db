package proyectofinal.Models;

import proyectofinal.Enum.EstadoGeneral;

public class Bodega {

  private final String id;
  private final String nombre;
  private final String direccion;
  private final EstadoGeneral estado;

  public Bodega(String id, String nombre, String direccion, EstadoGeneral estado) {
    this.id = id;
    this.nombre = nombre;
    this.direccion = direccion;
    this.estado = estado;
  }

  public String getId() {
    return id;
  }

  public String getNombre() {
    return nombre;
  }

  public String getDireccion() {
    return direccion;
  }

  public EstadoGeneral getEstado() {
    return estado;
  }
}
