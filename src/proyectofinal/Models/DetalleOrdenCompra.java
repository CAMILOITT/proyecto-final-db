package proyectofinal.Models;

import java.math.BigDecimal;

public record DetalleOrdenCompra(
    String dtocCodigo,
    String ocCodigo,
    String prodCodigo,
    String uniCodigo,
    BigDecimal dtocCantidad,
    BigDecimal dtocPrecioUnitario,
    String dtocEstado) {
}