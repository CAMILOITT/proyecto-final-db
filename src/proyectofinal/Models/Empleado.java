package proyectofinal.Models;

import java.math.BigDecimal;
import java.sql.Date;

import proyectofinal.Enum.EstadoGeneral;

public record Empleado(String id,
    String idDepartamento,
    String idRol,
    String cedula,
    String apellido1,
    String apellido2,
    String nombre1,
    String nombre2,
    String sexo,
    Date fechaNacimiento,
    BigDecimal sueldo,
    String mail,
    String mailPersonal,
    EstadoGeneral estado) {
}