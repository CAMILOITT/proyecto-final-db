package proyectofinal.Models;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

import proyectofinal.Enum.EstadoDocumento;

public record OrdenCompra(
    String ocCodigo,
    String ocNumero,
    String empCodigoSolicita,
    String empCodigoAprueba,
    String provCodigo,
    String provNombre,
    String bodegaCodigo,
    String bodegaNombre,
    String depCodigo,
    Timestamp ocFecha,
    Date ocFechaEntregaEstimada,
    BigDecimal ocSubtotal,
    BigDecimal ocDescuento,
    BigDecimal ocIva,
    BigDecimal ocIce,
    BigDecimal ocTotal,
    EstadoDocumento ocEstado) {
}