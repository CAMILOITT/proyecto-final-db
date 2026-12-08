package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Models.Ajuste;
import proyectofinal.Models.DetalleAjuste;
import proyectofinal.Repositories.AjustesRepository;

public class AjustesController {

  private final AjustesRepository repository = new AjustesRepository();

  public String generarCodigo() throws SQLException {
    return repository.generarCodigo();
  }

  public String usuarioActivo() throws SQLException {
    return repository.usuarioActivo();
  }

  public Ajuste buscarPorId(String id) throws SQLException {
    return repository.buscarPorId(id);
  }

  public List<Object[]> listar() throws SQLException {
    return repository.listar();
  }

  public List<String> buscarCodigos(String texto) throws SQLException {
    return repository.buscarCodigos(texto);
  }

  public List<Object[]> listarDetalleConProducto(String id) throws SQLException {
    return repository.listarDetalleConProducto(id);
  }

  public List<String[]> productosParaCombo() throws SQLException {
    return repository.productosParaCombo();
  }

  public boolean existe(String id) throws SQLException {
    return repository.existe(id);
  }

  public void guardar(Ajuste a, List<DetalleAjuste> detalles) throws SQLException {
    repository.guardar(a, detalles);
  }

  public void cambiarEstado(String id, EstadoDocumento estado) throws SQLException {
    repository.cambiarEstado(id, estado);
  }

  public void aprobar(String id) throws SQLException {
    repository.aprobar(id);
  }
}
