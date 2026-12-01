package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Models.Ciudad;
import proyectofinal.Repositories.CiudadesRepository;

public class CiudadesController {

  private final CiudadesRepository repository = new CiudadesRepository();

  public List<Ciudad> listar() throws SQLException {
    return repository.listar();
  }

  public Ciudad buscarPorId(String id) throws SQLException {
    return repository.buscarPorId(id);
  }

  public void insertar(Ciudad c) throws SQLException {
    repository.insertar(c);
  }

  public void actualizar(Ciudad c) throws SQLException {
    repository.actualizar(c);
  }

  public void eliminar(String id) throws SQLException {
    repository.cambiarEstado(id, "INA");
  }

  public List<String[]> listarActivas() throws SQLException {
    return repository.listarActivas();
  }

  public boolean existeId(String id) throws SQLException {
    return repository.existeId(id);
  }
}
