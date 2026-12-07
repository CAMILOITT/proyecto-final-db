package proyectofinal.Models;

import java.math.BigDecimal;

public record DetallePago(String idPago,
    String idEmpleado,
    BigDecimal sueldo,
    BigDecimal bonificaciones,
    BigDecimal descuentos,
    BigDecimal valorNeto,
    String estado) {
}