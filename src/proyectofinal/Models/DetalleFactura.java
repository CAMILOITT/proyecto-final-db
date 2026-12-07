package proyectofinal.Models;

import java.math.BigDecimal;

public record DetalleFactura(String idFactura,
    String idProducto,
    int cantidad,
    BigDecimal valor,
    String estado) {
}