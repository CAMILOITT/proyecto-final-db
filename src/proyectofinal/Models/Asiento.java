package proyectofinal.Models;

import java.sql.Timestamp;

public record Asiento(
    String id,
    String idUsuario,
    String descripcion,
    Timestamp fechaHora,
    java.math.BigDecimal totalDebe,
    java.math.BigDecimal totalHaber,
    String estado) {
}