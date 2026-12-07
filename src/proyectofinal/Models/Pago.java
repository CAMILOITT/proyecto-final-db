package proyectofinal.Models;

import java.sql.Date;

public record Pago(String id,
    String idAsiento,
    String descripcion,
    Date fechaInicio,
    Date fechaFin,
    String estado) {
}