package proyectofinal.Models;

public record Cuenta(String id,
    String idPadre,
    String tipo,
    int nivel,
    String descripcion,
    String estado) {
}