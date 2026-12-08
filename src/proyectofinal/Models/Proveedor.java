package proyectofinal.Models;

import proyectofinal.Enum.EstadoGeneral;

public record Proveedor(String id,
    String ciudad,
    String nombre,
    String ruc,
    String telefono,
    String celular,
    String mail,
    String direccion,
    EstadoGeneral estado) {
}