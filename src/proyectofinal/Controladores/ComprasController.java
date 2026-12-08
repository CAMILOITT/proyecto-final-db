package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Models.DetalleOrdenCompra;
import proyectofinal.Models.DatosOrdenCompra;
import proyectofinal.Models.OrdenCompra;
import proyectofinal.Repositories.OrdenesCompraRepository;

public class ComprasController {

  private static final String USUARIO = "admin";

  private final OrdenesCompraRepository repository = new OrdenesCompraRepository();

  public List<OrdenCompra> listar() throws SQLException {
    return repository.listar();
  }

  public OrdenCompra buscarPorNumero(String numero) throws SQLException {
    return repository.buscarPorNumero(numero);
  }

  public OrdenCompra buscarPorCodigo(String codigo) throws SQLException {
    return repository.buscarPorCodigo(codigo);
  }

  public DatosOrdenCompra datosComplementarios(String codigo) throws SQLException {
    return repository.datosComplementarios(codigo);
  }

  public List<DetalleOrdenCompra> listarDetalle(String ocCodigo) throws SQLException {
    return repository.listarDetalle(ocCodigo);
  }

  public String guardar(OrdenCompra orden, List<DetalleOrdenCompra> detalles, String bodegaCodigo,
      EstadoDocumento estadoDeseado) throws SQLException {
    return repository.crear(orden, detalles, USUARIO, bodegaCodigo, estadoDeseado);
  }

  public void actualizar(String codigo, OrdenCompra orden, List<DetalleOrdenCompra> detalles, String bodegaCodigo)
      throws SQLException {
    repository.actualizar(codigo, orden, detalles, bodegaCodigo);
  }

  public void aprobar(String ocCodigo) throws SQLException {
    repository.aprobar(ocCodigo, USUARIO);
  }

  public void anular(String ocCodigo) throws SQLException {
    repository.anular(ocCodigo, USUARIO);
  }

  public List<String[]> proveedores() throws SQLException {
    return repository.proveedores();
  }

  public List<String[]> bodegas() throws SQLException {
    return repository.bodegas();
  }

  public List<String[]> unidades() throws SQLException {
    return repository.unidades();
  }

  public List<String[]> productos() throws SQLException {
    return repository.productos();
  }

  public List<String[]> departamentos() throws SQLException {
    return repository.departamentos();
  }

  public List<String[]> empleados() throws SQLException {
    return repository.empleados();
  }
}
