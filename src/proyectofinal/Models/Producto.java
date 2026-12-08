package proyectofinal.Models;

import java.math.BigDecimal;

import proyectofinal.Enum.EstadoGeneral;

public record Producto(String id,
    String nombre,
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
    EstadoGeneral estado) {
}