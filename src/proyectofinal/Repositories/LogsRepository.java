package proyectofinal.Repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Models.Log;
import proyectofinal.config.Conexion;

public class LogsRepository {

  public List<Log> listar() throws SQLException {
    List<Log> resultado = new ArrayList<>();
    String sql = "SELECT id_log, log_fecha, log_usuario, log_accion, log_tabla, log_detalle, "
        + "dispositivo, data_antes, data_despues FROM logs ORDER BY log_fecha DESC, id_log";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        Timestamp fecha = rs.getTimestamp("log_fecha");
        resultado.add(new Log(
            rs.getString("id_log"), fecha,
            rs.getString("log_usuario"), rs.getString("log_accion"),
            rs.getString("log_tabla"), rs.getString("log_detalle"),
            rs.getString("dispositivo"), rs.getString("data_antes"),
            rs.getString("data_despues")));
      }
    }
    return resultado;
  }
}
