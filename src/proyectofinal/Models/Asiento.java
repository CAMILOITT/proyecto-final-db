package proyectofinal.Models;

import java.sql.Timestamp;

import proyectofinal.Enum.EstadoDocumento;

public record Asiento(
    String id,
    String idUsuario,
    String descripcion,
    Timestamp fechaHora,
    java.math.BigDecimal totalHaber,
    java.math.BigDecimal totalDebe,
    EstadoDocumento estado) {
}