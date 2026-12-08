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
import proyectofinal.Models.DetallePago;
import proyectofinal.Models.Pago;
import proyectofinal.Models.Rubro;
import proyectofinal.Utils.GeneradorIds;
import proyectofinal.config.Conexion;

public class RolPagoRepository {

  public String generarCodigo(String periodo) throws SQLException {
    // periodo: "2026-11" -> ROL202611
    String base = "ROL" + periodo.replace("-", "");
    // ensure uniqueness
    String sql = "SELECT COUNT(*) FROM pagos WHERE id_pago = ?";
    int n = 0;
    String codigo = base;
    try (Connection c = Conexion.get()) {
      while (true) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setString(1, codigo);
          try (ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0)
              break;
          }
        }
        n++;
        codigo = base + "_" + n;
      }
    }
    return codigo;
  }

  public Pago buscarPorId(String id) throws SQLException {
    String sql = "SELECT id_pago, id_asiento, pag_descripcion, pag_fecha_inicio, pag_fecha_fin, estado_pag FROM pagos WHERE id_pago = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Pago(rs.getString("id_pago"), rs.getString("id_asiento"),
              rs.getString("pag_descripcion"), rs.getDate("pag_fecha_inicio"),
              rs.getDate("pag_fecha_fin"), EstadoDocumento.fromCodigo(rs.getString("estado_pag")));
        }
      }
    }
    return null;
  }

  public List<Object[]> listar() throws SQLException {
    List<Object[]> resultado = new ArrayList<>();
    String sql = "SELECT p.id_pago, p.pag_descripcion, p.pag_fecha_inicio, p.pag_fecha_fin, "
        + "COUNT(pe.id_empleado) AS empleados, COALESCE(SUM(pe.emp_valor_neto), 0) AS total_neto, p.estado_pag "
        + "FROM pagos p LEFT JOIN pagxemp pe ON pe.id_pago = p.id_pago "
        + "GROUP BY p.id_pago, p.pag_descripcion, p.pag_fecha_inicio, p.pag_fecha_fin, p.estado_pag "
        + "ORDER BY p.pag_fecha_inicio DESC, p.id_pago DESC";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Object[] {
            rs.getString("id_pago"),
            rs.getString("pag_descripcion"),
            rs.getDate("pag_fecha_inicio"),
            rs.getDate("pag_fecha_fin"),
            rs.getInt("empleados"),
            rs.getBigDecimal("total_neto"),
            rs.getString("estado_pag")
        });
      }
    }
    return resultado;
  }

  public List<String> buscarCodigos(String texto) throws SQLException {
    List<String> resultado = new ArrayList<>();
    String sql = "SELECT id_pago FROM pagos WHERE id_pago ILIKE ? "
        + "OR COALESCE(pag_descripcion, '') ILIKE ? ORDER BY id_pago LIMIT 20";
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
    String sql = "SELECT 1 FROM pagos WHERE id_pago = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  public List<String[]> departamentos() throws SQLException {
    List<String[]> r = new ArrayList<>();
    r.add(new String[] { "", "Todos" });
    String sql = "SELECT id_departamento, dep_descripcion FROM departamentos ORDER BY id_departamento";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next())
        r.add(new String[] { rs.getString("id_departamento"), rs.getString("dep_descripcion") });
    }
    return r;
  }

  public List<Object[]> empleadosActivos(String idDepartamento) throws SQLException {
    List<Object[]> r = new ArrayList<>();
    StringBuilder sb = new StringBuilder(
        "SELECT e.id_empleado, e.emp_cedula, e.emp_apellido1, e.emp_nombre1, e.emp_sueldo, e.id_departamento, d.dep_descripcion, rl.rol_descripcion "
            +
            "FROM empleados e JOIN departamentos d ON d.id_departamento = e.id_departamento JOIN roles rl ON rl.id_rol = e.id_rol "
            +
            "WHERE e.estado_emp = 'ACT'");
    if (idDepartamento != null && !idDepartamento.isEmpty())
      sb.append(" AND e.id_departamento = ?");
    sb.append(" ORDER BY e.id_empleado");
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sb.toString())) {
      if (idDepartamento != null && !idDepartamento.isEmpty())
        ps.setString(1, idDepartamento);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          r.add(new Object[] { rs.getString("id_empleado"), rs.getString("emp_cedula"),
              rs.getString("emp_apellido1") + " " + rs.getString("emp_nombre1"),
              rs.getBigDecimal("emp_sueldo"), rs.getString("id_departamento"),
              rs.getString("dep_descripcion"), rs.getString("rol_descripcion") });
        }
      }
    }
    return r;
  }

  public List<Rubro> catalogoBonos() throws SQLException {
    List<Rubro> r = new ArrayList<>();
    String sql = "SELECT id_bonificacion, bon_descripcion, bon_tipo_calculo, bon_valor, id_cuenta FROM bonificaciones WHERE estado_bon = 'ACT' ORDER BY id_bonificacion";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next())
        r.add(new Rubro(rs.getString("id_bonificacion"), rs.getString("bon_descripcion"),
            rs.getString("bon_tipo_calculo"), rs.getBigDecimal("bon_valor"), rs.getString("id_cuenta")));
    }
    return r;
  }

  public List<Rubro> catalogoDescuentos() throws SQLException {
    List<Rubro> r = new ArrayList<>();
    String sql = "SELECT id_descuento, des_descripcion, des_tipo_calculo, des_valor, id_cuenta FROM descuentos WHERE estado_des = 'ACT' ORDER BY id_descuento";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next())
        r.add(new Rubro(rs.getString("id_descuento"), rs.getString("des_descripcion"),
            rs.getString("des_tipo_calculo"), rs.getBigDecimal("des_valor"), rs.getString("id_cuenta")));
    }
    return r;
  }

  public List<Object[]> listarDetalle(String idPago) throws SQLException {
    List<Object[]> r = new ArrayList<>();
    String sql = "SELECT e.id_empleado, e.emp_cedula, e.emp_apellido1, e.emp_nombre1, p.emp_sueldo, p.emp_bonificaciones, p.emp_descuentos, p.emp_valor_neto, e.id_departamento, d.dep_descripcion, rl.rol_descripcion "
        +
        "FROM pagxemp p JOIN empleados e ON e.id_empleado = p.id_empleado JOIN departamentos d ON d.id_departamento = e.id_departamento JOIN roles rl ON rl.id_rol = e.id_rol "
        +
        "WHERE p.id_pago = ? ORDER BY e.id_empleado";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, idPago);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          r.add(new Object[] { rs.getString("id_empleado"), rs.getString("emp_cedula"),
              rs.getString("emp_apellido1") + " " + rs.getString("emp_nombre1"),
              rs.getBigDecimal("emp_sueldo"), rs.getBigDecimal("emp_bonificaciones"),
              rs.getBigDecimal("emp_descuentos"), rs.getBigDecimal("emp_valor_neto"),
              rs.getString("dep_descripcion"), rs.getString("rol_descripcion") });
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

  public void guardar(Pago p, List<DetallePago> detalles) throws SQLException {
    Connection c = Conexion.get();
    boolean prev = c.getAutoCommit();
    c.setAutoCommit(false);
    try {
      if (existe(p.id())) {
        String sql = "UPDATE pagos SET pag_descripcion = ?, pag_fecha_inicio = ?, pag_fecha_fin = ?, estado_pag = ? WHERE id_pago = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setString(1, p.descripcion());
          ps.setDate(2, p.fechaInicio());
          ps.setDate(3, p.fechaFin());
          ps.setString(4, p.estado().getCodigo());
          ps.setString(5, p.id());
          ps.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM pagxemp WHERE id_pago = ?")) {
          ps.setString(1, p.id());
          ps.executeUpdate();
        }
      } else {
        String sql = "INSERT INTO pagos (id_pago, id_asiento, pag_descripcion, pag_fecha_inicio, pag_fecha_fin, estado_pag) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
          ps.setString(1, p.id());
          ps.setString(2, p.idAsiento());
          ps.setString(3, p.descripcion());
          ps.setDate(4, p.fechaInicio());
          ps.setDate(5, p.fechaFin());
          ps.setString(6, p.estado().getCodigo());
          ps.executeUpdate();
        }
      }
      String sqlD = "INSERT INTO pagxemp (id_pago, id_empleado, emp_sueldo, emp_bonificaciones, emp_descuentos, emp_valor_neto, estado_pxe) VALUES (?,?,?,?,?,?,?)";
      try (PreparedStatement ps = c.prepareStatement(sqlD)) {
        for (DetallePago d : detalles) {
          ps.setString(1, d.idPago());
          ps.setString(2, d.idEmpleado());
          ps.setBigDecimal(3, d.sueldo());
          ps.setBigDecimal(4, d.bonificaciones());
          ps.setBigDecimal(5, d.descuentos());
          ps.setBigDecimal(6, d.valorNeto());
          ps.setString(7, d.estado().getCodigo());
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
    String sql = "UPDATE pagos SET estado_pag = ? WHERE id_pago = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement("UPDATE pagxemp SET estado_pxe = ? WHERE id_pago = ?")) {
      ps.setString(1, estado == EstadoDocumento.ANULADO
          ? EstadoGeneral.INACTIVO.getCodigo()
          : EstadoGeneral.ACTIVO.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
  }

  public void aprobar(String id) throws SQLException {
    Connection c = Conexion.get();
    boolean prev = c.getAutoCommit();
    c.setAutoCommit(false);
    try {
      // calcular totales
      List<Object[]> det = listarDetalle(id);
      BigDecimal totalIngresos = BigDecimal.ZERO;
      BigDecimal totalIESS = BigDecimal.ZERO;
      BigDecimal totalDesc = BigDecimal.ZERO;
      for (Object[] d : det) {
        BigDecimal sueldo = (BigDecimal) d[3];
        BigDecimal bonos = (BigDecimal) d[4];
        BigDecimal desc = (BigDecimal) d[5];
        BigDecimal neto = (BigDecimal) d[6];
        totalIngresos = totalIngresos.add(sueldo).add(bonos);
        totalDesc = totalDesc.add(desc);
        // IESS = descuentos que incluyen IESS; aproximamos: total descuentos incluye
        // IESS + otros
        totalIESS = totalIESS.add(desc);
      }
      BigDecimal totalLiquido = totalIngresos.subtract(totalDesc);

      // generar asiento
      String idAsiento = generarCodigoAsiento(c);
      String usuario = null;
      try (
          PreparedStatement ps = c
              .prepareStatement("SELECT id_usuario FROM usuarios WHERE estado_usr='ACT' ORDER BY id_usuario LIMIT 1");
          ResultSet rs = ps.executeQuery()) {
        if (rs.next())
          usuario = rs.getString(1);
      }
      if (usuario == null)
        usuario = "";
      String sqlA = "INSERT INTO asientos (id_asiento, id_usuario, asi_descripcion, asi_fechahora, asi_total_debe, asi_total_haber, estado_asi) VALUES (?,?,?,?,?,?,?)";
      try (PreparedStatement ps = c.prepareStatement(sqlA)) {
        ps.setString(1, idAsiento);
        ps.setString(2, usuario);
        ps.setString(3, "Rol de Pagos " + id);
        ps.setTimestamp(4, new java.sql.Timestamp(System.currentTimeMillis()));
        ps.setBigDecimal(5, totalIngresos);
        ps.setBigDecimal(6, totalIngresos);
        ps.setString(7, EstadoDocumento.MAYORIZADO.getCodigo());
        ps.executeUpdate();
      }
      // lineas ctaxasi: Debe Gasto Sueldos; Haber IESS por Pagar; Haber Sueldos por
      // Pagar
      int linea = 1;
      String sqlC = "INSERT INTO ctaxasi (id_asiento, cxa_linea, id_cuenta, cxa_debe, cxa_haber, estado_cxa) VALUES (?,?,?,?,?,?)";
      try (PreparedStatement ps = c.prepareStatement(sqlC)) {
        // Debe
        ps.setString(1, idAsiento);
        ps.setInt(2, linea++);
        ps.setString(3, "5.02.01");
        ps.setBigDecimal(4, totalIngresos);
        ps.setBigDecimal(5, BigDecimal.ZERO);
        ps.setString(6, EstadoGeneral.ACTIVO.getCodigo());
        ps.addBatch();
        // Haber IESS
        ps.setString(1, idAsiento);
        ps.setInt(2, linea++);
        ps.setString(3, "2.01.07.02");
        ps.setBigDecimal(4, BigDecimal.ZERO);
        ps.setBigDecimal(5, totalIESS);
        ps.setString(6, EstadoGeneral.ACTIVO.getCodigo());
        ps.addBatch();
        // Haber Sueldos por Pagar (liquido)
        ps.setString(1, idAsiento);
        ps.setInt(2, linea++);
        ps.setString(3, "2.01.07.03");
        ps.setBigDecimal(4, BigDecimal.ZERO);
        ps.setBigDecimal(5, totalLiquido);
        ps.setString(6, EstadoGeneral.ACTIVO.getCodigo());
        ps.addBatch();
        ps.executeBatch();
      }

      try (PreparedStatement ps = c
          .prepareStatement("UPDATE pagos SET estado_pag = ?, id_asiento = ? WHERE id_pago = ?")) {
        ps.setString(1, EstadoDocumento.CERRADO.getCodigo());
        ps.setString(2, idAsiento);
        ps.setString(3, id);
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

  private String generarCodigoAsiento(Connection c) throws SQLException {
    String sql = "SELECT COALESCE(MAX(id_asiento), 'ASI000000') FROM asientos";
    try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
      String max = "ASI000000";
      if (rs.next())
        max = rs.getString(1);
      return GeneradorIds.siguienteDesdeMaximo(max, "ASI", 5);
    }
  }
}
