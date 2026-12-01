package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

import proyectofinal.Utils.Iconos;
import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;

public class RichCellRenderer extends JPanel implements TableCellRenderer {

  private final JLabel iconoLabel = new JLabel();
  private final JLabel tituloLabel = new JLabel();
  private final JLabel subtituloLabel = new JLabel();

  public RichCellRenderer() {
    setLayout(new GridBagLayout());
    setOpaque(true);
    setBackground(Color.WHITE);

    iconoLabel.setHorizontalAlignment(SwingConstants.CENTER);
    tituloLabel.setFont(Tema.fuente(Font.BOLD, 13f));
    tituloLabel.setForeground(Color.BLACK);
    subtituloLabel.setFont(Tema.fuente(Font.PLAIN, 11f));
    subtituloLabel.setForeground(Palette.TEXTO_SUAVE);

    GridBagConstraints gc = new GridBagConstraints();
    gc.gridx = 0;
    gc.gridy = 0;
    gc.gridheight = 2;
    gc.insets = new Insets(0, 8, 0, 8);
    gc.anchor = GridBagConstraints.WEST;
    add(iconoLabel, gc);

    gc = new GridBagConstraints();
    gc.gridx = 1;
    gc.gridy = 0;
    gc.weightx = 1.0;
    gc.fill = GridBagConstraints.HORIZONTAL;
    gc.insets = new Insets(4, 0, 0, 8);
    gc.anchor = GridBagConstraints.WEST;
    add(tituloLabel, gc);

    gc = new GridBagConstraints();
    gc.gridx = 1;
    gc.gridy = 1;
    gc.weightx = 1.0;
    gc.fill = GridBagConstraints.HORIZONTAL;
    gc.insets = new Insets(0, 0, 4, 8);
    gc.anchor = GridBagConstraints.WEST;
    add(subtituloLabel, gc);
  }

  @Override
  public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionado,
      boolean foco, int fila, int columna) {
    CeldaEnriquecida celda = null;
    if (valor instanceof CeldaEnriquecida) {
      celda = (CeldaEnriquecida) valor;
    } else if (valor != null) {
      celda = new CeldaEnriquecida(String.valueOf(valor), "");
    }

    String titulo = celda == null ? "" : celda.titulo;
    String sub = celda == null ? "" : celda.subtitulo;
    String icono = celda == null ? null : celda.icono;

    tituloLabel.setText(titulo);
    subtituloLabel.setText(sub);
    if (icono == null || icono.trim().isEmpty()) {
      iconoLabel.setIcon(null);
      iconoLabel.setText("");
    } else {
      iconoLabel.setIcon(Iconos.imagen(icono, 24));
      iconoLabel.setText("");
    }

    if (seleccionado) {
      setBackground(tabla.getSelectionBackground());
      tituloLabel.setForeground(tabla.getSelectionForeground());
      subtituloLabel.setForeground(tabla.getSelectionForeground());
    } else {
      setBackground(fila % 2 == 0 ? Color.WHITE : new Color(245, 246, 248));
      tituloLabel.setForeground(Color.BLACK);
      subtituloLabel.setForeground(Palette.TEXTO_SUAVE);
    }
    return this;
  }
}