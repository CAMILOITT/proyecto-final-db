package proyectofinal.Models;

import java.time.LocalDateTime;

import proyectofinal.Enum.EstadoDocumento;

public record Ajuste(String id,
    String idUsuario,
    String idAsiento,
    String descripcion,
    LocalDateTime fechaHora,
    int numProductos,
    EstadoDocumento estado) {
}