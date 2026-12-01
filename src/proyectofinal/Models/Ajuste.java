package proyectofinal.Models;

import java.sql.Timestamp;

public record Ajuste(String id, String idUsuario, String idAsiento, String descripcion,
    Timestamp fechaHora, int numProductos, String estado) {
}