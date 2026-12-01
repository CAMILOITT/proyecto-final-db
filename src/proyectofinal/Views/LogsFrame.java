package proyectofinal.Views;

import java.awt.BorderLayout;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Vector;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import proyectofinal.Controladores.LogsController;
import proyectofinal.Models.Log;
import proyectofinal.Widgets.ListadoPanel;

public class LogsFrame extends JPanel {

  public LogsFrame(MainFrame padre) {
    String[] columnas = { "Id", "Fecha", "Usuario", "Acción", "Tabla", "Detalle" };
    int[] anchos = { 90, 170, 130, 120, 120, 360 };
    Vector<Vector<Object>> filas = new Vector<>();
    LogsController controlador = new LogsController();
    SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    try {
      for (Log l : controlador.listar()) {
        Vector<Object> f = new Vector<>();
        f.add(l.id());
        f.add(l.fecha() == null ? "" : formato.format(l.fecha()));
        f.add(n(l.usuario()));
        f.add(l.accion());
        f.add(n(l.tabla()));
        f.add(n(l.detalle()));
        filas.add(f);
      }
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(padre, "No se pudo cargar logs: " + e.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }
    setLayout(new BorderLayout());
    add(new ListadoPanel(padre, columnas, anchos, filas), BorderLayout.CENTER);
  }

  private static String n(String s) {
    return s == null ? "" : s;
  }
}