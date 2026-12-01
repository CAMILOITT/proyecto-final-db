package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Repositories.CatalogosRepository;

public class CatalogosController {
  private final CatalogosRepository repository = new CatalogosRepository();

  public List<String[]> ciudades() throws SQLException {
    return repository.ciudades();
  }

  public List<String[]> departamentos() throws SQLException {
    return repository.departamentos();
  }

  public List<String[]> roles() throws SQLException {
    return repository.roles();
  }

  public List<String[]> unidades() throws SQLException {
    return repository.unidades();
  }

  public List<String[]> tiposCuenta() throws SQLException {
    return repository.tiposCuenta();
  }

  public List<String[]> cuentasActivas() throws SQLException {
    return repository.cuentasActivas();
  }
}