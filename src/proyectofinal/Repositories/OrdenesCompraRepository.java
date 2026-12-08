package proyectofinal.Repositories;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import org.postgresql.util.PGobject;

import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Models.DatosOrdenCompra;
import proyectofinal.Models.DetalleOrdenCompra;
import proyectofinal.Models.OrdenCompra;
import proyectofinal.config.Conexion;

/**
 * Acceso a datos de Orden de Compra.
 *
 * Toda la lógica cabecera-detalle (numeración, totales, IVA, stock y bitácora)
 * vive en la base de datos: sql/ordenes_compra_sp.sql. Aquí solo se invocan los
 * procedimientos y funciones con {@link CallableStatement}.
 */
public class OrdenesCompraRepository {

  private static final String SQL_CREAR = "{ ? = call sp_crear_orden_compra(?, ?, ?) }";
  // pgjdbc traduce la forma {call ...} a SELECT, que no puede invocar un
  // PROCEDURE; por eso se usa CALL explícito sobre CallableStatement.
  private static final String SQL_ANULAR = "CALL sp_anular_orden_compra(?, ?)";
  private static final String SQL_APROBAR = "CALL sp_aprobar_orden_compra(?, ?)";
  private static final String SQL_LISTAR = "SELECT * FROM fn_listar_ordenes_compra()";
  private static final String SQL_CONSULTAR = "SELECT * FROM fn_consultar_orden_compra(?)";
  private static final String USUARIO_POR_DEFECTO = "admin";

  // ------------------------------------------------------------------
  // Orden de compra: operaciones sobre la base de datos
  // ------------------------------------------------------------------

  public List<OrdenCompra> listar() throws SQLException {
    List<OrdenCompra> resultado = new ArrayList<>();
    Connection c = Conexion.get();
    try (CallableStatement cs = c.prepareCall(SQL_LISTAR);
        ResultSet rs = cs.executeQuery()) {
      while (rs.next()) {
        resultado.add(mapearCabecera(rs));
      }
    }
    return resultado;
  }

  public OrdenCompra buscarPorNumero(String numero) throws SQLException {
    return buscarPorCodigo(numero);
  }

  public OrdenCompra buscarPorCodigo(String codigo) throws SQLException {
    Connection c = Conexion.get();
    try (CallableStatement cs = c.prepareCall(SQL_CONSULTAR)) {
      cs.setString(1, codigo);
      try (ResultSet rs = cs.executeQuery()) {
        if (rs.next()) {
          return mapearCabecera(rs);
        }
      }
    }
    return null;
  }

  public DatosOrdenCompra datosComplementarios(String codigo) throws SQLException {
    String sql = "SELECT id_bodega, oc_fecha_entrega FROM compras WHERE id_compra = ?";
    Connection c = Conexion.get();
    try (PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, codigo);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new DatosOrdenCompra(rs.getString("id_bodega"), rs.getDate("oc_fecha_entrega"));
        }
      }
    }
    return null;
  }

  public List<DetalleOrdenCompra> listarDetalle(String ocCodigo) throws SQLException {
    List<DetalleOrdenCompra> resultado = new ArrayList<>();
    Connection c = Conexion.get();
    try (CallableStatement cs = c.prepareCall(SQL_CONSULTAR)) {
      cs.setString(1, ocCodigo);
      try (ResultSet rs = cs.executeQuery()) {
        while (rs.next()) {
          String idProducto = rs.getString("id_producto");
          // La función devuelve la cabecera con LEFT JOIN: si no hay detalle,
          // las columnas del producto vienen nulas.
          if (idProducto == null) {
            continue;
          }
          int cantidad = rs.getInt("pxo_cantidad");
          resultado.add(new DetalleOrdenCompra(
              null,
              rs.getString("id_compra"),
              idProducto,
              null,
              BigDecimal.valueOf(cantidad),
              rs.getBigDecimal("pxo_valor"),
              EstadoDocumento.fromCodigo(rs.getString("estado_pxoc"))));
        }
      }
    }
    return resultado;
  }

  /**
   * Crea la cabecera y el detalle de la OC en una sola transacción de la BD.
   *
   * @return el id generado por la base de datos (por ejemplo OC0013).
   */
  public String crear(OrdenCompra orden, List<DetalleOrdenCompra> detalles, String usuario,
      String bodegaCodigo, EstadoDocumento estadoDeseado) throws SQLException {
    if (orden == null || bodegaCodigo == null || bodegaCodigo.trim().isEmpty()) {
      throw new SQLException("La orden y la bodega son obligatorias.");
    }
    EstadoDocumento estado = estadoDeseado == null ? EstadoDocumento.ABIERTO : estadoDeseado;
    if (estado != EstadoDocumento.ABIERTO
        && estado != EstadoDocumento.APROBADO
        && estado != EstadoDocumento.ANULADO) {
      throw new SQLException("El estado seleccionado no es válido.");
    }

    PGobject json = new PGobject();
    json.setType("jsonb");
    json.setValue(construirDetallesJson(detalles));

    Connection c = Conexion.get();
    try {
      c.setAutoCommit(false);
      try (CallableStatement cs = c.prepareCall(SQL_CREAR)) {
        cs.registerOutParameter(1, Types.VARCHAR);
        cs.setString(2, orden.provCodigo());
        cs.setObject(3, json);
        cs.setString(4, usuario(usuario));
        cs.execute();

        String idCompra = cs.getString(1);
        try (PreparedStatement ps = c.prepareStatement(
            "UPDATE compras SET id_bodega = ?, oc_fecha_entrega = ? WHERE id_compra = ?")) {
          ps.setString(1, bodegaCodigo);
          ps.setDate(2, orden.ocFechaEntregaEstimada());
          ps.setString(3, idCompra);
          if (ps.executeUpdate() != 1) {
            throw new SQLException("No se pudo guardar la bodega de la orden.");
          }
        }
        if (estado == EstadoDocumento.APROBADO || estado == EstadoDocumento.ANULADO) {
          String sqlEstado = estado == EstadoDocumento.APROBADO ? SQL_APROBAR : SQL_ANULAR;
          try (CallableStatement csEstado = c.prepareCall(sqlEstado)) {
            csEstado.setString(1, idCompra);
            csEstado.setString(2, usuario(usuario));
            csEstado.execute();
          }
        }
        c.commit();
        return idCompra;
      } catch (SQLException e) {
        revertir(c);
        throw e;
      }
    } finally {
      restaurarAutoCommit(c);
    }
  }

  /** Actualiza la cabecera y el detalle de una orden que todavía está abierta. */
  public void actualizar(String id, OrdenCompra orden, List<DetalleOrdenCompra> detalles, String bodegaCodigo)
      throws SQLException {
    if (id == null || id.trim().isEmpty() || orden == null || bodegaCodigo == null
        || bodegaCodigo.trim().isEmpty() || detalles == null || detalles.isEmpty()) {
      throw new SQLException("La orden, la bodega y sus líneas son obligatorias.");
    }
    for (DetalleOrdenCompra detalle : detalles) {
      if (detalle == null || detalle.prodCodigo() == null || detalle.prodCodigo().trim().isEmpty()
          || detalle.dtocCantidad() == null || detalle.dtocPrecioUnitario() == null) {
        throw new SQLException("Todas las líneas deben tener producto, cantidad y precio.");
      }
      try {
        if (detalle.dtocCantidad().intValueExact() <= 0 || detalle.dtocPrecioUnitario().signum() < 0) {
          throw new SQLException("La cantidad debe ser positiva y el precio no puede ser negativo.");
        }
      } catch (ArithmeticException e) {
        throw new SQLException("La cantidad debe ser un número entero.", e);
      }
    }

    Connection c = Conexion.get();
    try {
      c.setAutoCommit(false);
      try (PreparedStatement ps = c.prepareStatement(
          "UPDATE compras SET id_proveedor = ?, id_bodega = ?, oc_fecha_entrega = ?, "
              + "oc_subtotal = ?, oc_iva = ? "
              + "WHERE id_compra = ? AND estado_oc = ?")) {
        ps.setString(1, orden.provCodigo());
        ps.setString(2, bodegaCodigo);
        ps.setDate(3, orden.ocFechaEntregaEstimada());
        ps.setBigDecimal(4, orden.ocSubtotal());
        ps.setBigDecimal(5, orden.ocIva());
        ps.setString(6, id);
        ps.setString(7, EstadoDocumento.ABIERTO.getCodigo());
        if (ps.executeUpdate() != 1) {
          throw new SQLException("Solo se pueden modificar órdenes de compra abiertas.");
        }
      }

      try (PreparedStatement borrar = c.prepareStatement("DELETE FROM proxoc WHERE id_compra = ?");
          PreparedStatement insertar = c.prepareStatement(
              "INSERT INTO proxoc (id_compra, id_producto, pxo_cantidad, pxo_valor, estado_pxoc) "
                  + "VALUES (?, ?, ?, ?, ?)")) {
        borrar.setString(1, id);
        borrar.executeUpdate();
        if (detalles != null) {
          for (DetalleOrdenCompra detalle : detalles) {
            if (detalle == null) {
              continue;
            }
            insertar.setString(1, id);
            insertar.setString(2, detalle.prodCodigo());
            insertar.setInt(3, detalle.dtocCantidad().intValueExact());
            insertar.setBigDecimal(4, detalle.dtocPrecioUnitario());
            insertar.setString(5, EstadoDocumento.ABIERTO.getCodigo());
            insertar.addBatch();
          }
          insertar.executeBatch();
        }
      }
      c.commit();
    } catch (SQLException e) {
      revertir(c);
      throw e;
    } finally {
      restaurarAutoCommit(c);
    }
  }

  /** Baja lógica de la OC (ABI -> ANU) ejecutada por la base de datos. */
  public void anular(String id, String usuario) throws SQLException {
    Connection c = Conexion.get();
    try {
      c.setAutoCommit(false);
      try (CallableStatement cs = c.prepareCall(SQL_ANULAR)) {
        cs.setString(1, id);
        cs.setString(2, usuario(usuario));
        cs.execute();
        c.commit();
      } catch (SQLException e) {
        revertir(c);
        throw e;
      }
    } finally {
      restaurarAutoCommit(c);
    }
  }

  /** Aprobación de la OC (ABI -> APR) con actualización de stock en la BD. */
  public void aprobar(String id, String usuario) throws SQLException {
    Connection c = Conexion.get();
    try {
      c.setAutoCommit(false);
      try (CallableStatement cs = c.prepareCall(SQL_APROBAR)) {
        cs.setString(1, id);
        cs.setString(2, usuario(usuario));
        cs.execute();
        c.commit();
      } catch (SQLException e) {
        revertir(c);
        throw e;
      }
    } finally {
      restaurarAutoCommit(c);
    }
  }

  // ------------------------------------------------------------------
  // Catálogos para los combos
  // ------------------------------------------------------------------

  public List<String[]> listarProveedores() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_proveedor, prv_nombre FROM proveedores WHERE estado_prv = 'ACT' ORDER BY prv_nombre";
    Connection c = Conexion.get();
    try (PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new String[] { rs.getString("id_proveedor"), rs.getString("prv_nombre") });
      }
    }
    return resultado;
  }

  public List<String[]> listarBodegas() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_bodega, bod_nombre FROM bodegas "
        + "WHERE estado_bod = 'ACT' ORDER BY bod_nombre";
    Connection c = Conexion.get();
    try (PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new String[] { rs.getString("id_bodega"), rs.getString("bod_nombre") });
      }
    }
    return resultado;
  }

  public List<String[]> listarUnidades() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_unidad_medida, um_descripcion FROM unidades_medidas ORDER BY um_descripcion";
    Connection c = Conexion.get();
    try (PreparedStatement ps = c.prepareStatement(sql);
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
    Connection c = Conexion.get();
    try (PreparedStatement ps = c.prepareStatement(sql);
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
    Connection c = Conexion.get();
    try (PreparedStatement ps = c.prepareStatement(sql);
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
    Connection c = Conexion.get();
    try (PreparedStatement ps = c.prepareStatement(sql);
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

  // Alias usados por ComprasController; delegan en los listar* de arriba.
  public List<String[]> proveedores() throws SQLException {
    return listarProveedores();
  }

  public List<String[]> bodegas() throws SQLException {
    return listarBodegas();
  }

  public List<String[]> unidades() throws SQLException {
    return listarUnidades();
  }

  public List<String[]> productos() throws SQLException {
    return listarProductos();
  }

  public List<String[]> departamentos() throws SQLException {
    return listarDepartamentos();
  }

  public List<String[]> empleados() throws SQLException {
    return listarEmpleados();
  }

  // ------------------------------------------------------------------
  // Auxiliares
  // ------------------------------------------------------------------

  private static OrdenCompra mapearCabecera(ResultSet rs) throws SQLException {
    String id = rs.getString("id_compra");
    return new OrdenCompra(
        id,
        id,
        null,
        null,
        rs.getString("id_proveedor"),
        null,
        rs.getTimestamp("oc_fecha_hora"),
        null,
        valor(rs, "oc_subtotal"),
        BigDecimal.ZERO,
        valor(rs, "oc_iva"),
        BigDecimal.ZERO,
        valor(rs, "oc_total"),
        EstadoDocumento.fromCodigo(rs.getString("estado_oc")));
  }

  private static BigDecimal valor(ResultSet rs, String columna) throws SQLException {
    BigDecimal v = rs.getBigDecimal(columna);
    return v == null ? BigDecimal.ZERO : v;
  }

  private static String usuario(String usuario) {
    return (usuario == null || usuario.isBlank()) ? USUARIO_POR_DEFECTO : usuario.trim();
  }

  private static void revertir(Connection c) {
    try {
      c.rollback();
    } catch (SQLException ignored) {
      // se conserva la excepción original del RAISE
    }
  }

  private static void restaurarAutoCommit(Connection c) {
    try {
      c.setAutoCommit(true);
    } catch (SQLException ignored) {
      // la conexión se reutiliza en la próxima llamada
    }
  }

  private static String construirDetallesJson(List<DetalleOrdenCompra> detalles) {
    StringBuilder sb = new StringBuilder("[");
    if (detalles != null) {
      boolean primero = true;
      for (DetalleOrdenCompra d : detalles) {
        if (d == null) {
          continue;
        }
        if (!primero) {
          sb.append(',');
        }
        primero = false;
        int cantidad = d.dtocCantidad() == null ? 0 : d.dtocCantidad().intValue();
        BigDecimal valor = d.dtocPrecioUnitario() == null ? BigDecimal.ZERO : d.dtocPrecioUnitario();
        sb.append("{\"id_producto\":\"").append(escaparJson(d.prodCodigo()))
            .append("\",\"cantidad\":").append(cantidad)
            .append(",\"valor\":").append(valor.toPlainString())
            .append('}');
      }
    }
    return sb.append(']').toString();
  }

  private static String escaparJson(String texto) {
    if (texto == null) {
      return "";
    }
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < texto.length(); i++) {
      char ch = texto.charAt(i);
      switch (ch) {
        case '"':
          sb.append("\\\"");
          break;
        case '\\':
          sb.append("\\\\");
          break;
        case '\n':
          sb.append("\\n");
          break;
        case '\r':
          sb.append("\\r");
          break;
        case '\t':
          sb.append("\\t");
          break;
        default:
          if (ch < 0x20) {
            sb.append(String.format("\\u%04x", (int) ch));
          } else {
            sb.append(ch);
          }
      }
    }
    return sb.toString();
  }
}
