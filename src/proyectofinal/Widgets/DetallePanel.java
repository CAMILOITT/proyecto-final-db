package proyectofinal.Widgets;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.TitledBorder;

import proyectofinal.Utils.Palette;

public class DetallePanel extends JPanel {

  private final JPanel insercion = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 4));
  private final JTable tabla;

  public DetallePanel(String[] columnas, int[] anchos, javax.swing.table.DefaultTableModel modelo) {
    setLayout(new BorderLayout(4, 4));
    setOpaque(false);
    setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Palette.BORDE_SUAVE),
        "DETALLE", TitledBorder.LEFT, TitledBorder.TOP,
        new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12), Palette.TITULO));

    insercion.setOpaque(false);
    add(insercion, BorderLayout.NORTH);

    tabla = new JTable(modelo);
    TablaUtils.estilizar(tabla, -1, false);
    for (int i = 0; i < columnas.length && i < anchos.length; i++) {
      javax.swing.table.TableColumn col = tabla.getColumnModel().getColumn(i);
      col.setPreferredWidth(anchos[i]);
      col.setWidth(anchos[i]);
    }
    JScrollPane scroll = TablaUtils.envolverTabla(tabla);
    add(scroll, BorderLayout.CENTER);
  }

  public JPanel getBarraInsercion() {
    return insercion;
  }

  public JTable getTabla() {
    return tabla;
  }
}