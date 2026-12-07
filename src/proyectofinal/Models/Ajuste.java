package proyectofinal.Models;

import java.time.LocalDateTime;

import proyectofinal.Enum.EstadoAsiento;

public record Ajuste(String id,
    String idUsuario,
    String idAsiento,
    String descripcion,
    LocalDateTime fechaHora,
    int numProductos,
    EstadoAsiento estado) {

  // public Ajuste(String id, String idUsuario, String idAsiento, String
  // descripcion, LocalDateTime localDateTime,
  // int int1, EstadoAsiento valueOf) {
  // // TODO Auto-generated constructor stub
  // }
}