package proyectofinal.Repositories;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Asiento;
import proyectofinal.Models.LineaAsiento;
import proyectofinal.Utils.GeneradorIds;
import proyectofinal.config.Conexion;

public class AsientosRepository {

  public String generarCodigo() throws SQLException {
    String sql = "SELECT COALESCE(MAX(id_asiento), 'ASI00000') FROM asientos";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      String max = "ASI00000";
      if (rs.next())
        max = rs.getString(1);
      return GeneradorIds.siguienteDesdeMaximo(max, "ASI", 5);
    }
  }

  public Asiento buscarPorId(String id) throws SQLException {
    String sql = """
        SELECT id_asiento, id_usuario, asi_descripcion, asi_fechahora, asi_total_debe, asi_total_haber, estado_asi
        FROM asientos
        WHERE id_asiento = ?""";

    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Asiento(rs.getString("id_asiento"), rs.getString("id_usuario"),
              rs.getString("asi_descripcion"), rs.getTimestamp("asi_fechahora"),
              rs.getBigDecimal("asi_total_debe"), rs.getBigDecimal("asi_total_haber"),
              EstadoDocumento.fromCodigo(rs.getString("estado_asi")));
        }
      }
    }
    return null;
  }

  public List<Object[]> listar() throws SQLException {
    List<Object[]> resultado = new ArrayList<>();
    String sql = """
        SELECT id_asiento, asi_fechahora, asi_descripcion, asi_total_debe, asi_total_haber, estado_asi
        FROM asientos
        ORDER BY asi_fechahora DESC,
            id_asiento DESC""";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Object[] {
            rs.getString("id_asiento"),
            rs.getTimestamp("asi_fechahora"),
            rs.getString("asi_descripcion"),
            rs.getBigDecimal("asi_total_debe"),
            rs.getBigDecimal("asi_total_haber"),
            rs.getString("estado_asi")
        });
      }
    }
    return resultado;
  }

  public List<String> buscarCodigos(String texto) throws SQLException {
    List<String> resultado = new ArrayList<>();

    String sql = """
        SELECT id_asiento
        FROM asientos
        WHERE id_asiento ILIKE ?
          OR COALESCE(asi_descripcion, '') ILIKE ?
        ORDER BY id_asiento LIMIT 20""";

    String patron = "%" + (texto == null ? "" : texto.trim()) + "%";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, patron);
      ps.setString(2, patron);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next())
          resultado.add(rs.getString(1));
      }
    }
    return resultado;
  }

  public boolean existe(String id) throws SQLException {
    String sql = "SELECT 1 FROM asientos WHERE id_asiento = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  public boolean esAutomatico(String id) throws SQLException {
    String sql = """
        SELECT 1
        FROM facturas
        WHERE id_asiento = ?
        UNION
        SELECT 1
        FROM compras
        WHERE id_asiento = ?
        UNION
        SELECT 1
        FROM ajustes
        WHERE id_asiento = ?
        UNION
        SELECT 1
        FROM pagos
        WHERE id_asiento = ?""";

    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      ps.setString(2, id);
      ps.setString(3, id);
      ps.setString(4, id);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  public List<String[]> cuentasParaCombo() throws SQLException {
    List<String[]> r = new ArrayList<>();

    String sql = """
        SELECT id_cuenta, cue_descripcion
        FROM cuentas
        WHERE estado_cue = 'ACT'
          AND cue_nivel >= 4
        ORDER BY id_cuenta""";

    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next())
        r.add(new String[] { rs.getString("id_cuenta"), rs.getString("cue_descripcion") });
    }
    return r;
  }

  public List<Object[]> listarLineas(String idAsiento) throws SQLException {
    List<Object[]> r = new ArrayList<>();
    String sql = "SELECT cxa_linea, id_cuenta, cxa_debe, cxa_haber, estado_cxa FROM ctaxasi WHERE id_asiento = ? ORDER BY cxa_linea";
    // also get cuenta name
    String sql2 = "SELECT c.cue_descripcion FROM cuentas c WHERE c.id_cuenta = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, idAsiento);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          String cuenta = rs.getString("id_cuenta");
          String nombre = "";
          try (PreparedStatement ps2 = c.prepareStatement(sql2)) {
            ps2.setString(1, cuenta);
            try (ResultSet rs2 = ps2.executeQuery()) {
              if (rs2.next())
                nombre = rs2.getString(1);
            }
          }
          r.add(new Object[] { rs.getInt("cxa_linea"), cuenta, nombre,
              rs.getBigDecimal("cxa_debe"), rs.getBigDecimal("cxa_haber"), rs.getString("estado_cxa") });
        }
      }
    }
    return r;
  }

  public String usuarioActivo() throws SQLException {
    String sql = "SELECT id_usuario FROM usuarios WHERE estado_usr = 'ACT' ORDER BY id_usuario LIMIT 1";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      if (rs.next())
        return rs.getString(1);
    }
    return null;
  }

  public void guardar(Asiento a, List<LineaAsiento> lineas) throws SQLException {
    Connection c = Conexion.get();
    boolean prev = c.getAutoCommit();
    c.setAutoCommit(false);
    try {
      if (existe(a.id())) {
        String sql = "UPDATE asientos SET asi_descripcion = ?, asi_fechahora = ?, asi_total_debe = ?, asi_total_haber = ?, estado_asi = ? WHERE id_asiento = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setString(1, a.descripcion());
          ps.setTimestamp(2, a.fechaHora());
          ps.setBigDecimal(3, a.totalDebe());
          ps.setString(5, a.estado().getCodigo());
          ps.setString(6, a.id());
          ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM ctaxasi WHERE id_asiento = ?")) {
          ps.setString(1, a.id());
          ps.executeUpdate();
        }
      } else {
        String sql = "INSERT INTO asientos (id_asiento, id_usuario, asi_descripcion, asi_fechahora, asi_total_debe, asi_total_haber, estado_asi) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setString(1, a.id());
          ps.setString(2, a.idUsuario());
          ps.setString(3, a.descripcion());
          ps.setTimestamp(4, a.fechaHora());
          ps.setBigDecimal(5, a.totalDebe());
          ps.setString(7, a.estado().getCodigo());
          ps.executeUpdate();
        }
      }
      String sqlD = "INSERT INTO ctaxasi (id_asiento, cxa_linea, id_cuenta, cxa_debe, cxa_haber, estado_cxa) VALUES (?,?,?,?,?,?)";
      try (PreparedStatement ps = c.prepareStatement(sqlD)) {
        for (LineaAsiento l : lineas) {
          ps.setString(1, l.idAsiento());
          ps.setInt(2, l.linea());
          ps.setString(3, l.idCuenta());
          ps.setBigDecimal(4, l.debe());
          ps.setBigDecimal(5, l.haber());
          ps.setString(6, l.estado().getCodigo());
          ps.addBatch();
        }
        ps.executeBatch();
      }
      c.commit();
    } catch (SQLException e) {
      c.rollback();
      throw e;
    } finally {
      c.setAutoCommit(prev);
    }
  }

  public void mayorizar(String id) throws SQLException {
    Connection c = Conexion.get();
    boolean prev = c.getAutoCommit();
    c.setAutoCommit(false);
    try {
      // leer asiento y lineas
      Asiento a = buscarPorId(id);
      if (a == null)
        throw new SQLException("Asiento no encontrado");
      List<Object[]> lineas = listarLineas(id);
      BigDecimal debe = BigDecimal.ZERO, haber = BigDecimal.ZERO;
      for (Object[] l : lineas) {
        debe = debe.add((BigDecimal) l[3]);
        haber = haber.add((BigDecimal) l[4]);
      }
      if (debe.compareTo(haber) != 0 || debe.compareTo(BigDecimal.ZERO) <= 0) {
        throw new SQLException("El asiento no está cuadrado");
      }
      // actualizar saldos_cuenta
      int anio = a.fechaHora().toLocalDateTime().getYear();
      int mes = a.fechaHora().toLocalDateTime().getMonthValue();
      for (Object[] l : lineas) {
        String cuenta = (String) l[1];
        BigDecimal d = (BigDecimal) l[3];
        BigDecimal h = (BigDecimal) l[4];
        // upsert saldo
        String upsert = """
            INSERT INTO saldos_cuenta (id_cuenta, sal_anio, sal_mes, sal_debe, sal_haber)
            VALUES (?,?,?,?,?)
            ON CONFLICT (id_cuenta, sal_anio, sal_mes)
            DO UPDATE SET
              sal_debe = saldos_cuenta.sal_debe + EXCLUDED.sal_debe,
              sal_haber = saldos_cuenta.sal_haber + EXCLUDED.sal_haber""";
        try (PreparedStatement ps = c.prepareStatement(upsert)) {
          ps.setString(1, cuenta);
          ps.setInt(2, anio);
          ps.setInt(3, mes);
          ps.setBigDecimal(4, d);
          ps.setBigDecimal(5, h);
          ps.executeUpdate();
        }
      }
      try (PreparedStatement ps = c.prepareStatement(
          "UPDATE asientos SET estado_asi = ?, asi_total_debe = ?, asi_total_haber = ? WHERE id_asiento = ?")) {
        ps.setString(1, EstadoDocumento.MAYORIZADO.getCodigo());
        ps.setBigDecimal(2, debe);
        ps.setBigDecimal(3, haber);
        ps.setString(4, id);
        ps.executeUpdate();
      }
      c.commit();
    } catch (SQLException e) {
      c.rollback();
      throw e;
    } finally {
      c.setAutoCommit(prev);
    }
  }

  public void anular(String id) throws SQLException {
    Connection c = Conexion.get();
    boolean prev = c.getAutoCommit();
    c.setAutoCommit(false);
    try {
      Asiento a = buscarPorId(id);
      if (a == null)
        throw new SQLException("Asiento no encontrado");
      if (EstadoDocumento.MAYORIZADO.equals(a.estado())) {
        // revertir saldos
        List<Object[]> lineas = listarLineas(id);
        int anio = a.fechaHora().toLocalDateTime().getYear();
        int mes = a.fechaHora().toLocalDateTime().getMonthValue();
        for (Object[] l : lineas) {
          String cuenta = (String) l[1];
          BigDecimal d = (BigDecimal) l[3];
          BigDecimal h = (BigDecimal) l[4];
          String upsert = """
              INSERT INTO saldos_cuenta (id_cuenta, sal_anio, sal_mes, sal_debe, sal_haber) VALUES (?,?,?,?,?)
              ON CONFLICT (id_cuenta, sal_anio, sal_mes)
              DO UPDATE SET sal_debe = saldos_cuenta.sal_debe - EXCLUDED.sal_debe,
                  sal_haber = saldos_cuenta.sal_haber - EXCLUDED.sal_haber""";

          try (PreparedStatement ps = c.prepareStatement(upsert)) {
            ps.setString(1, cuenta);
            ps.setInt(2, anio);
            ps.setInt(3, mes);
            ps.setBigDecimal(4, d);
            ps.setBigDecimal(5, h);
            ps.executeUpdate();
          }
        }
      }
      try (PreparedStatement ps = c.prepareStatement("UPDATE asientos SET estado_asi = ? WHERE id_asiento = ?")) {
        ps.setString(1, EstadoDocumento.ANULADO.getCodigo());
        ps.setString(2, id);
        ps.executeUpdate();
      }
      try (PreparedStatement ps = c.prepareStatement("UPDATE ctaxasi SET estado_cxa = ? WHERE id_asiento = ?")) {
        ps.setString(1, EstadoGeneral.INACTIVO.getCodigo());
        ps.setString(2, id);
        ps.executeUpdate();
      }
      c.commit();
    } catch (SQLException e) {
      c.rollback();
      throw e;
    } finally {
      c.setAutoCommit(prev);
    }
  }

  public void cambiarEstado(String id, EstadoDocumento estado) throws SQLException {
    String sql = "UPDATE asientos SET estado_asi = ? WHERE id_asiento = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
  }
}
