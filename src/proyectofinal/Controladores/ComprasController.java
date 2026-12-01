package proyectofinal.Controladores;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Models.DetalleOrdenCompra;
import proyectofinal.Models.OrdenCompra;
import proyectofinal.Repositories.OrdenesCompraRepository;

public class ComprasController {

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

  public List<DetalleOrdenCompra> listarDetalle(String ocCodigo) throws SQLException {
    return repository.listarDetalle(ocCodigo);
  }

  public String guardar(OrdenCompra orden, List<DetalleOrdenCompra> detalles) throws SQLException {
    String ocCodigo = (orden.ocCodigo() == null || orden.ocCodigo().isBlank())
        ? repository.siguienteCodigoCompra()
        : orden.ocCodigo().trim();

    String ocNumero = (orden.ocNumero() == null || orden.ocNumero().isBlank())
        ? ocCodigo
        : orden.ocNumero().trim();

    List<DetalleOrdenCompra> nuevos = new ArrayList<>();
    if (detalles != null) {
      for (DetalleOrdenCompra d : detalles) {
        nuevos.add(new DetalleOrdenCompra(
            null, ocCodigo, d.prodCodigo(), d.uniCodigo(),
            d.dtocCantidad(), d.dtocPrecioUnitario(), d.dtocEstado()));
      }
    }

    OrdenCompra nueva = new OrdenCompra(
        ocCodigo, ocNumero, orden.empCodigoSolicita(), orden.empCodigoAprueba(),
        orden.provCodigo(), orden.depCodigo(), orden.ocFecha(), orden.ocFechaEntregaEstimada(),
        orden.ocSubtotal(), orden.ocDescuento() == null ? BigDecimal.ZERO : orden.ocDescuento(),
        orden.ocIva(), orden.ocIce() == null ? BigDecimal.ZERO : orden.ocIce(),
        orden.ocTotal(), orden.ocEstado());

    repository.insertar(nueva, nuevos);
    return ocNumero;
  }

  public void aprobar(String ocCodigo) throws SQLException {
    repository.actualizarEstado(ocCodigo, "APR");
  }

  public void anular(String ocCodigo) throws SQLException {
    repository.actualizarEstado(ocCodigo, "ANU");
  }

  public List<String[]> proveedores() throws SQLException {
    return repository.listarProveedores();
  }

  public List<String[]> bodegas() throws SQLException {
    return repository.listarBodegas();
  }

  public List<String[]> unidades() throws SQLException {
    return repository.listarUnidades();
  }

  public List<String[]> productos() throws SQLException {
    return repository.listarProductos();
  }

  public List<String[]> departamentos() throws SQLException {
    return repository.listarDepartamentos();
  }

  public List<String[]> empleados() throws SQLException {
    return repository.listarEmpleados();
  }
}
