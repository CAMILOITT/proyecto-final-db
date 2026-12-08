package proyectofinal.Models;

import java.sql.Timestamp;

public record Log(String id,
    Timestamp fecha,
    String usuario,
    String accion,
    String tabla,
    String detalle,
    String dispositivo,
    String dataAntes,
    String dataDespues) {
}
