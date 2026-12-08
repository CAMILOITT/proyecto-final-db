package proyectofinal.Widgets;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JLabel;
import javax.swing.JPanel;

import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;

public class ModuloPanel extends JPanel {

  public ModuloPanel(String titulo) {
    super(new GridBagLayout());
    setBackground(Palette.FONDO);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.anchor = GridBagConstraints.CENTER;
    gbc.insets = new Insets(8, 8, 8, 8);

    int fila = 0;
    JLabel lblTitulo = new JLabel(titulo == null ? "" : titulo);
    lblTitulo.setFont(Tema.fuente(Font.BOLD, 20f));
    lblTitulo.setForeground(Palette.TITULO);
    gbc.gridy = fila++;
    add(lblTitulo, gbc);

    JLabel mensaje = new JLabel("Módulo en construcción");
    mensaje.setFont(Tema.fuente());
    mensaje.setForeground(Palette.TEXTO_SUAVE);
    gbc.gridy = fila++;
    add(mensaje, gbc);
  }
}
