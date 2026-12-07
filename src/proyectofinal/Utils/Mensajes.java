package proyectofinal.Utils;

import java.awt.Component;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JOptionPane;

public final class Mensajes {

  private static final Logger LOG = Logger.getLogger(Mensajes.class.getName());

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
    registrarErrorSql(accion, e);
    String estado = e.getSQLState();
    if ("23505".equals(estado)) {
      error(padre, "Ya existe un registro con esa información. Revise los datos ingresados.");
    } else if ("23503".equals(estado)) {
      error(padre, "No se puede completar la operación porque el registro está relacionado con otros datos.");
    } else if ("23502".equals(estado)) {
      error(padre, "Complete todos los campos obligatorios e inténtelo de nuevo.");
    } else if ("22001".equals(estado)) {
      error(padre, "Uno de los textos supera la longitud permitida.");
    } else if ("23514".equals(estado)) {
      error(padre, "Uno o más datos no cumplen las reglas permitidas. Revise las cantidades, los precios y el estado.");
    } else if ("P0001".equals(estado)) {
      error(padre, "No se pudo completar la operación porque algún dato seleccionado no es válido "
          + "o ya no está disponible. Revise la información e inténtelo de nuevo.");
    } else {
      error(padre, mensajeGenerico(accion));
    }
  }

  public static void errorSql(Component padre, String accion, String mensajeUsuario, SQLException e) {
    registrarErrorSql(accion, e);
    error(padre, mensajeUsuario);
  }

  private static String mensajeGenerico(String accion) {
    return "No se pudo " + accion
        + ". Revise la información e inténtelo de nuevo. Si el problema continúa, contacte al administrador.";
  }

  private static void registrarErrorSql(String accion, SQLException e) {
    LOG.log(Level.SEVERE, "Error SQL al " + accion, e);
  }
}
