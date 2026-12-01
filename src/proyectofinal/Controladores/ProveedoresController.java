package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Models.Ciudad;
import proyectofinal.Models.Proveedor;
import proyectofinal.Repositories.CiudadesRepository;
import proyectofinal.Repositories.ProveedoresRepository;

public class ProveedoresController {

  private final ProveedoresRepository repository = new ProveedoresRepository();

  public List<Proveedor> listar() throws SQLException {
    return repository.listar();
  }

  public String generarCodigo() throws SQLException {
    return repository.generarCodigo();
  }

  public Proveedor buscarPorId(String id) throws SQLException {
    return repository.buscarPorId(id);
  }

  public void insertar(Proveedor p) throws SQLException {
    repository.insertar(p);
  }

  public void actualizar(Proveedor p) throws SQLException {
    repository.actualizar(p);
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