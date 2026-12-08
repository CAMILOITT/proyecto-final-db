package proyectofinal.Models;

import proyectofinal.Enum.EstadoDocumento;

public record DetalleAjuste(String idAjuste,
    String idProducto,
    int cantidad,
    int qtyAjustada,
    EstadoDocumento estado) {
}