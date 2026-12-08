package proyectofinal.Models;

import java.sql.Date;

import proyectofinal.Enum.EstadoDocumento;

public record Pago(String id,
    String idAsiento,
    String descripcion,
    Date fechaInicio,
    Date fechaFin,
    EstadoDocumento estado) {
}