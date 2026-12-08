package proyectofinal.Repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Producto;
import proyectofinal.Utils.GeneradorIds;
import proyectofinal.config.Conexion;

public class ProductosRepository {

  public List<Producto> listar() throws SQLException {
    List<Producto> resultado = new ArrayList<>();
    String sql = "SELECT id_producto, pro_nombre, pro_descripcion, pro_um_compra, pro_um_venta, pro_valor_compra, pro_precio_venta, pro_grava_iva, pro_saldo_inicial, pro_qty_ingresos, pro_qty_egresos, pro_qty_ajustes, pro_saldo_final, estado_prod FROM productos ORDER BY id_producto";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Producto(
            rs.getString("id_producto"), rs.getString("pro_nombre"), rs.getString("pro_descripcion"),
            rs.getString("pro_um_compra"), rs.getString("pro_um_venta"),
            rs.getBigDecimal("pro_valor_compra"), rs.getBigDecimal("pro_precio_venta"),
            rs.getBoolean("pro_grava_iva"), rs.getInt("pro_saldo_inicial"),
            rs.getInt("pro_qty_ingresos"), rs.getInt("pro_qty_egresos"),
            rs.getInt("pro_qty_ajustes"), rs.getInt("pro_saldo_final"),
            EstadoGeneral.fromCodigo(rs.getString("estado_prod"))));
      }
    }
    return resultado;
  }

  public String generarCodigo() throws SQLException {
    String sql = "SELECT COALESCE(MAX(id_producto),'PROD0000') FROM productos";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      String max = "PROD0000";
      if (rs.next())
        max = rs.getString(1);
    return GeneradorIds.siguienteDesdeMaximo(max, "PROD", 4);
    }
  }

  public Producto buscarPorId(String id) throws SQLException {
    String sql = "SELECT id_producto, pro_nombre, pro_descripcion, pro_um_compra, pro_um_venta, pro_valor_compra, pro_precio_venta, pro_grava_iva, pro_saldo_inicial, pro_qty_ingresos, pro_qty_egresos, pro_qty_ajustes, pro_saldo_final, estado_prod FROM productos WHERE id_producto = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Producto(
              rs.getString("id_producto"), rs.getString("pro_nombre"), rs.getString("pro_descripcion"),
              rs.getString("pro_um_compra"), rs.getString("pro_um_venta"),
              rs.getBigDecimal("pro_valor_compra"), rs.getBigDecimal("pro_precio_venta"),
              rs.getBoolean("pro_grava_iva"), rs.getInt("pro_saldo_inicial"),
              rs.getInt("pro_qty_ingresos"), rs.getInt("pro_qty_egresos"),
              rs.getInt("pro_qty_ajustes"), rs.getInt("pro_saldo_final"),
              EstadoGeneral.fromCodigo(rs.getString("estado_prod")));
        }
      }
    }
    return null;
  }

  public void insertar(Producto p) throws SQLException {
    String sql = "INSERT INTO productos (id_producto, pro_nombre, pro_descripcion, pro_um_compra, pro_um_venta, pro_valor_compra, pro_precio_venta, pro_grava_iva, pro_saldo_inicial, pro_saldo_final, estado_prod) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, p.id());
      ps.setString(2, p.nombre());
      ps.setString(3, p.descripcion());
      ps.setString(4, p.umCompra());
      ps.setString(5, p.umVenta());
      ps.setBigDecimal(6, p.valorCompra());
      ps.setBigDecimal(7, p.precioVenta());
      ps.setBoolean(8, p.gravaIva());
      ps.setInt(9, p.saldoInicial());
      ps.setInt(10, p.saldoFinal());
      ps.setString(11, p.estado().getCodigo());
      ps.executeUpdate();
    }
  }

  public void actualizar(Producto p) throws SQLException {
    String sql = "UPDATE productos SET pro_nombre=?, pro_descripcion=?, pro_um_compra=?, pro_um_venta=?, pro_valor_compra=?, pro_precio_venta=?, pro_grava_iva=?, estado_prod=? WHERE id_producto=?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, p.nombre());
      ps.setString(2, p.descripcion());
      ps.setString(3, p.umCompra());
      ps.setString(4, p.umVenta());
      ps.setBigDecimal(5, p.valorCompra());
      ps.setBigDecimal(6, p.precioVenta());
      ps.setBoolean(7, p.gravaIva());
      ps.setString(8, p.estado().getCodigo());
      ps.setString(9, p.id());
      ps.executeUpdate();
    }
  }

  public void cambiarEstado(String id, EstadoGeneral estado) throws SQLException {
    String sql = "UPDATE productos SET estado_prod = ? WHERE id_producto = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
  }
}