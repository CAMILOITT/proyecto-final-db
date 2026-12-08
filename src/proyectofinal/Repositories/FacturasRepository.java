package proyectofinal.Repositories;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    Connection c = Conexion.get();
    boolean prev = c.getAutoCommit();
    c.setAutoCommit(false);
    try {
      String estadoActual = null;
      String idAsientoActual = f.idAsiento();
      try (PreparedStatement ps = c.prepareStatement(
          "SELECT estado_fac, id_asiento FROM facturas WHERE id_factura = ? FOR UPDATE")) {
        ps.setString(1, f.id());
        try (ResultSet rs = ps.executeQuery()) {
          if (rs.next()) {
            estadoActual = rs.getString("estado_fac");
            String idAsientoBd = rs.getString("id_asiento");
            if (idAsientoActual == null || idAsientoActual.isBlank()) {
              idAsientoActual = idAsientoBd;
            }
          }
        }
      }

      if ("ANU".equals(estadoActual)) {
        throw new SQLException("No se puede modificar una factura anulada.");
      }

      boolean existe = estadoActual != null;
      boolean aprobada = "APR".equals(estadoActual);
      String estadoGuardar = aprobada ? "APR" : "ABI";

      Map<String, Integer> cantidadesViejas = new HashMap<>();
      String idEntrega = null;
      if (aprobada) {
        try (PreparedStatement ps = c.prepareStatement(
            "SELECT id_producto, pxf_cantidad FROM proxfac WHERE id_factura = ?")) {
          ps.setString(1, f.id());
          try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
              cantidadesViejas.put(rs.getString("id_producto"), rs.getInt("pxf_cantidad"));
            }
          }
        }

        String estadoEntrega = null;
        try (PreparedStatement ps = c.prepareStatement(
            "SELECT id_entrega, estado_ent FROM entregas WHERE id_factura = ? FOR UPDATE LIMIT 1")) {
          ps.setString(1, f.id());
          try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
              idEntrega = rs.getString("id_entrega");
              estadoEntrega = rs.getString("estado_ent");
            }
          }
        }
        if (idEntrega == null) {
          throw new SQLException("No se encontró la salida de bodega de la factura aprobada.");
        }
        if (!"PEN".equals(estadoEntrega)) {
          throw new SQLException("No se puede modificar la factura porque la salida de bodega ya fue confirmada o cancelada.");
        }
      }

      if (existe) {
        String sql = "UPDATE facturas SET id_cliente = ?, fac_id_forma_pago = ?, fac_descripcion = ?, fac_fecha_hora = ?, fac_subtotal = ?, fac_iva = ?, estado_fac = ? WHERE id_factura = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setString(1, f.idCliente());
          ps.setString(2, f.idFormaPago());
          ps.setString(3, f.descripcion());
          ps.setTimestamp(4, f.fechaHora());
          ps.setBigDecimal(5, f.subtotal());
          ps.setBigDecimal(6, f.iva());
          ps.setString(7, estadoGuardar);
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
          ps.setString(9, "ABI");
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
          ps.setString(5, estadoGuardar);
          ps.addBatch();
        }
        ps.executeBatch();
      }

      if (aprobada) {
        Map<String, Integer> deltas = new HashMap<>(cantidadesViejas);
        for (String prod : new ArrayList<>(deltas.keySet())) {
          deltas.put(prod, -deltas.get(prod));
        }
        for (DetalleFactura d : detalles) {
          deltas.put(d.idProducto(), deltas.getOrDefault(d.idProducto(), 0) + d.cantidad());
        }
        try (PreparedStatement ps = c.prepareStatement(
            "UPDATE productos SET pro_qty_egresos = pro_qty_egresos + ?, pro_saldo_final = pro_saldo_final - ? WHERE id_producto = ?")) {
          for (Map.Entry<String, Integer> e : deltas.entrySet()) {
            if (e.getValue() == 0) {
              continue;
            }
            ps.setInt(1, e.getValue());
            ps.setInt(2, e.getValue());
            ps.setString(3, e.getKey());
            ps.addBatch();
          }
          ps.executeBatch();
        }

        try (PreparedStatement ps = c.prepareStatement(
            "UPDATE entregas SET ent_num_produc = ?, ent_fechahora = ?, ent_descripcion = ? WHERE id_entrega = ?")) {
          ps.setInt(1, detalles.size());
          ps.setTimestamp(2, f.fechaHora());
          ps.setString(3, "Entrega pendiente de " + f.id());
          ps.setString(4, idEntrega);
          ps.executeUpdate();
        }

        try (PreparedStatement ps = c.prepareStatement("DELETE FROM proxent WHERE id_entrega = ?")) {
          ps.setString(1, idEntrega);
          ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement(
            "INSERT INTO proxent (id_entrega, id_producto, pxe_cantidad, pxe_qty_entregada, estado_pxe) VALUES (?,?,?,?,?)")) {
          for (DetalleFactura d : detalles) {
            ps.setString(1, idEntrega);
            ps.setString(2, d.idProducto());
            ps.setInt(3, d.cantidad());
            ps.setInt(4, 0);
            ps.setString(5, "PEN");
            ps.addBatch();
          }
          ps.executeBatch();
        }

        sincronizarAsientoFactura(c, f, detalles, idAsientoActual);
      }

      c.commit();
    } catch (SQLException e) {
      c.rollback();
      throw e;
    } finally {
      c.setAutoCommit(prev);
    }
  }

  private void sincronizarAsientoFactura(Connection c, Factura f, List<DetalleFactura> detalles, String idAsientoActual)
      throws SQLException {
    String idAsiento = idAsientoActual;
    if (idAsiento == null || idAsiento.isBlank()) {
      try (PreparedStatement ps = c.prepareStatement("SELECT id_asiento FROM facturas WHERE id_factura = ?")) {
        ps.setString(1, f.id());
        try (ResultSet rs = ps.executeQuery()) {
          if (rs.next()) {
            idAsiento = rs.getString(1);
          }
        }
      }
    }

    BigDecimal costo = BigDecimal.ZERO;
    if (!detalles.isEmpty()) {
      StringBuilder in = new StringBuilder();
      for (int i = 0; i < detalles.size(); i++) {
        if (i > 0)
          in.append(",");
        in.append("?");
      }
      String sqlCosto = "SELECT id_producto, pro_valor_compra FROM productos WHERE id_producto IN (" + in + ")";
      Map<String, BigDecimal> costos = new HashMap<>();
      try (PreparedStatement ps = c.prepareStatement(sqlCosto)) {
        int idx = 1;
        for (DetalleFactura d : detalles) {
          ps.setString(idx++, d.idProducto());
        }
        try (ResultSet rs = ps.executeQuery()) {
          while (rs.next()) {
            costos.put(rs.getString("id_producto"), rs.getBigDecimal("pro_valor_compra"));
          }
        }
      }
      for (DetalleFactura d : detalles) {
        BigDecimal costoUnit = costos.get(d.idProducto());
        if (costoUnit == null) {
          costoUnit = BigDecimal.ZERO;
        }
        costo = costo.add(costoUnit.multiply(BigDecimal.valueOf(d.cantidad())));
      }
    }

    BigDecimal subtotal = f.subtotal() == null ? BigDecimal.ZERO : f.subtotal();
    BigDecimal iva = f.iva() == null ? BigDecimal.ZERO : f.iva();
    BigDecimal total = subtotal.add(iva).add(costo);

    if (idAsiento == null || idAsiento.isBlank()) {
      idAsiento = generarCodigoAsiento(c);
      try (PreparedStatement ps = c.prepareStatement(
          "INSERT INTO asientos (id_asiento, id_usuario, asi_descripcion, asi_fechahora, asi_total_debe, asi_total_haber, estado_asi) VALUES (?,?,?,?,?,?,?)")) {
        ps.setString(1, idAsiento);
        ps.setString(2, usuarioActivo(c));
        ps.setString(3, "Factura " + f.id());
        ps.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
        ps.setBigDecimal(5, total);
        ps.setBigDecimal(6, total);
        ps.setString(7, "PEN");
        ps.executeUpdate();
      }
    } else {
      try (PreparedStatement ps = c.prepareStatement("DELETE FROM ctaxasi WHERE id_asiento = ?")) {
        ps.setString(1, idAsiento);
        ps.executeUpdate();
      }
      try (PreparedStatement ps = c.prepareStatement(
          "UPDATE asientos SET asi_descripcion = ?, asi_fechahora = ?, asi_total_debe = ?, asi_total_haber = ?, estado_asi = ? WHERE id_asiento = ?")) {
        ps.setString(1, "Factura " + f.id());
        ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
        ps.setBigDecimal(3, total);
        ps.setBigDecimal(4, total);
        ps.setString(5, "PEN");
        ps.setString(6, idAsiento);
        int updated = ps.executeUpdate();
        if (updated == 0) {
          try (PreparedStatement ins = c.prepareStatement(
              "INSERT INTO asientos (id_asiento, id_usuario, asi_descripcion, asi_fechahora, asi_total_debe, asi_total_haber, estado_asi) VALUES (?,?,?,?,?,?,?)")) {
            ins.setString(1, idAsiento);
            ins.setString(2, usuarioActivo(c));
            ins.setString(3, "Factura " + f.id());
            ins.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            ins.setBigDecimal(5, total);
            ins.setBigDecimal(6, total);
            ins.setString(7, "PEN");
            ins.executeUpdate();
          }
        }
      }
    }

    int linea = 1;
    linea = insertarLineaAsientoSiExisteCuenta(c, idAsiento, linea, "1.01.02.01", subtotal.add(iva), BigDecimal.ZERO);
    linea = insertarLineaAsientoSiExisteCuenta(c, idAsiento, linea, "4.01.01", BigDecimal.ZERO, subtotal);
    if (iva.compareTo(BigDecimal.ZERO) > 0) {
      linea = insertarLineaAsientoSiExisteCuenta(c, idAsiento, linea, "2.01.07.01", BigDecimal.ZERO, iva);
    }
    if (costo.compareTo(BigDecimal.ZERO) > 0) {
      linea = insertarLineaAsientoSiExisteCuenta(c, idAsiento, linea, "5.01.01", costo, BigDecimal.ZERO);
      linea = insertarLineaAsientoSiExisteCuenta(c, idAsiento, linea, "1.01.03.01", BigDecimal.ZERO, costo);
    }

    try (PreparedStatement ps = c.prepareStatement("UPDATE facturas SET id_asiento = ? WHERE id_factura = ?")) {
      ps.setString(1, idAsiento);
      ps.setString(2, f.id());
      ps.executeUpdate();
    }
  }

  private int insertarLineaAsientoSiExisteCuenta(Connection c, String idAsiento, int linea, String cuenta,
      BigDecimal debe, BigDecimal haber) throws SQLException {
    if (!existeCuenta(c, cuenta)) {
      return linea;
    }
    try (PreparedStatement ps = c.prepareStatement(
        "INSERT INTO ctaxasi (id_asiento, cxa_linea, id_cuenta, cxa_debe, cxa_haber, estado_cxa) VALUES (?,?,?,?,?,?)")) {
      ps.setString(1, idAsiento);
      ps.setInt(2, linea);
      ps.setString(3, cuenta);
      ps.setBigDecimal(4, debe);
      ps.setBigDecimal(5, haber);
      ps.setString(6, "ACT");
      ps.executeUpdate();
    }
    return linea + 1;
  }

  private boolean existeCuenta(Connection c, String idCuenta) throws SQLException {
    try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM cuentas WHERE id_cuenta = ?")) {
      ps.setString(1, idCuenta);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  private String usuarioActivo(Connection c) throws SQLException {
    String sql = "SELECT id_usuario FROM usuarios WHERE estado_usr = 'ACT' ORDER BY id_usuario LIMIT 1";
    try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
      if (rs.next()) {
        return rs.getString(1);
      }
    }
    return "admin";
  }

  private String generarCodigoAsiento(Connection c) throws SQLException {
    String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(id_asiento FROM 4) AS BIGINT)), 0) + 1 FROM asientos";
    try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
      long n = 1;
      if (rs.next()) {
        n = rs.getLong(1);
      }
      return String.format("ASI%06d", n);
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
    Connection c = Conexion.get();
    boolean previo = c.getAutoCommit();
    c.setAutoCommit(false);
    try (CallableStatement cs = c.prepareCall("CALL public.sp_aprobar_factura(?)")) {
      cs.setString(1, id);
      cs.execute();
      c.commit();
    } catch (SQLException e) {
      c.rollback();
      throw e;
    } finally {
      c.setAutoCommit(previo);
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
          ps.setString(1, "CAN");
          ps.setString(2, id);
          ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement(
            "UPDATE proxent SET estado_pxe = ? WHERE id_entrega IN (SELECT id_entrega FROM entregas WHERE id_factura = ?)")) {
          ps.setString(1, "CAN");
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
