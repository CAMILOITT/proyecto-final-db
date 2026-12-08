package proyectofinal.Models;

import java.sql.Timestamp;

import proyectofinal.Enum.EstadoDocumento;

public record Factura(String id,
    String idCliente,
    String idAsiento,
    String idFormaPago,
    String descripcion,
    Timestamp fechaHora,
    java.math.BigDecimal subtotal,
    java.math.BigDecimal iva,
    EstadoDocumento estado) {
}