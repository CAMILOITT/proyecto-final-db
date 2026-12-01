package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.util.function.IntConsumer;

import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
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
    tabla.setRowHeight(40);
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

    // cabecera limpia y pegajosa
    JTableHeader header = tabla.getTableHeader();
    header.setDefaultRenderer(new DefaultTableCellRenderer() {
      @Override
      public Component getTableCellRendererComponent(JTable t, Object value, boolean seleccionado,
          boolean foco, int fila, int columna) {
        Component c = super.getTableCellRendererComponent(t, value, seleccionado, foco, fila, columna);
        c.setBackground(Palette.FONDO_CLARO);
        c.setForeground(Palette.TITULO);
        c.setFont(Tema.fuente(Font.BOLD, 12f));
        setBorder(new MatteBorder(0, 0, 1, 0, Palette.BORDE_SUAVE));
        String txt = value == null ? "" : String.valueOf(value);
        setText(aSentenceCase(txt));
        return c;
      }
    });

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

  public static String aSentenceCase(String texto) {
    if (texto == null || texto.trim().isEmpty()) {
      return "";
    }
    String t = texto.trim();
    return Character.toUpperCase(t.charAt(0)) + t.substring(1);
  }

  /**
   * Instala una columna de acción con el botón SIEMPRE visible, fondo de color,
   * icono blanco y esquinas redondeadas. Ocupa el menor espacio razonable (44 px).
   *
   * @param fondo color de fondo del botón (ej. azul para editar, rojo para eliminar).
   */
  public static void instalarColumnaIcono(JTable tabla, int col, String icono, String tooltip,
      Color fondo, IntConsumer accion) {
    TableColumn columna = tabla.getColumnModel().getColumn(col);
    javax.swing.Icon icBlanco = Iconos.imagenColor(icono, 16, Color.WHITE);

    TableCellRenderer renderer = new TableCellRenderer() {
      private final JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));
      private final JLabel label = new JLabel();

      {
        panel.setOpaque(true);
        panel.add(label);
        label.setIcon(icBlanco);
        label.setText("");
        label.setToolTipText(tooltip);
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);
      }

      @Override
      public Component getTableCellRendererComponent(JTable t, Object value, boolean seleccionado,
          boolean foco, int fila, int columna) {
        panel.setBorder(new BordeRedondeado(8, fondo));
        panel.setBackground(fondo);
        label.setToolTipText(tooltip);
        return panel;
      }
    };
    columna.setCellRenderer(renderer);
    columna.setPreferredWidth(44);
    columna.setWidth(44);
    columna.setMaxWidth(44);
    columna.setResizable(false);

    columna.setCellEditor(new IconoEditor(tabla, icBlanco, fondo, tooltip, accion));
  }

  private static class IconoEditor extends AbstractCellEditor implements TableCellEditor {
    private final AppButton boton;
    private final JTable tabla;
    private final IntConsumer accion;

    IconoEditor(JTable tabla, javax.swing.Icon icBlanco, Color fondo, String tooltip,
        IntConsumer accion) {
      this.tabla = tabla;
      this.accion = accion;
      boton = new AppButton("", "", 16);
      boton.setIcon(icBlanco);
      boton.setBackground(fondo);
      boton.setForeground(Color.WHITE);
      boton.setBorderPainted(false);
      boton.setContentAreaFilled(true);
      boton.setOpaque(true);
      boton.setFocusPainted(false);
      boton.setHorizontalAlignment(SwingConstants.CENTER);
      boton.setVerticalAlignment(SwingConstants.CENTER);
      boton.setMargin(new Insets(2, 6, 2, 6));
      boton.setToolTipText(tooltip);
      boton.setBorder(new BordeRedondeado(8, fondo));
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

  public static void instalarPillEstado(JTable tabla, int colEstado) {
    if (tabla == null || colEstado < 0 || colEstado >= tabla.getColumnCount()) {
      return;
    }
    tabla.getColumnModel().getColumn(colEstado).setCellRenderer(new PillRenderer());
  }

  public static void instalarCeldaEnriquecida(JTable tabla, int columna) {
    if (tabla == null || columna < 0 || columna >= tabla.getColumnCount()) {
      return;
    }
    tabla.getColumnModel().getColumn(columna).setCellRenderer(new RichCellRenderer());
  }

  public static JScrollPane envolverTabla(JTable tabla) {
    JScrollPane scroll = new JScrollPane(tabla);
    scroll.setBorder(new BordeRedondeado(12, Palette.BORDE_SUAVE));
    scroll.getViewport().setBackground(Color.WHITE);
    scroll.setOpaque(false);
    return scroll;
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
    private int filaVista = -1;
    private boolean procesando = false;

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
      boton.accion(e -> eliminar());
    }

    private void eliminar() {
      if (procesando) {
        return;
      }
      int fv = this.filaVista;
      int filaModelo = fv >= 0 ? tabla.convertRowIndexToModel(fv) : -1;
      if (filaModelo < 0 || filaModelo >= modelo.getRowCount()) {
        fireEditingStopped();
        return;
      }
      procesando = true;
      fireEditingStopped();
      javax.swing.SwingUtilities.invokeLater(() -> {
        try {
          if (filaModelo < modelo.getRowCount()) {
            modelo.removeRow(filaModelo);
            if (onChange != null) {
              onChange.run();
            }
          }
        } finally {
          procesando = false;
          filaVista = -1;
        }
      });
    }

    @Override
    public Component getTableCellEditorComponent(JTable tabla, Object valor, boolean seleccionado,
        int fila, int columna) {
      this.filaVista = fila;
      boton.setBackground(Palette.GRIS_BOTON);
      javax.swing.SwingUtilities.invokeLater(this::eliminar);
      return boton;
    }

    @Override
    public Object getCellEditorValue() {
      return "";
    }
  }
}
