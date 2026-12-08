package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Cuenta;
import proyectofinal.Repositories.CuentasRepository;

public class CuentasController {
  private final CuentasRepository repository = new CuentasRepository();

  public List<Cuenta> listar() throws SQLException {
    return repository.listar();
  }

  public String generarCodigo(String idPadre) throws SQLException {
    return repository.generarCodigo(idPadre);
  }

  public Cuenta buscarPorId(String id) throws SQLException {
    return repository.buscarPorId(id);
  }

  public void insertar(Cuenta c) throws SQLException {
    repository.insertar(c);
  }

  public void actualizar(Cuenta c) throws SQLException {
    repository.actualizar(c);
  }

  public List<String[]> tiposCuenta() throws SQLException {
    return repository.tiposCuenta();
  }

  public List<String[]> bancos() throws SQLException {
    return repository.bancos();
  }

  public List<String[]> cuentasActivas() throws SQLException {
    return repository.cuentasActivas();
  }

  public void eliminar(String id) throws SQLException {
    repository.cambiarEstado(id, EstadoGeneral.INACTIVO);
  }
}