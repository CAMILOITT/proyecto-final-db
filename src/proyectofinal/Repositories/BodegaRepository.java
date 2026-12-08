package proyectofinal.Repositories;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Bodega;
import proyectofinal.Utils.GeneradorIds;
import proyectofinal.config.Conexion;

public class BodegaRepository {

  public List<Bodega> listar() throws SQLException {
    String sql = """
        SELECT id_bodega, bod_nombre, bod_direccion, estado_bod
        FROM bodegas
        ORDER BY id_bodega""";
    List<Bodega> resultado = new ArrayList<>();
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Bodega(
            rs.getString("id_bodega"),
            rs.getString("bod_nombre"),
            rs.getString("bod_direccion"),
            EstadoGeneral.fromCodigo(rs.getString("estado_bod"))));
      }
    }
    return resultado;
  }

  public Bodega buscarPorId(String id) throws SQLException {
    String sql = """
        SELECT id_bodega, bod_nombre, bod_direccion, estado_bod
        FROM bodegas
        WHERE id_bodega = ?""";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Bodega(
              rs.getString("id_bodega"),
              rs.getString("bod_nombre"),
              rs.getString("bod_direccion"),
              EstadoGeneral.fromCodigo(rs.getString("estado_bod")));
        }
      }
    }
    return null;
  }

  public String generarCodigo() throws SQLException {
    String sql = "SELECT COALESCE(MAX(id_bodega),'BOD000000') FROM bodegas";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      String max = "BOD000000";
      if (rs.next()) {
        max = rs.getString(1);
      }
      return GeneradorIds.siguienteDesdeMaximo(max, "BOD", 6);
    }
  }

  public void insertar(Bodega b) throws SQLException {
    String sql = """
        INSERT INTO bodegas (id_bodega, bod_nombre, bod_direccion, estado_bod)
        VALUES (?, ?, ?, ?)""";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, b.getId());
      ps.setString(2, b.getNombre());
      ps.setString(3, b.getDireccion());
      ps.setString(4, b.getEstado().getCodigo());
      ps.executeUpdate();
    }
  }

  public void actualizar(Bodega b) throws SQLException {
    String sql = """
        UPDATE bodegas
        SET bod_nombre = ?, bod_direccion = ?, estado_bod = ?
        WHERE id_bodega = ?""";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, b.getNombre());
      ps.setString(2, b.getDireccion());
      ps.setString(3, b.getEstado().getCodigo());
      ps.setString(4, b.getId());
      ps.executeUpdate();
    }
  }

  public void cambiarEstado(String id, EstadoGeneral estado) throws SQLException {
    String sql = "UPDATE bodegas SET estado_bod = ? WHERE id_bodega = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
  }

  public List<Object[]> listarRecepciones(String texto) throws SQLException {
    String sql = """
        SELECT r.id_recibo, r.id_compra, p.prv_nombre, r.rec_fechahora,
               r.rec_num_produc, r.estado_rec
        FROM recepciones r
        JOIN compras c ON c.id_compra = r.id_compra
        JOIN proveedores p ON p.id_proveedor = c.id_proveedor
        WHERE ? = '' OR r.id_recibo ILIKE ? OR r.id_compra ILIKE ? OR p.prv_nombre ILIKE ?
        ORDER BY r.rec_fechahora DESC, r.id_recibo DESC""";
    String patron = "%" + (texto == null ? "" : texto.trim()) + "%";
    List<Object[]> filas = new ArrayList<>();
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, texto == null ? "" : texto.trim());
      ps.setString(2, patron);
      ps.setString(3, patron);
      ps.setString(4, patron);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          filas.add(new Object[] { rs.getString(1), rs.getString(2), rs.getString(3),
              rs.getTimestamp(4), rs.getInt(5), rs.getString(6) });
        }
      }
    }
    return filas;
  }

  public Object[] cabeceraRecepcion(String id) throws SQLException {
    String sql = """
        SELECT r.id_recibo, r.id_compra, p.prv_nombre, p.prv_ruc_ced,
               COALESCE(b.bod_nombre, 'Sin bodega asignada'), r.rec_fechahora,
               r.estado_rec, COALESCE(r.rec_descripcion, '')
        FROM recepciones r
        JOIN compras c ON c.id_compra = r.id_compra
        JOIN proveedores p ON p.id_proveedor = c.id_proveedor
        LEFT JOIN bodegas b ON b.id_bodega = c.id_bodega
        WHERE r.id_recibo = ?""";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Object[] { rs.getString(1), rs.getString(2), rs.getString(3),
              rs.getString(4), rs.getString(5), rs.getTimestamp(6), rs.getString(7), rs.getString(8) };
        }
      }
    }
    return null;
  }

  public List<Object[]> detalleRecepcion(String id) throws SQLException {
    String sql = """
        SELECT d.id_producto, p.pro_descripcion, d.pxr_cantidad,
               d.pxr_qty_recibida, d.estado_pxr,
               COALESCE(u.um_descripcion, p.pro_um_compra)
        FROM proxrec d
        JOIN productos p ON p.id_producto = d.id_producto
        LEFT JOIN unidades_medidas u ON u.id_unidad_medida = p.pro_um_compra
        WHERE d.id_recibo = ?
        ORDER BY d.id_producto""";
    List<Object[]> filas = new ArrayList<>();
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          filas.add(new Object[] { rs.getString(1), rs.getString(2), rs.getInt(3),
              rs.getInt(4), rs.getString(5), rs.getString(6) });
        }
      }
    }
    return filas;
  }

  public void guardarAvanceRecepcion(String id, String jsonCantidades, String motivo) throws SQLException {
    try (Connection c = Conexion.get();
        CallableStatement cs = c.prepareCall(
            "CALL public.sp_guardar_avance_recepcion(?, CAST(? AS jsonb), ?)")) {
      cs.setString(1, id);
      cs.setString(2, jsonCantidades);
      cs.setString(3, motivo);
      cs.execute();
    }
  }

  public void confirmarRecepcion(String id, String jsonCantidades, String motivo) throws SQLException {
    try (Connection c = Conexion.get();
        CallableStatement cs = c.prepareCall(
            "CALL public.sp_confirmar_recepcion(?, CAST(? AS jsonb), ?)")) {
      cs.setString(1, id);
      cs.setString(2, jsonCantidades);
      cs.setString(3, motivo);
      cs.execute();
    }
  }

  public void cancelarRecepcion(String id, String motivo) throws SQLException {
    try (Connection c = Conexion.get();
        CallableStatement cs = c.prepareCall("CALL public.sp_cancelar_recepcion(?, ?)")) {
      cs.setString(1, id);
      cs.setString(2, motivo);
      cs.execute();
    }
  }

  public List<Object[]> listarEntregas(String texto) throws SQLException {
    String sql = """
        SELECT e.id_entrega, e.id_factura, c.cli_nombre, e.ent_fechahora,
               e.ent_num_produc, e.estado_ent
        FROM entregas e
        JOIN facturas f ON f.id_factura = e.id_factura
        JOIN clientes c ON c.id_cliente = f.id_cliente
        WHERE ? = '' OR e.id_entrega ILIKE ? OR e.id_factura ILIKE ? OR c.cli_nombre ILIKE ?
        ORDER BY e.ent_fechahora DESC, e.id_entrega DESC""";
    String patron = "%" + (texto == null ? "" : texto.trim()) + "%";
    List<Object[]> filas = new ArrayList<>();
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, texto == null ? "" : texto.trim());
      ps.setString(2, patron);
      ps.setString(3, patron);
      ps.setString(4, patron);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          filas.add(new Object[] { rs.getString(1), rs.getString(2), rs.getString(3),
              rs.getTimestamp(4), rs.getInt(5), rs.getString(6) });
        }
      }
    }
    return filas;
  }

  public Object[] cabeceraEntrega(String id) throws SQLException {
    String sql = """
        SELECT e.id_entrega, e.id_factura, c.cli_nombre, c.cli_ruc_ced,
               e.ent_fechahora, e.estado_ent, COALESCE(e.ent_descripcion, '')
        FROM entregas e
        JOIN facturas f ON f.id_factura = e.id_factura
        JOIN clientes c ON c.id_cliente = f.id_cliente
        WHERE e.id_entrega = ?""";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Object[] { rs.getString(1), rs.getString(2), rs.getString(3),
              rs.getString(4), rs.getTimestamp(5), rs.getString(6), rs.getString(7) };
        }
      }
    }
    return null;
  }

  public List<Object[]> detalleEntrega(String id) throws SQLException {
    String sql = """
        SELECT d.id_producto, p.pro_descripcion, d.pxe_cantidad,
               d.pxe_qty_entregada, d.estado_pxe,
               COALESCE(u.um_descripcion, p.pro_um_venta)
        FROM proxent d
        JOIN productos p ON p.id_producto = d.id_producto
        LEFT JOIN unidades_medidas u ON u.id_unidad_medida = p.pro_um_venta
        WHERE d.id_entrega = ?
        ORDER BY d.id_producto""";
    List<Object[]> filas = new ArrayList<>();
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          filas.add(new Object[] { rs.getString(1), rs.getString(2), rs.getInt(3),
              rs.getInt(4), rs.getString(5), rs.getString(6) });
        }
      }
    }
    return filas;
  }

  public void guardarAvanceEntrega(String id, String jsonCantidades, String motivo) throws SQLException {
    try (Connection c = Conexion.get();
        CallableStatement cs = c.prepareCall(
            "CALL public.sp_guardar_avance_entrega(?, CAST(? AS jsonb), ?)")) {
      cs.setString(1, id);
      cs.setString(2, jsonCantidades);
      cs.setString(3, motivo);
      cs.execute();
    }
  }

  public void confirmarEntrega(String id, String jsonCantidades, String motivo) throws SQLException {
    try (Connection c = Conexion.get();
        CallableStatement cs = c.prepareCall(
            "CALL public.sp_confirmar_entrega(?, CAST(? AS jsonb), ?)")) {
      cs.setString(1, id);
      cs.setString(2, jsonCantidades);
      cs.setString(3, motivo);
      cs.execute();
    }
  }

  public void cancelarEntrega(String id, String motivo) throws SQLException {
    try (Connection c = Conexion.get();
        CallableStatement cs = c.prepareCall("CALL public.sp_cancelar_entrega(?, ?)")) {
      cs.setString(1, id);
      cs.setString(2, motivo);
      cs.execute();
    }
  }
}
