package proyectofinal.Models;

import java.math.BigDecimal;

import proyectofinal.Enum.EstadoDocumento;

public record DetalleOrdenCompra(
    String dtocCodigo,
    String ocCodigo,
    String prodCodigo,
    String prodDescripcion,
    BigDecimal dtocCantidad,
    BigDecimal dtocPrecioUnitario,
    EstadoDocumento dtocEstado) {
}