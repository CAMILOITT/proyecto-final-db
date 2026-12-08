package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Cliente;
import proyectofinal.Repositories.CatalogosRepository;
import proyectofinal.Repositories.ClientesRepository;

public class ClientesController {
  private final ClientesRepository repository = new ClientesRepository();
  private final CatalogosRepository catalogosRepository = new CatalogosRepository();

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
    return catalogosRepository.ciudades();
  }

  public void eliminar(String id) throws SQLException {
    repository.cambiarEstado(id, EstadoGeneral.INACTIVO);
  }
}