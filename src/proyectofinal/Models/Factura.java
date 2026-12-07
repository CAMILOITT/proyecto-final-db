package proyectofinal.Models;

import java.sql.Timestamp;

public record Factura(String id,
    String idCliente,
    String idAsiento,
    String descripcion,
    Timestamp fechaHora,
    java.math.BigDecimal subtotal,
    java.math.BigDecimal iva,
    String estado) {
}