package proyectofinal;

import javax.swing.SwingUtilities;

import proyectofinal.Utils.Tema;
import proyectofinal.Views.MainFrame;

public class ProyectoFinal {

  public static void main(String[] args) {
    Tema.aplicar();
    SwingUtilities.invokeLater(() -> {
      new MainFrame().setVisible(true);
    });
  }
}