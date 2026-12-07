package proyectofinal.Models;

public record DetalleAjuste(String idAjuste,
    String idProducto,
    int cantidad,
    int qtyAjustada,
    String estado) {
}