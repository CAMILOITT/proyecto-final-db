package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Vector;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Palette;
import proyectofinal.Views.MainFrame;

public class ListadoPanel extends JPanel {

  public interface Cargador {
    java.util.List<Vector<Object>> cargar() throws SQLException;
  }

  public interface AccionId {
    boolean ejecutar(String id) throws SQLException;
  }

  public interface AccionNueva {
    boolean ejecutar() throws SQLException;
  }

  private final MainFrame padre;
  private final Cargador cargador;
  private final AccionId eliminar;
  private final AccionId editar;
  private final AccionNueva nuevo;

  private final int colId;
  private final int colEstado;
  private final int[] columnasDerecha;
  private final String[] columnas;
  private final Color acento;

  private final AppTextField buscar = new AppTextField(28);
  private final DefaultTableModel modeloTabla;
  private final JTable tabla;
  private final JLabel contador = new JLabel("Total: 0 registro(s)");
  private JScrollPane scroll;
  private final JPanel centro = new JPanel(new BorderLayout(4, 4));

  private Paginador paginador;
  private java.util.List<Vector<Object>> filasOriginales = new ArrayList<>();

  public ListadoPanel(MainFrame padre, String titulo, Color acento, String[] columnas, int[] anchos,
      int colId, int colEstado, int[] columnasDerecha, Cargador cargador, AccionId eliminar,
      AccionId editar, AccionNueva nuevo) {
    this.padre = padre;
    this.columnas = columnas;
    this.colId = colId;
    this.colEstado = colEstado;
    this.columnasDerecha = columnasDerecha;
    this.cargador = cargador;
    this.eliminar = eliminar;
    this.editar = editar;
    this.nuevo = nuevo;
    this.acento = acento;

    setBackground(Palette.FONDO);
    setLayout(new BorderLayout(8, 8));

    PanelTitulo panelTitulo = new PanelTitulo(titulo, acento);
    if (nuevo != null) {
      AppButton btnNuevo = new AppButton("Nuevo", "mas", 20).primario();
      btnNuevo.accion(e -> {
        try {
          if (nuevo.ejecutar()) {
            recargar();
          }
        } catch (SQLException ex) {
          Mensajes.errorSql(this, "crear el registro", ex);
        }
      });
      btnNuevo.setForeground(Palette.VERDE_OK);
      panelTitulo.addAccion(btnNuevo);
    }

    add(panelTitulo, BorderLayout.NORTH);

    modeloTabla = new DefaultTableModel(new Vector<>(), new Vector<>(Arrays.asList(columnas))) {
      @Override
      public boolean isCellEditable(int fila, int columna) {
        return columna == 0 || columna == 1;
      }
    };

    tabla = new JTable(modeloTabla);
    TablaUtils.estilizar(tabla, colEstado, true, columnasDerecha);
    tabla.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
    TablaUtils.instalarPillEstado(tabla, colEstado);

    for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
      tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
      tabla.getColumnModel().getColumn(i).setWidth(anchos[i]);
    }

    // Botones de acción siempre visibles y compactos: editar (azul) y eliminar
    // (rojo).
    TablaUtils.instalarColumnaIcono(tabla, 0, "lapiz", "Editar", Palette.AZUL_PILL, (filaModelo) -> {
      if (editar == null) {
        return;
      }
      String id = String.valueOf(modeloTabla.getValueAt(filaModelo, colId));
      try {
        if (editar.ejecutar(id)) {
          recargar();
        }
      } catch (SQLException ex) {
        Mensajes.errorSql(this, "editar el registro", ex);
      }
    });

    TablaUtils.instalarColumnaIcono(tabla, 1, "equis", "Eliminar", Palette.PELIGRO,
        (filaModelo) -> {
          if (eliminar == null) {
            return;
          }
          String id = String.valueOf(modeloTabla.getValueAt(filaModelo, colId));
          if (!Mensajes.confirmar(this, "¿Eliminar el registro seleccionado?")) {
            return;
          }
          try {
            if (eliminar.ejecutar(id)) {
              recargar();
            }
          } catch (SQLException ex) {
            Mensajes.errorSql(this, "Eliminar el registro", ex);
          }
        });

    centro.setOpaque(false);

    JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    barra.setOpaque(false);
    barra.add(new JLabel("Buscar:"));
    buscar.setPreferredSize(new Dimension(260, 34));
    buscar.getDocument().addDocumentListener(new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent e) {
        filtrar();
      }

      @Override
      public void removeUpdate(DocumentEvent e) {
        filtrar();
      }

      @Override
      public void changedUpdate(DocumentEvent e) {
        filtrar();
      }
    });
    barra.add(buscar);
    centro.add(barra, BorderLayout.NORTH);

    scroll = TablaUtils.envolverTabla(tabla);
    scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    centro.add(scroll, BorderLayout.CENTER);

    add(centro, BorderLayout.CENTER);

    paginador = new Paginador(tabla, modeloTabla, scroll, contador);
    paginador.setAcento(acento);

    JPanel sur = new JPanel(new BorderLayout());
    sur.setOpaque(false);
    sur.add(paginador.getBarra(), BorderLayout.CENTER);
    contador.setBorder(new EmptyBorder(4, 12, 8, 12));
    sur.add(contador, BorderLayout.SOUTH);
    add(sur, BorderLayout.SOUTH);

    recargar();
  }

  public void recargar() {
    try {
      java.util.List<Vector<Object>> datos = cargador.cargar();
      filasOriginales = datos == null ? new ArrayList<>() : datos;
      filtrar();
    } catch (SQLException e) {
      Mensajes.errorSql(this, "cargar los datos", e);
    }
  }

  public JTable getTabla() {
    return tabla;
  }

  public void abrirNuevo() {
    if (nuevo == null) {
      return;
    }
    try {
      if (nuevo.ejecutar()) {
        recargar();
      }
    } catch (SQLException ex) {
      Mensajes.errorSql(this, "crear el registro", ex);
    }
  }

  public void filtrar() {
    String texto = buscar.getText().trim().toLowerCase();
    java.util.List<Vector<Object>> filtradas = new ArrayList<>();
    for (Vector<Object> fila : filasOriginales) {
      boolean coincide = texto.isEmpty();
      if (!coincide) {
        for (Object valor : fila) {
          if (valor != null && valor.toString().toLowerCase().contains(texto)) {
            coincide = true;
            break;
          }
        }
      }
      if (coincide) {
        filtradas.add(new Vector<>(fila));
      }
    }
    if (paginador != null) {
      paginador.setDatos(filtradas);
    } else {
      modeloTabla.setRowCount(0);
      for (Vector<Object> f : filtradas) {
        modeloTabla.addRow(f);
      }
      contador.setText("Total: " + filtradas.size() + " registro(s)");
    }
  }
}
