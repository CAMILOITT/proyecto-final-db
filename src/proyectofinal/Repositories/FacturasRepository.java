package proyectofinal.Repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.DetalleFactura;
import proyectofinal.Models.Factura;
import proyectofinal.config.Conexion;

public class FacturasRepository {

  public String generarCodigo() throws SQLException {
    String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(id_factura FROM 4) AS INTEGER)), 0) FROM facturas";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      int n = 0;
      if (rs.next())
        n = rs.getInt(1);
      return String.format("FAC%06d", n + 1);
    }
  }

  public Factura buscarPorId(String id) throws SQLException {
    String sql = "SELECT id_factura, id_cliente, id_asiento, fac_id_forma_pago, fac_descripcion, fac_fecha_hora, fac_subtotal, fac_iva, estado_fac FROM facturas WHERE id_factura = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Factura(rs.getString("id_factura"), rs.getString("id_cliente"),
              rs.getString("id_asiento"), rs.getString("fac_id_forma_pago"),
              rs.getString("fac_descripcion"),
              rs.getTimestamp("fac_fecha_hora"), rs.getBigDecimal("fac_subtotal"),
              rs.getBigDecimal("fac_iva"), EstadoDocumento.fromCodigo(rs.getString("estado_fac")));
        }
      }
    }
    return null;
  }

  public List<Object[]> listar() throws SQLException {
    List<Object[]> resultado = new ArrayList<>();
    String sql = "SELECT f.id_factura, f.fac_fecha_hora, COALESCE(c.cli_nombre, f.id_cliente) AS cliente, "
        + "fp.fpa_descripcion AS forma_pago, f.fac_descripcion, f.fac_subtotal, f.fac_iva, "
        + "f.fac_subtotal + f.fac_iva AS total, f.estado_fac "
        + "FROM facturas f LEFT JOIN clientes c ON c.id_cliente = f.id_cliente "
        + "LEFT JOIN formas_pago fp ON fp.id_forma_pago = f.fac_id_forma_pago "
        + "ORDER BY f.fac_fecha_hora DESC, f.id_factura DESC";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Object[] {
            rs.getString("id_factura"),
            rs.getTimestamp("fac_fecha_hora"),
            rs.getString("cliente"),
            rs.getString("forma_pago"),
            rs.getString("fac_descripcion"),
            rs.getBigDecimal("fac_subtotal"),
            rs.getBigDecimal("fac_iva"),
            rs.getBigDecimal("total"),
            rs.getString("estado_fac")
        });
      }
    }
    return resultado;
  }

  public List<String[]> formasPago() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_forma_pago, fpa_descripcion FROM formas_pago "
        + "WHERE estado_fpa = 'ACT' ORDER BY id_forma_pago";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new String[] {
            rs.getString("id_forma_pago"),
            rs.getString("fpa_descripcion")
        });
      }
    }
    return resultado;
  }

  public List<String> buscarCodigos(String texto) throws SQLException {
    List<String> resultado = new ArrayList<>();
    String sql = "SELECT id_factura FROM facturas WHERE id_factura ILIKE ? "
        + "OR COALESCE(fac_descripcion, '') ILIKE ? ORDER BY id_factura LIMIT 20";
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
    String sql = "SELECT 1 FROM facturas WHERE id_factura = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  public List<String[]> clientesParaCombo() throws SQLException {
    List<String[]> r = new ArrayList<>();
    String sql = "SELECT c.id_cliente, c.cli_nombre, c.cli_ruc_ced, c.cli_direccion, c.cli_telefono, c.id_ciudad, ci.ciu_descripcion "
        +
        "FROM clientes c JOIN ciudades ci ON ci.id_ciudad = c.id_ciudad WHERE c.estado_cli = 'ACT' ORDER BY c.id_cliente";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        r.add(new String[] { rs.getString("id_cliente"), rs.getString("cli_nombre"),
            rs.getString("cli_ruc_ced"), rs.getString("cli_direccion"),
            rs.getString("cli_telefono"), rs.getString("id_ciudad"), rs.getString("ciu_descripcion") });
      }
    }
    return r;
  }

  public List<String[]> productosParaCombo() throws SQLException {
    List<String[]> r = new ArrayList<>();
    String sql = "SELECT id_producto, pro_descripcion, pro_um_venta, pro_saldo_final, pro_precio_venta, pro_grava_iva, pro_valor_compra FROM productos WHERE estado_prod = 'ACT' ORDER BY id_producto";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        r.add(new String[] { rs.getString("id_producto"), rs.getString("pro_descripcion"),
            rs.getString("pro_um_venta"), String.valueOf(rs.getInt("pro_saldo_final")),
            rs.getBigDecimal("pro_precio_venta").toPlainString(),
            rs.getBoolean("pro_grava_iva") ? "1" : "0" });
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

  public List<Object[]> listarDetalleConProducto(String idFactura) throws SQLException {
    List<Object[]> r = new ArrayList<>();
    String sql = "SELECT p.id_producto, p.pro_descripcion, p.pro_um_venta, p.pro_saldo_final, p.pro_precio_venta, p.pro_grava_iva, x.pxf_cantidad, x.pxf_valor, x.estado_pxf "
        +
        "FROM proxfac x JOIN productos p ON p.id_producto = x.id_producto WHERE x.id_factura = ? ORDER BY p.id_producto";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, idFactura);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          r.add(new Object[] { rs.getString("id_producto"), rs.getString("pro_descripcion"),
              rs.getString("pro_um_venta"), rs.getInt("pro_saldo_final"),
              rs.getBigDecimal("pro_precio_venta"), rs.getBoolean("pro_grava_iva"),
              rs.getInt("pxf_cantidad"), rs.getBigDecimal("pxf_valor"),
              rs.getString("estado_pxf") });
        }
      }
    }
    return r;
  }

  public void guardar(Factura f, List<DetalleFactura> detalles) throws SQLException {
    boolean existe = existe(f.id());
    Connection c = Conexion.get();
    boolean prev = c.getAutoCommit();
    c.setAutoCommit(false);
    try {
      if (existe) {
        String sql = "UPDATE facturas SET id_cliente = ?, fac_id_forma_pago = ?, fac_descripcion = ?, fac_fecha_hora = ?, fac_subtotal = ?, fac_iva = ?, estado_fac = ? WHERE id_factura = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setString(1, f.idCliente());
          ps.setString(2, f.idFormaPago());
          ps.setString(3, f.descripcion());
          ps.setTimestamp(4, f.fechaHora());
          ps.setBigDecimal(5, f.subtotal());
          ps.setBigDecimal(6, f.iva());
          ps.setString(7, f.estado().getCodigo());
          ps.setString(8, f.id());
          ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM proxfac WHERE id_factura = ?")) {
          ps.setString(1, f.id());
          ps.executeUpdate();
        }
      } else {
        String sql = "INSERT INTO facturas (id_factura, id_cliente, id_asiento, fac_id_forma_pago, fac_descripcion, fac_fecha_hora, fac_subtotal, fac_iva, estado_fac) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setString(1, f.id());
          ps.setString(2, f.idCliente());
          ps.setString(3, f.idAsiento());
          ps.setString(4, f.idFormaPago());
          ps.setString(5, f.descripcion());
          ps.setTimestamp(6, f.fechaHora());
          ps.setBigDecimal(7, f.subtotal());
          ps.setBigDecimal(8, f.iva());
          ps.setString(9, f.estado().getCodigo());
          ps.executeUpdate();
        }
      }
      String sqlD = "INSERT INTO proxfac (id_factura, id_producto, pxf_cantidad, pxf_valor, estado_pxf) VALUES (?,?,?,?,?)";
      try (PreparedStatement ps = c.prepareStatement(sqlD)) {
        for (DetalleFactura d : detalles) {
          ps.setString(1, d.idFactura());
          ps.setString(2, d.idProducto());
          ps.setInt(3, d.cantidad());
          ps.setBigDecimal(4, d.valor());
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
    String sql = "UPDATE facturas SET estado_fac = ? WHERE id_factura = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement("UPDATE proxfac SET estado_pxf = ? WHERE id_factura = ?")) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
  }

  public void aprobar(String id) throws SQLException {
    List<Object[]> det = listarDetalleConProducto(id);
    Connection c = Conexion.get();
    boolean prev = c.getAutoCommit();
    c.setAutoCommit(false);
    try {
      // descontar stock
      for (Object[] d : det) {
        String prod = (String) d[0];
        int cant = (Integer) d[6];
        String sql = "UPDATE productos SET pro_qty_egresos = pro_qty_egresos + ?, pro_saldo_final = pro_saldo_final - ? WHERE id_producto = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setInt(1, cant);
          ps.setInt(2, cant);
          ps.setString(3, prod);
          ps.executeUpdate();
        }
      }
      // crear entrega
      String idEntrega = generarCodigoEntrega(c);
      String sqlE = "INSERT INTO entregas (id_entrega, id_factura, id_usuario, ent_descripcion, ent_fechahora, ent_num_produc, estado_ent) VALUES (?,?,?,?,CURRENT_TIMESTAMP,?,?)";
      // obtener usuario de la factura? usar activo
      String usuario = null;
      try (
          PreparedStatement ps = c
              .prepareStatement("SELECT id_usuario FROM usuarios WHERE estado_usr='ACT' ORDER BY id_usuario LIMIT 1");
          ResultSet rs = ps.executeQuery()) {
        if (rs.next())
          usuario = rs.getString(1);
      }
      try (PreparedStatement ps = c.prepareStatement(sqlE)) {
        ps.setString(1, idEntrega);
        ps.setString(2, id);
        ps.setString(3, usuario == null ? "" : usuario);
        ps.setString(4, "Entrega de " + id);
        ps.setInt(5, det.size());
        ps.setString(6, EstadoGeneral.ACTIVO.getCodigo());
        ps.executeUpdate();
      }
      String sqlPE = "INSERT INTO proxent (id_entrega, id_producto, pxe_cantidad, pxe_qty_entregada, estado_pxe) VALUES (?,?,?,?,?)";
      try (PreparedStatement ps = c.prepareStatement(sqlPE)) {
        for (Object[] d : det) {
          ps.setString(1, idEntrega);
          ps.setString(2, (String) d[0]);
          ps.setInt(3, (Integer) d[6]);
          ps.setInt(4, (Integer) d[6]);
          ps.setString(5, EstadoGeneral.ACTIVO.getCodigo());
          ps.addBatch();
        }
        ps.executeBatch();
      }
      try (PreparedStatement ps = c.prepareStatement("UPDATE facturas SET estado_fac = ? WHERE id_factura = ?")) {
        ps.setString(1, EstadoDocumento.APROBADO.getCodigo());
        ps.setString(2, id);
        ps.executeUpdate();
      }
      try (PreparedStatement ps = c.prepareStatement("UPDATE proxfac SET estado_pxf = ? WHERE id_factura = ?")) {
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

  private String generarCodigoEntrega(Connection c) throws SQLException {
    String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(id_entrega FROM 4) AS INTEGER)), 0) FROM entregas";
    try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
      int n = 0;
      if (rs.next())
        n = rs.getInt(1);
      return String.format("ENT%06d", n + 1);
    }
  }

  public void anular(String id) throws SQLException {
    Factura f = buscarPorId(id);
    EstadoDocumento estadoActual = (f == null) ? null : f.estado();
    List<Object[]> det = EstadoDocumento.APROBADO.equals(estadoActual) ? listarDetalleConProducto(id) : null;
    Connection c = Conexion.get();
    boolean prev = c.getAutoCommit();
    c.setAutoCommit(false);
    try {
      if (EstadoDocumento.APROBADO.equals(estadoActual)) {
        // revertir stock segun proxent
        for (Object[] d : det) {
          String prod = (String) d[0];
          int cant = (Integer) d[6];
          String sql = "UPDATE productos SET pro_qty_egresos = pro_qty_egresos - ?, pro_saldo_final = pro_saldo_final + ? WHERE id_producto = ?";
          try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, cant);
            ps.setInt(2, cant);
            ps.setString(3, prod);
            ps.executeUpdate();
          }
        }
        // anular entregas
        try (PreparedStatement ps = c.prepareStatement("UPDATE entregas SET estado_ent = ? WHERE id_factura = ?")) {
          ps.setString(1, EstadoDocumento.ANULADO.getCodigo());
          ps.setString(2, id);
          ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement(
            "UPDATE proxent SET estado_pxe = ? WHERE id_entrega IN (SELECT id_entrega FROM entregas WHERE id_factura = ?)")) {
          ps.setString(1, EstadoDocumento.ANULADO.getCodigo());
          ps.setString(2, id);
          ps.executeUpdate();
        }
      }
      try (PreparedStatement ps = c.prepareStatement("UPDATE facturas SET estado_fac = ? WHERE id_factura = ?")) {
        ps.setString(1, EstadoDocumento.ANULADO.getCodigo());
        ps.setString(2, id);
        ps.executeUpdate();
      }
      try (PreparedStatement ps = c.prepareStatement("UPDATE proxfac SET estado_pxf = ? WHERE id_factura = ?")) {
        ps.setString(1, EstadoDocumento.ANULADO.getCodigo());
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
