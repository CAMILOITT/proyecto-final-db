package proyectofinal.Models;

import java.math.BigDecimal;

import proyectofinal.Enum.EstadoDocumento;

public record DetalleOrdenCompra(
    String dtocCodigo,
    String ocCodigo,
    String prodCodigo,
    String uniCodigo,
    BigDecimal dtocCantidad,
    BigDecimal dtocPrecioUnitario,
    EstadoDocumento dtocEstado) {
}