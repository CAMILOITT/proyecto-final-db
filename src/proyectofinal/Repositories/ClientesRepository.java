package proyectofinal.Repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Cliente;
import proyectofinal.config.Conexion;

public class ClientesRepository {

  public List<Cliente> listar() throws SQLException {
    List<Cliente> resultado = new ArrayList<>();
    String sql = "SELECT id_cliente, id_ciudad, cli_nombre, cli_ruc_ced, cli_telefono, cli_celular, cli_mail, cli_direccion, estado_cli FROM clientes ORDER BY id_cliente";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Cliente(
            rs.getString("id_cliente"), rs.getString("id_ciudad"), rs.getString("cli_nombre"),
            rs.getString("cli_ruc_ced"), rs.getString("cli_telefono"), rs.getString("cli_celular"),
            rs.getString("cli_mail"), rs.getString("cli_direccion"),
            EstadoGeneral.fromCodigo(rs.getString("estado_cli"))));
      }
    }
    return resultado;
  }

  public String generarCodigo() throws SQLException {
    String sql = "SELECT COALESCE(MAX(id_cliente),'CLI0000') FROM clientes";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      String max = "CLI0000";
      if (rs.next())
        max = rs.getString(1);
      int n = Integer.parseInt(max.substring(3)) + 1;
      return String.format("CLI%04d", n);
    }
  }

  public Cliente buscarPorId(String id) throws SQLException {
    String sql = "SELECT id_cliente, id_ciudad, cli_nombre, cli_ruc_ced, cli_telefono, cli_celular, cli_mail, cli_direccion, estado_cli FROM clientes WHERE id_cliente = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Cliente(
              rs.getString("id_cliente"), rs.getString("id_ciudad"), rs.getString("cli_nombre"),
              rs.getString("cli_ruc_ced"), rs.getString("cli_telefono"), rs.getString("cli_celular"),
              rs.getString("cli_mail"), rs.getString("cli_direccion"),
              EstadoGeneral.fromCodigo(rs.getString("estado_cli")));
        }
      }
    }
    return null;
  }

  public void insertar(Cliente c) throws SQLException {
    String sql = "INSERT INTO clientes (id_cliente, id_ciudad, cli_nombre, cli_ruc_ced, cli_telefono, cli_celular, cli_mail, cli_direccion, estado_cli) VALUES (?,?,?,?,?,?,?,?,?)";
    try (Connection conn = Conexion.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, c.id());
      ps.setString(2, c.idCiudad());
      ps.setString(3, c.nombre());
      ps.setString(4, c.ruc());
      ps.setString(5, c.telefono());
      ps.setString(6, c.celular());
      ps.setString(7, c.mail());
      ps.setString(8, c.direccion());
      ps.setString(9, c.estado().getCodigo());
      ps.executeUpdate();
    }
  }

  public void actualizar(Cliente c) throws SQLException {
    String sql = "UPDATE clientes SET id_ciudad=?, cli_nombre=?, cli_ruc_ced=?, cli_telefono=?, cli_celular=?, cli_mail=?, cli_direccion=?, estado_cli=? WHERE id_cliente=?";
    try (Connection conn = Conexion.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, c.idCiudad());
      ps.setString(2, c.nombre());
      ps.setString(3, c.ruc());
      ps.setString(4, c.telefono());
      ps.setString(5, c.celular());
      ps.setString(6, c.mail());
      ps.setString(7, c.direccion());
      ps.setString(8, c.estado().getCodigo());
      ps.setString(9, c.id());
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
    String sql = "UPDATE clientes SET estado_cli = ? WHERE id_cliente = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
  }
}