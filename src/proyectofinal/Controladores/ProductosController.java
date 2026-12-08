package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Producto;
import proyectofinal.Repositories.ProductosRepository;

public class ProductosController {
  private final ProductosRepository repository = new ProductosRepository();

  public List<Producto> listar() throws SQLException {
    return repository.listar();
  }

  public String generarCodigo() throws SQLException {
    return repository.generarCodigo();
  }

  public Producto buscarPorId(String id) throws SQLException {
    return repository.buscarPorId(id);
  }

  public void insertar(Producto p) throws SQLException {
    repository.insertar(p);
  }

  public void actualizar(Producto p) throws SQLException {
    repository.actualizar(p);
  }

  public void eliminar(String id) throws SQLException {
    repository.cambiarEstado(id, EstadoGeneral.INACTIVO);
  }
}