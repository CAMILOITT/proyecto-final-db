package proyectofinal.Repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Proveedor;
import proyectofinal.config.Conexion;

public class ProveedoresRepository {

  public List<Proveedor> listar() throws SQLException {
    List<Proveedor> resultado = new ArrayList<>();
    String sql = "SELECT id_proveedor, id_ciudad, prv_nombre, prv_ruc_ced, prv_telefono, prv_celular, prv_mail, prv_direccion, estado_prv FROM proveedores ORDER BY id_proveedor";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Proveedor(
            rs.getString("id_proveedor"),
            rs.getString("id_ciudad"),
            rs.getString("prv_nombre"),
            rs.getString("prv_ruc_ced"),
            rs.getString("prv_telefono"),
            rs.getString("prv_celular"),
            rs.getString("prv_mail"),
            rs.getString("prv_direccion"),
            EstadoGeneral.fromCodigo(rs.getString("estado_prv"))));
      }
    }
    return resultado;
  }

  public String generarCodigo() throws SQLException {
    String sql = "SELECT COALESCE(MAX(id_proveedor),'PROV0000') FROM proveedores";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      String max = "PROV0000";
      if (rs.next())
        max = rs.getString(1);
      int n = Integer.parseInt(max.substring(4)) + 1;
      return String.format("PROV%04d", n);
    }
  }

  public Proveedor buscarPorId(String id) throws SQLException {
    String sql = "SELECT id_proveedor, id_ciudad, prv_nombre, prv_ruc_ced, prv_telefono, prv_celular, prv_mail, prv_direccion, estado_prv FROM proveedores WHERE id_proveedor = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Proveedor(
              rs.getString("id_proveedor"),
              rs.getString("id_ciudad"),
              rs.getString("prv_nombre"),
              rs.getString("prv_ruc_ced"),
              rs.getString("prv_telefono"),
              rs.getString("prv_celular"),
              rs.getString("prv_mail"),
              rs.getString("prv_direccion"),
              EstadoGeneral.fromCodigo(rs.getString("estado_prv")));
        }
      }
    }
    return null;
  }

  public void insertar(Proveedor p) throws SQLException {
    String sql = "INSERT INTO proveedores (id_proveedor, id_ciudad, prv_nombre, prv_ruc_ced, prv_telefono, prv_celular, prv_mail, prv_direccion, estado_prv) VALUES (?,?,?,?,?,?,?,?,?)";
    try (Connection conn = Conexion.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, p.id());
      ps.setString(2, p.ciudad());
      ps.setString(3, p.nombre());
      ps.setString(4, p.ruc());
      ps.setString(5, p.telefono());
      ps.setString(6, p.celular());
      ps.setString(7, p.mail());
      ps.setString(8, p.direccion());
      ps.setString(9, p.estado().getCodigo());
      ps.executeUpdate();
    }
  }

  public void actualizar(Proveedor p) throws SQLException {
    String sql = "UPDATE proveedores SET id_ciudad=?, prv_nombre=?, prv_ruc_ced=?, prv_telefono=?, prv_celular=?, prv_mail=?, prv_direccion=?, estado_prv=? WHERE id_proveedor=?";
    try (Connection conn = Conexion.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, p.ciudad());
      ps.setString(2, p.nombre());
      ps.setString(3, p.ruc());
      ps.setString(4, p.telefono());
      ps.setString(5, p.celular());
      ps.setString(6, p.mail());
      ps.setString(7, p.direccion());
      ps.setString(8, p.estado().getCodigo());
      ps.setString(9, p.id());
      ps.executeUpdate();
    }
  }

  public List<String[]> ciudades() throws SQLException {
    List<String[]> r = new ArrayList<>();
    String sql = "SELECT id_ciudad, ciu_descripcion FROM ciudades ORDER BY ciu_descripcion";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next())
        r.add(new String[] { rs.getString("id_ciudad"), rs.getString("ciu_descripcion") });
    }
    return r;
  }

  public void cambiarEstado(String id, EstadoGeneral estado) throws SQLException {
    String sql = "UPDATE proveedores SET estado_prv = ? WHERE id_proveedor = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
  }
}