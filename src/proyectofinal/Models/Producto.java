package proyectofinal.Models;

import java.math.BigDecimal;

public record Producto(String id,
    String descripcion,
    String umCompra,
    String umVenta,
    BigDecimal valorCompra,
    BigDecimal precioVenta,
    boolean gravaIva,
    int saldoInicial,
    int qtyIngresos,
    int qtyEgresos,
    int qtyAjustes,
    int saldoFinal,
    String estado) {
}