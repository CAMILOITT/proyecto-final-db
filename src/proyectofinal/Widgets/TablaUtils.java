package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.util.function.IntConsumer;

import javax.swing.AbstractCellEditor;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

import proyectofinal.Utils.Iconos;
import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;

public final class TablaUtils {

  private TablaUtils() {
  }

  public static void estilizar(JTable tabla, int colEstado, boolean ordenar, int... columnasDerecha) {
    tabla.setFont(Tema.fuente());
    tabla.setRowHeight(28);
    tabla.setShowGrid(false);
    tabla.setIntercellSpacing(new Dimension(0, 0));
    tabla.setFillsViewportHeight(true);
    tabla.getTableHeader().setReorderingAllowed(false);
    if (ordenar) {
      tabla.setAutoCreateRowSorter(true);
    }
    Color selBg = UIManager.getColor("Table.selectionBackground");
    Color selFg = UIManager.getColor("Table.selectionForeground");
    if (selBg != null) {
      tabla.setSelectionBackground(selBg);
    }
    if (selFg != null) {
      tabla.setSelectionForeground(selFg);
    }

    DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
      @Override
      public Component getTableCellRendererComponent(JTable t, Object value, boolean seleccionado,
          boolean foco, int fila, int columna) {
        Component c = super.getTableCellRendererComponent(t, value, seleccionado, foco, fila, columna);
        if (!seleccionado) {
          c.setBackground(fila % 2 == 0 ? Color.WHITE : new Color(245, 246, 248));
        }
        boolean derecha = false;
        if (columnasDerecha != null) {
          for (int cd : columnasDerecha) {
            if (cd == columna) {
              derecha = true;
              break;
            }
          }
        }
        if (derecha) {
          setHorizontalAlignment(SwingConstants.RIGHT);
        } else {
          setHorizontalAlignment(SwingConstants.LEFT);
        }

        if (colEstado >= 0 && colEstado < t.getColumnCount()) {
          int modelRow = t.convertRowIndexToModel(fila);
          Object valorEstado = t.getModel().getValueAt(modelRow, colEstado);
          String texto = valorEstado == null ? "" : String.valueOf(valorEstado);
          if ("INA".equals(texto) || "Inactivo".equals(texto)) {
            c.setForeground(Palette.TEXTO_SUAVE);
          } else if (!seleccionado) {
            c.setForeground(Color.BLACK);
          }
        }
        return c;
      }
    };
    tabla.setDefaultRenderer(Object.class, renderer);
  }

  public static void instalarColumnaIcono(JTable tabla, int col, String icono, String tooltip,
      IntConsumer accion) {
    TableColumn columna = tabla.getColumnModel().getColumn(col);
    javax.swing.Icon ic = Iconos.imagen(icono, 18);

    TableCellRenderer renderer = new TableCellRenderer() {
      private final JLabel label = new JLabel();

      @Override
      public Component getTableCellRendererComponent(JTable t, Object value, boolean seleccionado,
          boolean foco, int fila, int columna) {
        if (ic == null) {
          label.setText(icono == null ? "" : icono);
        } else {
          label.setText("");
          label.setIcon(ic);
        }
        label.setToolTipText(tooltip);
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        if (seleccionado) {
          label.setBackground(t.getSelectionBackground());
          label.setOpaque(true);
        } else {
          label.setOpaque(false);
        }
        return label;
      }
    };
    columna.setCellRenderer(renderer);

    columna.setCellEditor(new IconoEditor(tabla, ic, icono, accion));
  }

  private static class IconoEditor extends AbstractCellEditor implements TableCellEditor {
    private final AppButton boton;
    private final JTable tabla;
    private final IntConsumer accion;

    IconoEditor(JTable tabla, javax.swing.Icon ic, String icono, IntConsumer accion) {
      this.tabla = tabla;
      this.accion = accion;
      boton = new AppButton(ic == null ? (icono == null ? "" : icono) : "", icono, 18);
      boton.setBorderPainted(false);
      boton.setContentAreaFilled(false);
      boton.setFocusPainted(false);
      boton.setHorizontalAlignment(SwingConstants.CENTER);
      boton.accion((ActionEvent e) -> {
        int filaVista = tabla.getEditingRow();
        int filaModelo = filaVista >= 0 ? tabla.convertRowIndexToModel(filaVista) : -1;
        fireEditingStopped();
        if (accion != null && filaModelo >= 0) {
          accion.accept(filaModelo);
        }
      });
    }

    @Override
    public Component getTableCellEditorComponent(JTable t, Object value, boolean seleccionado,
        int fila, int columna) {
      return boton;
    }

    @Override
    public Object getCellEditorValue() {
      return "";
    }
  }

  public static void instalarColumnaQuitar(JTable tabla, DefaultTableModel modelo, Runnable onChange) {
    TableColumn col = tabla.getColumnModel().getColumn(0);
    col.setCellRenderer(new Renderer());
    col.setCellEditor(new Editor(tabla, modelo, onChange));
  }

  private static class Renderer extends AppButton implements TableCellRenderer {
    Renderer() {
      super("", "equis");
      setFont(Tema.fuente());
      setFocusPainted(false);
      setHorizontalAlignment(SwingConstants.CENTER);
      setBorderPainted(false);
      setOpaque(true);
      setBackground(Palette.GRIS_BOTON);
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionado,
        boolean foco, int fila, int columna) {
      setBackground(seleccionado ? Palette.GRIS_BOTON.brighter() : Palette.GRIS_BOTON);
      return this;
    }
  }

  private static class Editor extends AbstractCellEditor implements TableCellEditor {
    private final AppButton boton;
    private final JTable tabla;
    private final DefaultTableModel modelo;
    private final Runnable onChange;

    Editor(JTable tabla, DefaultTableModel modelo, Runnable onChange) {
      this.tabla = tabla;
      this.modelo = modelo;
      this.onChange = onChange;
      boton = new AppButton("", "equis");
      boton.setFont(Tema.fuente());
      boton.setFocusPainted(false);
      boton.setHorizontalAlignment(SwingConstants.CENTER);
      boton.setBorderPainted(false);
      boton.setOpaque(true);
      boton.setBackground(Palette.GRIS_BOTON);
      boton.accion(e -> {
        int filaVista = tabla.getEditingRow();
        int filaModelo = filaVista >= 0 ? tabla.convertRowIndexToModel(filaVista) : -1;
        if (filaModelo >= 0 && filaModelo < modelo.getRowCount()) {
          modelo.removeRow(filaModelo);
          if (onChange != null) {
            onChange.run();
          }
        }
        fireEditingStopped();
      });
    }

    @Override
    public Component getTableCellEditorComponent(JTable tabla, Object valor, boolean seleccionado,
        int fila, int columna) {
      boton.setBackground(Palette.GRIS_BOTON);
      return boton;
    }

    @Override
    public Object getCellEditorValue() {
      return "";
    }
  }
}
