package proyectofinal.Widgets;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;

public class FormularioPanel extends JPanel {

  private int fila = 0;

  public FormularioPanel() {
    super(new GridBagLayout());
    setOpaque(false);
  }

  public void agregar(String etiqueta, JComponent campo) {
    agregar(etiqueta, campo, 1);
  }

  public void agregar(String etiqueta, JComponent campo, int gridwidth) {
    if (gridwidth < 1) {
      gridwidth = 1;
    }
    GridBagConstraints gl = new GridBagConstraints();
    gl.gridx = 0;
    gl.gridy = fila;
    gl.anchor = GridBagConstraints.EAST;
    gl.insets = new Insets(4, 4, 4, 4);
    add(new JLabel(etiqueta == null ? "" : etiqueta), gl);

    GridBagConstraints gc = new GridBagConstraints();
    gc.gridx = 1;
    gc.gridy = fila;
    gc.fill = GridBagConstraints.HORIZONTAL;
    gc.weightx = 1;
    gc.gridwidth = gridwidth;
    gc.insets = new Insets(4, 4, 4, 4);
    add(campo, gc);

    fila++;
  }

  public void agregarAnchoCompleto(JComponent campo) {
    GridBagConstraints gc = new GridBagConstraints();
    gc.gridx = 0;
    gc.gridy = fila;
    gc.gridwidth = 2;
    gc.fill = GridBagConstraints.HORIZONTAL;
    gc.weightx = 1;
    gc.insets = new Insets(4, 4, 4, 4);
    add(campo, gc);
    fila++;
  }

  public void agregarNota(String texto) {
    JLabel nota = new JLabel(texto == null ? "" : texto);
    nota.setFont(Tema.fuente(java.awt.Font.PLAIN, 11f));
    nota.setForeground(Palette.TEXTO_SUAVE);
    GridBagConstraints gc = new GridBagConstraints();
    gc.gridx = 0;
    gc.gridy = fila;
    gc.gridwidth = 2;
    gc.anchor = GridBagConstraints.WEST;
    gc.insets = new Insets(4, 4, 4, 4);
    add(nota, gc);
    fila++;
  }
}
