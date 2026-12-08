package proyectofinal.Models;

import proyectofinal.Enum.EstadoGeneral;

public record Cliente(String id,
    String idCiudad,
    String nombre,
    String ruc,
    String telefono,
    String celular,
    String mail,
    String direccion,
    EstadoGeneral estado) {
}