package proyectofinal.Repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Models.Ciudad;
import proyectofinal.config.Conexion;

public class CiudadesRepository {

  public List<Ciudad> listar() throws SQLException {
    List<Ciudad> resultado = new ArrayList<>();
    String sql = "SELECT id_ciudad, ciu_descripcion, estado_ciu FROM ciudades ORDER BY ciu_descripcion";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Ciudad(
            rs.getString("id_ciudad"),
            rs.getString("ciu_descripcion"),
            rs.getString("estado_ciu")));
      }
    }
    return resultado;
  }

  public Ciudad buscarPorId(String id) throws SQLException {
    String sql = "SELECT id_ciudad, ciu_descripcion, estado_ciu FROM ciudades WHERE id_ciudad = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Ciudad(
              rs.getString("id_ciudad"),
              rs.getString("ciu_descripcion"),
              rs.getString("estado_ciu"));
        }
      }
    }
    return null;
  }

  public void insertar(Ciudad c) throws SQLException {
    String sql = "INSERT INTO ciudades (id_ciudad, ciu_descripcion, estado_ciu) VALUES (?,?,?)";
    try (Connection conn = Conexion.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, c.id());
      ps.setString(2, c.descripcion());
      ps.setString(3, c.estado());
      ps.executeUpdate();
    }
  }

  public void actualizar(Ciudad c) throws SQLException {
    String sql = "UPDATE ciudades SET ciu_descripcion=?, estado_ciu=? WHERE id_ciudad=?";
    try (Connection conn = Conexion.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, c.descripcion());
      ps.setString(2, c.estado());
      ps.setString(3, c.id());
      ps.executeUpdate();
    }
  }

  public void cambiarEstado(String id, String estado) throws SQLException {
    String sql = "UPDATE ciudades SET estado_ciu = ? WHERE id_ciudad = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, estado);
      ps.setString(2, id);
      ps.executeUpdate();
    }
  }

  public List<String[]> listarActivas() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_ciudad, ciu_descripcion FROM ciudades WHERE estado_ciu='ACT' ORDER BY ciu_descripcion";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new String[] { rs.getString("id_ciudad"), rs.getString("ciu_descripcion") });
      }
    }
    return resultado;
  }

  public boolean existeId(String id) throws SQLException {
    String sql = "SELECT 1 FROM ciudades WHERE id_ciudad = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }
}
