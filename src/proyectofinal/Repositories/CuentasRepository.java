package proyectofinal.Repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Cuenta;
import proyectofinal.config.Conexion;

public class CuentasRepository {

  public List<Cuenta> listar() throws SQLException {
    List<Cuenta> resultado = new ArrayList<>();
    String sql = "SELECT c.id_cuenta, c.id_cuenta_padre, c.cue_tipo, c.cue_nivel, "
        + "c.cue_descripcion, c.estado_cue, cb.id_banco, b.ban_nombre, "
        + "cb.cba_numero, cb.cba_tipo FROM cuentas c "
        + "LEFT JOIN cuentas_bancarias cb ON cb.id_cuenta = c.id_cuenta "
        + "LEFT JOIN bancos b ON b.id_banco = cb.id_banco ORDER BY c.id_cuenta";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Cuenta(
            rs.getString("id_cuenta"), rs.getString("id_cuenta_padre"),
            rs.getString("cue_tipo"), rs.getInt("cue_nivel"),
            rs.getString("cue_descripcion"), EstadoGeneral.fromCodigo(rs.getString("estado_cue")),
            rs.getString("id_banco"), rs.getString("ban_nombre"),
            rs.getString("cba_numero"), rs.getString("cba_tipo")));
      }
    }
    return resultado;
  }

  public String generarCodigo(String idPadre) throws SQLException {
    if (idPadre == null || idPadre.isBlank()) {
      String sql = "SELECT id_cuenta FROM cuentas WHERE id_cuenta_padre IS NULL";
      int max = 0;
      try (Connection c = Conexion.get();
          PreparedStatement ps = c.prepareStatement(sql);
          ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          String id = rs.getString("id_cuenta");
          if (id == null)
            continue;
          int val;
          try {
            val = Integer.parseInt(id.trim());
          } catch (NumberFormatException e) {
            val = 0;
          }
          if (val > max)
            max = val;
        }
      }
      return String.valueOf(max + 1);
    } else {
      String sql = "SELECT id_cuenta FROM cuentas WHERE id_cuenta_padre = ?";
      int max = 0;
      try (Connection c = Conexion.get();
          PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, idPadre);
        try (ResultSet rs = ps.executeQuery()) {
          while (rs.next()) {
            String id = rs.getString("id_cuenta");
            if (id == null)
              continue;
            int idx = id.lastIndexOf('.');
            String seg = idx >= 0 ? id.substring(idx + 1) : id;
            int val;
            try {
              val = Integer.parseInt(seg.trim());
            } catch (NumberFormatException e) {
              val = 0;
            }
            if (val > max)
              max = val;
          }
        }
      }
      return idPadre + "." + String.format("%02d", max + 1);
    }
  }

  public Cuenta buscarPorId(String id) throws SQLException {
    String sql = "SELECT c.id_cuenta, c.id_cuenta_padre, c.cue_tipo, c.cue_nivel, "
        + "c.cue_descripcion, c.estado_cue, cb.id_banco, b.ban_nombre, "
        + "cb.cba_numero, cb.cba_tipo FROM cuentas c "
        + "LEFT JOIN cuentas_bancarias cb ON cb.id_cuenta = c.id_cuenta "
        + "LEFT JOIN bancos b ON b.id_banco = cb.id_banco WHERE c.id_cuenta = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Cuenta(
              rs.getString("id_cuenta"), rs.getString("id_cuenta_padre"),
              rs.getString("cue_tipo"), rs.getInt("cue_nivel"),
              rs.getString("cue_descripcion"), EstadoGeneral.fromCodigo(rs.getString("estado_cue")),
              rs.getString("id_banco"), rs.getString("ban_nombre"),
              rs.getString("cba_numero"), rs.getString("cba_tipo"));
        }
      }
    }
    return null;
  }

  public void insertar(Cuenta c) throws SQLException {
    try (Connection conn = Conexion.get()) {
      boolean autoCommit = conn.getAutoCommit();
      conn.setAutoCommit(false);
      try {
        String sql = "INSERT INTO cuentas (id_cuenta, id_cuenta_padre, cue_tipo, cue_nivel, cue_descripcion, estado_cue) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
          ps.setString(1, c.id());
          if (c.idPadre() == null || c.idPadre().isBlank())
            ps.setNull(2, Types.VARCHAR);
          else
            ps.setString(2, c.idPadre());
          ps.setString(3, c.tipo());
          ps.setInt(4, c.nivel());
          ps.setString(5, c.descripcion());
          ps.setString(6, c.estado().getCodigo());
          ps.executeUpdate();
        }
        guardarDatosBancarios(conn, c);
        conn.commit();
      } catch (SQLException e) {
        conn.rollback();
        throw e;
      } finally {
        conn.setAutoCommit(autoCommit);
      }
    }
  }

  public void actualizar(Cuenta c) throws SQLException {
    try (Connection conn = Conexion.get()) {
      boolean autoCommit = conn.getAutoCommit();
      conn.setAutoCommit(false);
      try {
        String sql = "UPDATE cuentas SET cue_descripcion=?, estado_cue=? WHERE id_cuenta=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
          ps.setString(1, c.descripcion());
          ps.setString(2, c.estado().getCodigo());
          ps.setString(3, c.id());
          ps.executeUpdate();
        }
        guardarDatosBancarios(conn, c);
        conn.commit();
      } catch (SQLException e) {
        conn.rollback();
        throw e;
      } finally {
        conn.setAutoCommit(autoCommit);
      }
    }
  }

  private void guardarDatosBancarios(Connection conn, Cuenta cuenta) throws SQLException {
    if (cuenta.idBanco() == null || cuenta.idBanco().isBlank()) {
      try (PreparedStatement ps = conn.prepareStatement(
          "DELETE FROM cuentas_bancarias WHERE id_cuenta = ?")) {
        ps.setString(1, cuenta.id());
        ps.executeUpdate();
      }
      return;
    }

    String sql = "INSERT INTO cuentas_bancarias (id_cuenta, id_banco, cba_numero, cba_tipo) "
        + "VALUES (?, ?, ?, ?) ON CONFLICT (id_cuenta) DO UPDATE SET "
        + "id_banco = EXCLUDED.id_banco, cba_numero = EXCLUDED.cba_numero, "
        + "cba_tipo = EXCLUDED.cba_tipo";
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, cuenta.id());
      ps.setString(2, cuenta.idBanco());
      ps.setString(3, cuenta.numeroCuenta());
      ps.setString(4, cuenta.tipoCuentaBancaria());
      ps.executeUpdate();
    }
  }

  public List<String[]> bancos() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_banco, ban_nombre FROM bancos "
        + "WHERE estado_ban = 'ACT' ORDER BY ban_nombre";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new String[] { rs.getString("id_banco"), rs.getString("ban_nombre") });
      }
    }
    return resultado;
  }

  public List<String[]> tiposCuenta() throws SQLException {
    List<String[]> r = new ArrayList<>();
    String sql = "SELECT id_tipo_cta, tip_descripcion FROM tipo_cuenta ORDER BY id_tipo_cta";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next())
        r.add(new String[] { rs.getString("id_tipo_cta"), rs.getString("tip_descripcion") });
    }
    return r;
  }

  public List<String[]> cuentasActivas() throws SQLException {
    List<String[]> r = new ArrayList<>();
    String sql = "SELECT id_cuenta, cue_descripcion, cue_nivel FROM cuentas WHERE estado_cue='ACT' ORDER BY id_cuenta";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next())
        r.add(new String[] { rs.getString("id_cuenta"), rs.getString("cue_descripcion"), String.valueOf(rs.getInt("cue_nivel")) });
    }
    return r;
  }

  public void cambiarEstado(String id, EstadoGeneral estado) throws SQLException {
    String sql = "UPDATE cuentas SET estado_cue = ? WHERE id_cuenta = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
  }
}