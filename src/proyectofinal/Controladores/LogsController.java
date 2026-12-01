package proyectofinal.Controladores;

import java.sql.SQLException;
import java.util.List;

import proyectofinal.Models.Log;
import proyectofinal.Repositories.LogsRepository;

public class LogsController {
  private final LogsRepository repository = new LogsRepository();

  public List<Log> listar() throws SQLException {
    return repository.listar();
  }
}

