package proyectofinal.Repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Models.Ciudad;
import proyectofinal.config.Conexion;

public class CiudadRepository {

  public List<Ciudad> listar() throws SQLException {
    String sql = """
        SELECT id_ciudad, ciu_descripcion
        FROM ciudades
        ORDER BY id_ciudad""";
    List<Ciudad> resultado = new ArrayList<>();
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Ciudad(
            rs.getString("id_ciudad"),
            rs.getString("ciu_descripcion")));
      }
    }
    return resultado;
  }

  public Ciudad buscarPorId(String id) throws SQLException {
    String sql = """
        SELECT id_ciudad, ciu_descripcion
        FROM ciudades
        WHERE id_ciudad = ?""";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Ciudad(
              rs.getString("id_ciudad"),
              rs.getString("ciu_descripcion"));
        }
      }
    }
    return null;
  }

  public void insertar(Ciudad ciudad) throws SQLException {
    String sql = """
        INSERT INTO ciudades (id_ciudad, ciu_descripcion)
        VALUES (?, ?)""";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, ciudad.getId());
      ps.setString(2, ciudad.getDescripcion());
      ps.executeUpdate();
    }
  }

  public void actualizar(Ciudad ciudad) throws SQLException {
    String sql = """
        UPDATE ciudades
        SET ciu_descripcion = ?
        WHERE id_ciudad = ?""";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, ciudad.getDescripcion());
      ps.setString(2, ciudad.getId());
      ps.executeUpdate();
    }
  }

  public void eliminar(String id) throws SQLException {
    String sql = "DELETE FROM ciudades WHERE id_ciudad = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      ps.executeUpdate();
    }
  }
}
