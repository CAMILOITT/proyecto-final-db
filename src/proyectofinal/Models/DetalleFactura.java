package proyectofinal.Models;

import java.math.BigDecimal;

import proyectofinal.Enum.EstadoDocumento;

public record DetalleFactura(String idFactura,
    String idProducto,
    int cantidad,
    BigDecimal valor,
    EstadoDocumento estado) {
}