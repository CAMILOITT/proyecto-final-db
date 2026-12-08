package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Empleado;
import proyectofinal.Repositories.EmpleadosRepository;

public class EmpleadosController {
  private final EmpleadosRepository repository = new EmpleadosRepository();

  public List<Empleado> listar() throws SQLException {
    return repository.listar();
  }

  public String generarCodigo() throws SQLException {
    return repository.generarCodigo();
  }

  public Empleado buscarPorId(String id) throws SQLException {
    return repository.buscarPorId(id);
  }

  public void insertar(Empleado e) throws SQLException {
    repository.insertar(e);
  }

  public void actualizar(Empleado e) throws SQLException {
    repository.actualizar(e);
  }

  public List<String[]> departamentos() throws SQLException {
    return repository.departamentos();
  }

  public List<String[]> roles() throws SQLException {
    return repository.roles();
  }

  public void eliminar(String id) throws SQLException {
    repository.cambiarEstado(id, EstadoGeneral.INACTIVO);
  }
}