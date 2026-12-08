package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Models.DetallePago;
import proyectofinal.Models.Pago;
import proyectofinal.Models.Rubro;
import proyectofinal.Repositories.RolPagoRepository;

public class RolPagoController {

  private final RolPagoRepository repository = new RolPagoRepository();

  public String generarCodigo(String periodo) throws SQLException {
    return repository.generarCodigo(periodo);
  }

  public Pago buscarPorId(String id) throws SQLException {
    return repository.buscarPorId(id);
  }

  public List<Object[]> listar() throws SQLException {
    return repository.listar();
  }

  public List<String> buscarCodigos(String texto) throws SQLException {
    return repository.buscarCodigos(texto);
  }

  public boolean existe(String id) throws SQLException {
    return repository.existe(id);
  }

  public List<String[]> departamentos() throws SQLException {
    return repository.departamentos();
  }

  public List<Object[]> empleadosActivos(String idDepartamento) throws SQLException {
    return repository.empleadosActivos(idDepartamento);
  }

  public List<Rubro> catalogoBonos() throws SQLException {
    return repository.catalogoBonos();
  }

  public List<Rubro> catalogoDescuentos() throws SQLException {
    return repository.catalogoDescuentos();
  }

  public List<Object[]> listarDetalle(String id) throws SQLException {
    return repository.listarDetalle(id);
  }

  public String usuarioActivo() throws SQLException {
    return repository.usuarioActivo();
  }

  public void guardar(Pago p, List<DetallePago> detalles) throws SQLException {
    repository.guardar(p, detalles);
  }

  public void cambiarEstado(String id, EstadoDocumento estado) throws SQLException {
    repository.cambiarEstado(id, estado);
  }

  public void aprobar(String id) throws SQLException {
    repository.aprobar(id);
  }
}
