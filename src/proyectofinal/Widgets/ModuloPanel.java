package proyectofinal.Widgets;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JLabel;
import javax.swing.JPanel;

import proyectofinal.Utils.Iconos;
import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;
import proyectofinal.Views.MainFrame;

public class ModuloPanel extends JPanel {

  public ModuloPanel(String titulo) {
    this(titulo, null, null);
  }

  public ModuloPanel(String titulo, Runnable onVolver) {
    this(titulo, null, onVolver);
  }

  public ModuloPanel(String titulo, String icono, Runnable onVolver) {
    super(new GridBagLayout());
    setBackground(Palette.FONDO);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.anchor = GridBagConstraints.CENTER;
    gbc.insets = new Insets(8, 8, 8, 8);

    int fila = 0;
    if (icono != null && !icono.trim().isEmpty()) {
      JLabel ic = new JLabel(Iconos.imagen(icono, 64));
      gbc.gridy = fila++;
      add(ic, gbc);
    }

    JLabel lblTitulo = new JLabel(titulo == null ? "" : titulo);
    lblTitulo.setFont(Tema.fuente(java.awt.Font.BOLD, 20f));
    lblTitulo.setForeground(Palette.TITULO);
    gbc.gridy = fila++;
    add(lblTitulo, gbc);

    JLabel mensaje = new JLabel("Módulo en construcción");
    mensaje.setFont(Tema.fuente());
    mensaje.setForeground(Palette.TEXTO_SUAVE);
    gbc.gridy = fila++;
    add(mensaje, gbc);
  }

  public ModuloPanel(MainFrame padre, String titulo) {
    this(titulo, null, () -> {
      if (padre != null) {
        padre.mostrar("reportes");
      }
    });
  }
}
