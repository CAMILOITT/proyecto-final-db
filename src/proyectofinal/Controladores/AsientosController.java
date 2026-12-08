package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Models.Asiento;
import proyectofinal.Models.LineaAsiento;
import proyectofinal.Repositories.AsientosRepository;

public class AsientosController {

  private final AsientosRepository repository = new AsientosRepository();

  public String generarCodigo() throws SQLException {
    return repository.generarCodigo();
  }

  public Asiento buscarPorId(String id) throws SQLException {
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

  public boolean esAutomatico(String id) throws SQLException {
    return repository.esAutomatico(id);
  }

  public List<String[]> cuentasParaCombo() throws SQLException {
    return repository.cuentasParaCombo();
  }

  public List<Object[]> listarLineas(String id) throws SQLException {
    return repository.listarLineas(id);
  }

  public String usuarioActivo() throws SQLException {
    return repository.usuarioActivo();
  }

  public void guardar(Asiento a, List<LineaAsiento> lineas) throws SQLException {
    repository.guardar(a, lineas);
  }

  public void mayorizar(String id) throws SQLException {
    repository.mayorizar(id);
  }

  public void anular(String id) throws SQLException {
    repository.anular(id);
  }
}
