package proyectofinal.Models;

import java.math.BigDecimal;

import proyectofinal.Enum.EstadoGeneral;

public record DetallePago(String idPago,
    String idEmpleado,
    BigDecimal sueldo,
    BigDecimal bonificaciones,
    BigDecimal descuentos,
    BigDecimal valorNeto,
    EstadoGeneral estado) {
}