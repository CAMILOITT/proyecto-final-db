package proyectofinal.Models;

import java.math.BigDecimal;

public record LineaAsiento(String idAsiento,
    int linea,
    String idCuenta,
    BigDecimal debe,
    BigDecimal haber,
    String estado) {
}