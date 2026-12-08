package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Repositories.BodegaRepository;

public class BodegaController {
  private final BodegaRepository repository = new BodegaRepository();

  public List<Object[]> listarRecepciones(String texto) throws SQLException { return repository.listarRecepciones(texto); }
  public Object[] cabeceraRecepcion(String id) throws SQLException { return repository.cabeceraRecepcion(id); }
  public List<Object[]> detalleRecepcion(String id) throws SQLException { return repository.detalleRecepcion(id); }
  public void guardarAvanceRecepcion(String id,String json,String motivo) throws SQLException {
    repository.guardarAvanceRecepcion(id,json,motivo);
  }
  public void confirmarRecepcion(String id,String json,String motivo) throws SQLException {
    repository.confirmarRecepcion(id,json,motivo);
  }
  public void cancelarRecepcion(String id,String motivo) throws SQLException {
    repository.cancelarRecepcion(id,motivo);
  }
  public List<Object[]> listarEntregas(String texto) throws SQLException { return repository.listarEntregas(texto); }
  public Object[] cabeceraEntrega(String id) throws SQLException { return repository.cabeceraEntrega(id); }
  public List<Object[]> detalleEntrega(String id) throws SQLException { return repository.detalleEntrega(id); }
  public void guardarAvanceEntrega(String id,String json,String motivo) throws SQLException {
    repository.guardarAvanceEntrega(id,json,motivo);
  }
  public void confirmarEntrega(String id,String json,String motivo) throws SQLException {
    repository.confirmarEntrega(id,json,motivo);
  }
  public void cancelarEntrega(String id,String motivo) throws SQLException {
    repository.cancelarEntrega(id,motivo);
  }
}
