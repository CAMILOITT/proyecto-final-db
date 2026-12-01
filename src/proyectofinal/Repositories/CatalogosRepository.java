package proyectofinal.Repositories;

import java.sql.SQLException;
import java.util.List;

public class CatalogosRepository {

  private final ClientesRepository clientesRepository = new ClientesRepository();
  private final EmpleadosRepository empleadosRepository = new EmpleadosRepository();
  private final CuentasRepository cuentasRepository = new CuentasRepository();
  private final OrdenesCompraRepository ordenesCompraRepository = new OrdenesCompraRepository();
  private final CiudadesRepository ciudadesRepository = new CiudadesRepository();

  public List<String[]> ciudades() throws SQLException {
    return ciudadesRepository.listarActivas();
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