package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Models.Ciudad;
import proyectofinal.Repositories.CiudadRepository;

public class CiudadController {
  private final CiudadRepository repository = new CiudadRepository();

  public List<Ciudad> listar() throws SQLException {
    return repository.listar();
  }

  public Ciudad buscarPorId(String id) throws SQLException {
    return repository.buscarPorId(id);
  }

  public void insertar(Ciudad ciudad) throws SQLException {
    repository.insertar(ciudad);
  }

  public void actualizar(Ciudad ciudad) throws SQLException {
    repository.actualizar(ciudad);
  }

  public void eliminar(String id) throws SQLException {
    repository.eliminar(id);
  }
}
