package proyectofinal.Models;

import java.math.BigDecimal;

import proyectofinal.Enum.EstadoGeneral;

public record LineaAsiento(String idAsiento,
    int linea,
    String idCuenta,
    BigDecimal debe,
    BigDecimal haber,
    EstadoGeneral estado) {
}