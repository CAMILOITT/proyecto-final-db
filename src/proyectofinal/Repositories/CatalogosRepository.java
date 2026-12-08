package proyectofinal.Repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.config.Conexion;

public class CatalogosRepository {

  private final EmpleadosRepository empleadosRepository = new EmpleadosRepository();
  private final CuentasRepository cuentasRepository = new CuentasRepository();
  private final OrdenesCompraRepository ordenesCompraRepository = new OrdenesCompraRepository();

  public List<String[]> ciudades() throws SQLException {
    List<String[]> resultado = new ArrayList<>();
    String sql = "SELECT id_ciudad, ciu_descripcion FROM ciudades ORDER BY ciu_descripcion";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new String[] { rs.getString("id_ciudad"), rs.getString("ciu_descripcion") });
      }
    }
    return resultado;
  }

  public List<String[]> departamentos() throws SQLException {
    return empleadosRepository.departamentos();
  }

  public List<String[]> roles() throws SQLException {
    return empleadosRepository.roles();
  }

  public List<String[]> unidades() throws SQLException {
    return ordenesCompraRepository.listarUnidades();
  }

  public List<String[]> tiposCuenta() throws SQLException {
    return cuentasRepository.tiposCuenta();
  }

  public List<String[]> cuentasActivas() throws SQLException {
    return cuentasRepository.cuentasActivas();
  }
}