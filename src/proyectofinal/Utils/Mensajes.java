package proyectofinal.Utils;

import java.sql.SQLException;

import java.awt.Component;
import javax.swing.JOptionPane;

public final class Mensajes {

  private Mensajes() {
  }

  public static void error(Component padre, String mensaje) {
    JOptionPane.showMessageDialog(padre, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
  }

  public static void aviso(Component padre, String mensaje) {
    JOptionPane.showMessageDialog(padre, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
  }

  public static void info(Component padre, String mensaje) {
    JOptionPane.showMessageDialog(padre, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
  }

  public static boolean confirmar(Component padre, String mensaje) {
    return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar",
        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
  }

  public static void errorSql(Component padre, String accion, SQLException e) {
    String mensaje;
    String estado = e.getSQLState();
    if ("23505".equals(estado)) {
      mensaje = "Ya existe un registro con ese dato único (RUC/cédula, email o código).";
    } else if ("23503".equals(estado)) {
      mensaje = "No se puede completar: el registro está en uso por otros datos.";
    } else if ("23502".equals(estado)) {
      mensaje = "Falta un dato obligatorio.";
    } else if ("22001".equals(estado)) {
      mensaje = "Un texto es demasiado largo.";
    } else {
      mensaje = "No se pudo " + accion + ": " + e.getMessage();
    }
    error(padre, mensaje);
  }
}
