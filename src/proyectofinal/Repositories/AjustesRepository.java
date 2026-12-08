package proyectofinal.Repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Models.Ajuste;
import proyectofinal.Models.DetalleAjuste;
import proyectofinal.Utils.GeneradorIds;
import proyectofinal.config.Conexion;

public class AjustesRepository {

  public String generarCodigo() throws SQLException {
    String sql = "SELECT COALESCE(MAX(id_ajuste), 'AJU000000') FROM ajustes";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      String max = "AJU000000";

      if (rs.next())
        max = rs.getString(1);

      return GeneradorIds.siguienteDesdeMaximo(max, "AJU", 6);
    }
  }

  public Ajuste buscarPorId(String id) throws SQLException {
    String sql = """
        SELECT
          id_ajuste, id_usuario, id_asiento, aju_descripcion, aju_fechahora, aju_num_produc, estado_aju
        FROM ajustes
        WHERE id_ajuste = ?""";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Ajuste(
              rs.getString("id_ajuste"),
              rs.getString("id_usuario"),
              rs.getString("id_asiento"),
              rs.getString("aju_descripcion"),
              rs.getObject("aju_fechahora", LocalDateTime.class),
              rs.getInt("aju_num_produc"),
              EstadoDocumento.fromCodigo(rs.getString("estado_aju")));
        }
      }
    }
    return null;
  }

  public List<Object[]> listar() throws SQLException {
    List<Object[]> resultado = new ArrayList<>();
    String sql = """
        SELECT id_ajuste, aju_fechahora, aju_descripcion, aju_num_produc, estado_aju
        FROM ajustes
        ORDER BY aju_fechahora DESC,
          id_ajuste DESC""";

    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Object[] {
            rs.getString("id_ajuste"),
            rs.getTimestamp("aju_fechahora"),
            rs.getString("aju_descripcion"),
            rs.getInt("aju_num_produc"),
            rs.getString("estado_aju")
        });
      }
    }
    return resultado;
  }

  public List<String> buscarCodigos(String texto) throws SQLException {
    List<String> resultado = new ArrayList<>();
    String sql = """
        SELECT id_ajuste
          FROM ajustes
        WHERE id_ajuste ILIKE ?
          OR COALESCE(aju_descripcion, '') ILIKE ?
        ORDER BY id_ajuste LIMIT 20""";
    String patron = "%" + (texto == null ? "" : texto.trim()) + "%";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, patron);
      ps.setString(2, patron);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          resultado.add(rs.getString("id_ajuste"));
        }
      }
    }
    return resultado;
  }

  public List<Object[]> listarDetalleConProducto(String idAjuste) throws SQLException {
    List<Object[]> resultado = new ArrayList<>();
    String sql = """
          SELECT
            p.id_producto,
            p.pro_descripcion,
            p.pro_um_venta,
            p.pro_saldo_final,
            p.pro_valor_compra,
            x.pxa_cantidad,
            x.pxa_qty_ajustada,
            x.estado_pxa
          FROM proxaju x
          JOIN productos p ON p.id_producto = x.id_producto
          WHERE x.id_ajuste = ?
          ORDER BY p.id_producto
        """;

    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, idAjuste);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          resultado.add(new Object[] {
              rs.getString("id_producto"), rs.getString("pro_descripcion"),
              rs.getString("pro_um_venta"), rs.getInt("pro_saldo_final"),
              rs.getBigDecimal("pro_valor_compra"), rs.getInt("pxa_cantidad"),
              rs.getInt("pxa_qty_ajustada"), rs.getString("estado_pxa")
          });
        }
      }
    }
    return resultado;
  }

  public List<String[]> productosParaCombo() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = """
        SELECT id_producto, pro_descripcion, pro_um_venta, pro_saldo_final, pro_valor_compra
        FROM productos
        WHERE estado_prod = 'ACT'
        ORDER BY id_producto""";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new String[] {
            rs.getString("id_producto"), rs.getString("pro_descripcion"),
            rs.getString("pro_um_venta"), String.valueOf(rs.getInt("pro_saldo_final")),
            rs.getBigDecimal("pro_valor_compra").toPlainString()
        });
      }
    }
    return resultado;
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

  public boolean existe(String id) throws SQLException {
    String sql = "SELECT 1 FROM ajustes WHERE id_ajuste = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  public void guardar(Ajuste a, List<DetalleAjuste> detalles) throws SQLException {
    Connection c = Conexion.get();
    boolean prev = c.getAutoCommit();
    c.setAutoCommit(false);
    try {
      if (existe(a.id())) {
        String sql = "UPDATE ajustes SET aju_descripcion = ?, aju_num_produc = ?, estado_aju = ? WHERE id_ajuste = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setString(1, a.descripcion());
          ps.setInt(2, a.numProductos());
          ps.setString(3, a.estado().getCodigo());
          ps.setString(4, a.id());
          ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM proxaju WHERE id_ajuste = ?")) {
          ps.setString(1, a.id());
          ps.executeUpdate();
        }
      } else {
        String sql = "INSERT INTO ajustes (id_ajuste, id_usuario, id_asiento, aju_descripcion, aju_fechahora, aju_num_produc, estado_aju) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setString(1, a.id());
          ps.setString(2, a.idUsuario());
          ps.setString(3, a.idAsiento());
          ps.setString(4, a.descripcion());
          ps.setObject(5, a.fechaHora());
          ps.setInt(6, a.numProductos());
          ps.setString(7, a.estado().getCodigo());
          ps.executeUpdate();
        }
      }
      String sqlD = "INSERT INTO proxaju (id_ajuste, id_producto, pxa_cantidad, pxa_qty_ajustada, estado_pxa) VALUES (?,?,?,?,?)";
      try (PreparedStatement ps = c.prepareStatement(sqlD)) {
        for (DetalleAjuste d : detalles) {
          ps.setString(1, d.idAjuste());
          ps.setString(2, d.idProducto());
          ps.setInt(3, d.cantidad());
          ps.setInt(4, d.qtyAjustada());
          ps.setString(5, d.estado().getCodigo());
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

  public void cambiarEstado(String id, EstadoDocumento estado) throws SQLException {
    String sql = "UPDATE ajustes SET estado_aju = ? WHERE id_ajuste = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement("UPDATE proxaju SET estado_pxa = ? WHERE id_ajuste = ?")) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
  }

  public void aprobar(String id) throws SQLException {
    Connection c = Conexion.get();
    boolean prev = c.getAutoCommit();
    c.setAutoCommit(false);
    try {
      // actualizar stock por linea
      List<Object[]> det = listarDetalleConProducto(id);
      for (Object[] d : det) {
        String prod = (String) d[0];
        int cant = (Integer) d[5];
        String sql = "UPDATE productos SET pro_qty_ajustes = pro_qty_ajustes + ?, pro_saldo_final = pro_saldo_final + ? WHERE id_producto = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setInt(1, Math.abs(cant));
          ps.setInt(2, cant);
          ps.setString(3, prod);
          ps.executeUpdate();
        }
      }
      try (PreparedStatement ps = c.prepareStatement("UPDATE ajustes SET estado_aju = ? WHERE id_ajuste = ?")) {
        ps.setString(1, EstadoDocumento.APROBADO.getCodigo());
        ps.setString(2, id);
        ps.executeUpdate();
      }
      try (PreparedStatement ps = c.prepareStatement("UPDATE proxaju SET estado_pxa = ? WHERE id_ajuste = ?")) {
        ps.setString(1, EstadoDocumento.APROBADO.getCodigo());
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
}
