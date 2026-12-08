package proyectofinal.Models;

import proyectofinal.Enum.EstadoGeneral;

public record Cuenta(String id,
    String idPadre,
    String tipo,
    int nivel,
    String descripcion,
    EstadoGeneral estado,
    String idBanco,
    String banco,
    String numeroCuenta,
    String tipoCuentaBancaria) {
}