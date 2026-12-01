package proyectofinal.Repositories;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Models.DetalleOrdenCompra;
import proyectofinal.Models.OrdenCompra;
import proyectofinal.config.Conexion;

public class OrdenesCompraRepository {

  public List<OrdenCompra> listar() throws SQLException {
    List<OrdenCompra> resultado = new ArrayList<>();
    String sql = "SELECT id_compra, id_proveedor, oc_fecha_hora, oc_subtotal, oc_iva, estado_oc "
        + "FROM compras ORDER BY id_compra";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(mapear(rs));
      }
    }
    return resultado;
  }

  public OrdenCompra buscarPorNumero(String numero) throws SQLException {
    return buscarPorCodigo(numero);
  }

  public OrdenCompra buscarPorCodigo(String codigo) throws SQLException {
    String sql = "SELECT id_compra, id_proveedor, oc_fecha_hora, oc_subtotal, oc_iva, estado_oc "
        + "FROM compras WHERE id_compra = ?";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, codigo);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return mapear(rs);
        }
      }
    }
    return null;
  }

  public List<DetalleOrdenCompra> listarDetalle(String ocCodigo) throws SQLException {
    List<DetalleOrdenCompra> resultado = new ArrayList<>();
    String sql = "SELECT id_compra, id_producto, pxo_cantidad, pxo_valor, estado_pxoc "
        + "FROM proxoc WHERE id_compra = ? ORDER BY id_producto";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, ocCodigo);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          resultado.add(new DetalleOrdenCompra(
              null,
              rs.getString("id_compra"),
              rs.getString("id_producto"),
              null,
              new BigDecimal(rs.getInt("pxo_cantidad")),
              rs.getBigDecimal("pxo_valor"),
              rs.getString("estado_pxoc")));
        }
      }
    }
    return resultado;
  }

  public String siguienteCodigoCompra() throws SQLException {
    String sql = "SELECT MAX(id_compra) FROM compras";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      if (rs.next()) {
        String max = rs.getString(1);
        if (max == null || max.trim().isEmpty()) {
          return "OC0001";
        }
        String numero = max.trim();
        if (numero.startsWith("OC")) {
          numero = numero.substring(2);
        }
        int n = 0;
        try {
          n = Integer.parseInt(numero.trim());
        } catch (NumberFormatException e) {
          n = 0;
        }
        return String.format("OC%04d", n + 1);
      }
    }
    return "OC0001";
  }

  public void insertar(OrdenCompra o, List<DetalleOrdenCompra> detalles) throws SQLException {
    String sqlCab = "INSERT INTO compras (id_compra, id_proveedor, id_asiento, oc_fecha_hora, "
        + "oc_subtotal, oc_iva, estado_oc) VALUES (?,?,?,?,?,?,?)";
    String sqlDet = "INSERT INTO proxoc (id_compra, id_producto, pxo_cantidad, pxo_valor, estado_pxoc) "
        + "VALUES (?,?,?,?,?)";

    try (Connection c = Conexion.get()) {
      c.setAutoCommit(false);
      try {
        try (PreparedStatement ps = c.prepareStatement(sqlCab)) {
          ps.setString(1, o.ocCodigo());
          ps.setString(2, o.provCodigo());
          ps.setNull(3, Types.VARCHAR);
          ps.setTimestamp(4, o.ocFecha());
          ps.setBigDecimal(5, o.ocSubtotal());
          ps.setBigDecimal(6, o.ocIva());
          ps.setString(7, o.ocEstado());
          ps.executeUpdate();
        }

        try (PreparedStatement ps = c.prepareStatement(sqlDet)) {
          if (detalles != null) {
            for (DetalleOrdenCompra d : detalles) {
              ps.setString(1, o.ocCodigo());
              ps.setString(2, d.prodCodigo());
              ps.setInt(3, d.dtocCantidad() == null ? 0 : d.dtocCantidad().intValue());
              ps.setBigDecimal(4, d.dtocPrecioUnitario());
              ps.setString(5, d.dtocEstado() == null ? "ACT" : d.dtocEstado());
              ps.addBatch();
            }
            ps.executeBatch();
          }
        }

        c.commit();
      } catch (SQLException e) {
        try {
          c.rollback();
        } catch (SQLException ignored) {
        }
        throw e;
      } finally {
        try {
          c.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
      }
    }
  }

  public void actualizarEstado(String ocCodigo, String estado) throws SQLException {
    String sql = "UPDATE compras SET estado_oc = ? WHERE id_compra = ?";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql)) {
      c.setAutoCommit(true);
      ps.setString(1, estado);
      ps.setString(2, ocCodigo);
      ps.executeUpdate();
      c.commit();
    }
  }

  public List<String[]> listarProveedores() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_proveedor, prv_nombre FROM proveedores WHERE estado_prv = 'ACT' ORDER BY prv_nombre";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new String[] { rs.getString("id_proveedor"), rs.getString("prv_nombre") });
      }
    }
    return resultado;
  }

  public List<String[]> listarBodegas() throws SQLException {
    return new ArrayList<>();
  }

  public List<String[]> listarUnidades() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_unidad_medida, um_descripcion FROM unidades_medidas ORDER BY um_descripcion";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new String[] { rs.getString("id_unidad_medida"), rs.getString("um_descripcion") });
      }
    }
    return resultado;
  }

  public List<String[]> listarProductos() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_producto, pro_descripcion, pro_valor_compra, pro_grava_iva FROM productos WHERE estado_prod = 'ACT' ORDER BY pro_descripcion";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        BigDecimal costo = rs.getBigDecimal("pro_valor_compra");
        boolean iva = rs.getBoolean("pro_grava_iva");
        resultado.add(new String[] {
            rs.getString("id_producto"),
            rs.getString("pro_descripcion"),
            costo == null ? "" : costo.toPlainString(),
            iva ? "15" : "0"
        });
      }
    }
    return resultado;
  }

  public List<String[]> listarDepartamentos() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_departamento, dep_nombre FROM departamentos WHERE estado_dep = 'ACT' ORDER BY dep_nombre";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new String[] { rs.getString("id_departamento"), rs.getString("dep_nombre") });
      }
    }
    return resultado;
  }

  public List<String[]> listarEmpleados() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_empleado, emp_nombre1, emp_apellido1, emp_apellido2 FROM empleados WHERE estado_emp = 'ACT' ORDER BY emp_apellido1, emp_nombre1";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        String nom = rs.getString("emp_nombre1");
        String a1 = rs.getString("emp_apellido1");
        String a2 = rs.getString("emp_apellido2");
        StringBuilder sb = new StringBuilder();
        if (nom != null)
          sb.append(nom.trim());
        if (a1 != null && !a1.trim().isEmpty()) {
          if (sb.length() > 0)
            sb.append(' ');
          sb.append(a1.trim());
        }
        if (a2 != null && !a2.trim().isEmpty()) {
          if (sb.length() > 0)
            sb.append(' ');
          sb.append(a2.trim());
        }
        resultado.add(new String[] { rs.getString("id_empleado"), sb.toString().trim() });
      }
    }
    return resultado;
  }

  private static OrdenCompra mapear(ResultSet rs) throws SQLException {
    Timestamp fecha = rs.getTimestamp("oc_fecha_hora");
    String id = rs.getString("id_compra");
    return new OrdenCompra(
        id,
        id,
        null,
        null,
        rs.getString("id_proveedor"),
        null,
        fecha,
        null,
        rs.getBigDecimal("oc_subtotal"),
        BigDecimal.ZERO,
        rs.getBigDecimal("oc_iva"),
        BigDecimal.ZERO,
        rs.getBigDecimal("oc_subtotal").add(rs.getBigDecimal("oc_iva")),
        rs.getString("estado_oc"));
  }
}
