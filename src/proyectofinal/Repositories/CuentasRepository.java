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
    String sql = "SELECT id_cuenta, id_cuenta_padre, cue_tipo, cue_nivel, cue_descripcion, estado_cue FROM cuentas ORDER BY id_cuenta";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Cuenta(
            rs.getString("id_cuenta"), rs.getString("id_cuenta_padre"),
            rs.getString("cue_tipo"), rs.getInt("cue_nivel"),
            rs.getString("cue_descripcion"), EstadoGeneral.fromCodigo(rs.getString("estado_cue"))));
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
    String sql = "SELECT id_cuenta, id_cuenta_padre, cue_tipo, cue_nivel, cue_descripcion, estado_cue FROM cuentas WHERE id_cuenta = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Cuenta(
              rs.getString("id_cuenta"), rs.getString("id_cuenta_padre"),
              rs.getString("cue_tipo"), rs.getInt("cue_nivel"),
              rs.getString("cue_descripcion"), EstadoGeneral.fromCodigo(rs.getString("estado_cue")));
        }
      }
    }
    return null;
  }

  public void insertar(Cuenta c) throws SQLException {
    String sql = "INSERT INTO cuentas (id_cuenta, id_cuenta_padre, cue_tipo, cue_nivel, cue_descripcion, estado_cue) VALUES (?,?,?,?,?,?)";
    try (Connection conn = Conexion.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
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
  }

  public void actualizar(Cuenta c) throws SQLException {
    String sql = "UPDATE cuentas SET cue_descripcion=?, estado_cue=? WHERE id_cuenta=?";
    try (Connection conn = Conexion.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, c.descripcion());
      ps.setString(2, c.estado().getCodigo());
      ps.setString(3, c.id());
      ps.executeUpdate();
    }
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