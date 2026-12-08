package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Models.DetalleFactura;
import proyectofinal.Models.Factura;
import proyectofinal.Repositories.FacturasRepository;

public class FacturasController {

  private final FacturasRepository repository = new FacturasRepository();

  public String generarCodigo() throws SQLException {
    return repository.generarCodigo();
  }

  public String usuarioActivo() throws SQLException {
    return repository.usuarioActivo();
  }

  public Factura buscarPorId(String id) throws SQLException {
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

  public List<String[]> clientesParaCombo() throws SQLException {
    return repository.clientesParaCombo();
  }

  public List<String[]> productosParaCombo() throws SQLException {
    return repository.productosParaCombo();
  }

  public List<String[]> formasPago() throws SQLException {
    return repository.formasPago();
  }

  public List<Object[]> listarDetalleConProducto(String id) throws SQLException {
    return repository.listarDetalleConProducto(id);
  }

  public void guardar(Factura f, List<DetalleFactura> detalles) throws SQLException {
    repository.guardar(f, detalles);
  }

  public void cambiarEstado(String id, EstadoDocumento estado) throws SQLException {
    repository.cambiarEstado(id, estado);
  }

  public void aprobar(String id) throws SQLException {
    repository.aprobar(id);
  }

  public void anular(String id) throws SQLException {
    repository.anular(id);
  }
}
