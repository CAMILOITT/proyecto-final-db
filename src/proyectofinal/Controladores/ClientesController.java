package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Models.Ciudad;
import proyectofinal.Models.Cliente;
import proyectofinal.Repositories.CiudadesRepository;
import proyectofinal.Repositories.ClientesRepository;

public class ClientesController {
  private final ClientesRepository repository = new ClientesRepository();

  public List<Cliente> listar() throws SQLException {
    return repository.listar();
  }

  public String generarCodigo() throws SQLException {
    return repository.generarCodigo();
  }

  public Cliente buscarPorId(String id) throws SQLException {
    return repository.buscarPorId(id);
  }

  public void insertar(Cliente c) throws SQLException {
    repository.insertar(c);
  }

  public void actualizar(Cliente c) throws SQLException {
    repository.actualizar(c);
  }

  public List<String[]> ciudades() throws SQLException {
    return repository.ciudades();
  }

  public Ciudad buscarCiudad(String id) throws SQLException {
    return new CiudadesRepository().buscarPorId(id);
  }

  public void eliminar(String id) throws SQLException {
    repository.cambiarEstado(id, "INA");
  }
}