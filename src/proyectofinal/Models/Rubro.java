package proyectofinal.Models;

import java.math.BigDecimal;

public record Rubro(String id,
    String descripcion,
    String tipoCalculo,
    BigDecimal valor,
    String cuenta) {
}