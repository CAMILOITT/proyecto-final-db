package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.Vector;
import java.util.function.IntConsumer;
import java.util.function.Predicate;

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

  public interface BuscadorRemoto {
    java.util.List<Vector<Object>> buscar(String texto) throws SQLException;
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
  private final JPanel panelSuperior = new JPanel();
  private final Set<Integer> columnasAccion = new HashSet<>();

  private Paginador paginador;
  private java.util.List<Vector<Object>> filasOriginales = new ArrayList<>();
  private Predicate<Vector<Object>> filtroAdicional = fila -> true;
  private final java.util.List<FiltroColumna> filtrosColumnas = new ArrayList<>();
  private JPanel panelFiltrosColumnas;
  private BuscadorRemoto buscadorRemoto;

  private static final String TODOS = "Todos";

  private static final class FiltroColumna {
    private final int columna;
    private final AppComboBox combo = new AppComboBox();
    private boolean actualizando;

    private FiltroColumna(int columna) {
      this.columna = columna;
    }
  }

  public ListadoPanel(MainFrame padre, String titulo, Color acento, String[] columnas, int[] anchos,
      int colId, int colEstado, int[] columnasDerecha, Cargador cargador, AccionId eliminar,
      AccionId editar, AccionNueva nuevo) {
    this(padre, titulo, acento, columnas, anchos, colId, colEstado, columnasDerecha,
        cargador, eliminar, editar, nuevo, true);
  }

  public ListadoPanel(MainFrame padre, String titulo, Color acento, String[] columnas, int[] anchos,
      int colId, int colEstado, int[] columnasDerecha, Cargador cargador, AccionId eliminar,
      AccionId editar, AccionNueva nuevo, boolean accionesPredeterminadas) {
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
        return columnasAccion.contains(columna);
      }
    };

    if (accionesPredeterminadas) {
      columnasAccion.add(0);
      columnasAccion.add(1);
    }

    tabla = new JTable(modeloTabla);
    TablaUtils.estilizar(tabla, colEstado, true, columnasDerecha);
    tabla.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
    TablaUtils.instalarPillEstado(tabla, colEstado);

    for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
      tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
      tabla.getColumnModel().getColumn(i).setWidth(anchos[i]);
    }

    for (int columna = 0; accionesPredeterminadas && columna < 2; columna++) {
      final String accionTexto = columnas[columna];
      final boolean esEdicion = accionTexto.toLowerCase(java.util.Locale.ROOT).contains("editar");
      final AccionId accion = esEdicion ? editar : eliminar;
      String icono = esEdicion ? "lapiz" : "equis";
      Color color = esEdicion ? Palette.AZUL_PILL : Palette.PELIGRO;
      TablaUtils.instalarColumnaIcono(tabla, columna, icono, accionTexto, color, (filaModelo) -> {
        if (accion == null) {
          return;
        }
        String id = String.valueOf(modeloTabla.getValueAt(filaModelo, colId));
        if (!esEdicion && !Mensajes.confirmar(this, "¿" + accionTexto + " el registro seleccionado?")) {
          return;
        }
        try {
          if (accion.ejecutar(id)) {
            recargar();
          }
        } catch (SQLException ex) {
          String accionDescripcion = esEdicion ? "editar" : accionTexto.toLowerCase();
          Mensajes.errorSql(this, accionDescripcion + " el registro", ex);
        }
      });
    }

    centro.setOpaque(false);

    panelSuperior.setLayout(new javax.swing.BoxLayout(panelSuperior, javax.swing.BoxLayout.Y_AXIS));
    panelSuperior.setOpaque(false);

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
    panelSuperior.add(barra);
    centro.add(panelSuperior, BorderLayout.NORTH);

    scroll = TablaUtils.envolverTabla(tabla);
    scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    centro.add(scroll, BorderLayout.CENTER);

    add(centro, BorderLayout.CENTER);

    paginador = new Paginador(tabla, modeloTabla, scroll, contador);
    paginador.setAcento(acento);

    JPanel sur = new JPanel(new GridBagLayout());
    sur.setOpaque(false);
    contador.setBorder(new EmptyBorder(4, 12, 8, 12));
    GridBagConstraints pie = new GridBagConstraints();
    pie.gridy = 0;
    pie.insets = new java.awt.Insets(0, 0, 0, 0);
    pie.fill = GridBagConstraints.HORIZONTAL;
    pie.weightx = 1;
    pie.anchor = GridBagConstraints.WEST;
    sur.add(contador, pie);

    pie.gridx = 1;
    pie.weightx = 0;
    pie.fill = GridBagConstraints.NONE;
    pie.anchor = GridBagConstraints.CENTER;
    sur.add(paginador.getBarra(), pie);

    pie.gridx = 2;
    pie.weightx = 1;
    pie.fill = GridBagConstraints.HORIZONTAL;
    pie.anchor = GridBagConstraints.EAST;
    JPanel espacioDerecho = new JPanel();
    espacioDerecho.setOpaque(false);
    espacioDerecho.setPreferredSize(contador.getPreferredSize());
    sur.add(espacioDerecho, pie);
    add(sur, BorderLayout.SOUTH);

    recargar();
  }

  public void recargar() {
    try {
      java.util.List<Vector<Object>> datos = cargador.cargar();
      filasOriginales = datos == null ? new ArrayList<>() : datos;
      for (FiltroColumna filtro : filtrosColumnas) {
        actualizarOpciones(filtro);
      }
      filtrar();
    } catch (SQLException e) {
      Mensajes.errorSql(this, "cargar los datos", e);
    }
  }

  public JTable getTabla() {
    return tabla;
  }

  public void agregarPanelFiltros(Component filtros) {
    if (filtros == null) {
      return;
    }
    panelSuperior.add(filtros);
    panelSuperior.revalidate();
    panelSuperior.repaint();
  }

  public void agregarFiltroColumna(String etiqueta, int columna) {
    if (columna < 0 || columna >= columnas.length) {
      throw new IllegalArgumentException("La columna del filtro no existe: " + columna);
    }
    if (panelFiltrosColumnas == null) {
      panelFiltrosColumnas = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
      panelFiltrosColumnas.setOpaque(false);
      panelSuperior.add(panelFiltrosColumnas);
    }

    FiltroColumna filtro = new FiltroColumna(columna);
    filtro.combo.setPreferredSize(new Dimension(155, 30));
    filtro.combo.setToolTipText("Filtrar por " + etiqueta.toLowerCase());
    filtro.combo.accion(e -> {
      if (!filtro.actualizando) {
        filtrar();
      }
    });
    filtrosColumnas.add(filtro);
    panelFiltrosColumnas.add(new JLabel(etiqueta + ":"));
    panelFiltrosColumnas.add(filtro.combo);
    actualizarOpciones(filtro);
    panelFiltrosColumnas.revalidate();
    panelFiltrosColumnas.repaint();
  }

  public void setFiltro(Predicate<Vector<Object>> filtro) {
    filtroAdicional = filtro == null ? fila -> true : filtro;
    filtrar();
  }

  public void setBuscadorRemoto(BuscadorRemoto buscador) {
    buscadorRemoto = buscador;
    filtrar();
  }

  public void agregarAccionColumna(int columna, String icono, String tooltip,
      Color fondo, IntConsumer accion) {
    if (columna < 0 || columna >= tabla.getColumnCount()) {
      throw new IllegalArgumentException("La columna de acción no existe: " + columna);
    }
    columnasAccion.add(columna);
    TablaUtils.instalarColumnaIcono(tabla, columna, icono, tooltip, fondo, accion);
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
    java.util.List<Vector<Object>> datos = filasOriginales;
    if (buscadorRemoto != null && !texto.isEmpty()) {
      try {
        datos = buscadorRemoto.buscar(texto);
      } catch (SQLException e) {
        Mensajes.errorSql(this, "buscar registros", e);
        datos = new ArrayList<>();
      }
    }
    for (Vector<Object> fila : datos) {
      boolean coincide = texto.isEmpty();
      if (!coincide) {
        for (Object valor : fila) {
          if (valor != null && valor.toString().toLowerCase().contains(texto)) {
            coincide = true;
            break;
          }
        }
      }
      if (coincide && filtroAdicional.test(fila) && coincideFiltrosColumnas(fila)) {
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

  private void actualizarOpciones(FiltroColumna filtro) {
    TreeSet<String> opciones = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    for (Vector<Object> fila : filasOriginales) {
      if (filtro.columna < fila.size()) {
        Object valor = fila.get(filtro.columna);
        if (valor != null && !valor.toString().isBlank()) {
          opciones.add(valor.toString());
        }
      }
    }

    Object seleccionActual = filtro.combo.getSelectedItem();
    filtro.actualizando = true;
    try {
      filtro.combo.removeAllItems();
      filtro.combo.addItem(TODOS);
      for (String opcion : opciones) {
        filtro.combo.addItem(opcion);
      }
      String seleccion = seleccionActual == null ? TODOS : seleccionActual.toString();
      filtro.combo.setSelectedItem(opciones.contains(seleccion) ? seleccion : TODOS);
    } finally {
      filtro.actualizando = false;
    }
  }

  private boolean coincideFiltrosColumnas(Vector<Object> fila) {
    for (FiltroColumna filtro : filtrosColumnas) {
      Object seleccion = filtro.combo.getSelectedItem();
      if (seleccion == null || TODOS.equals(seleccion.toString())) {
        continue;
      }
      if (filtro.columna >= fila.size()) {
        return false;
      }
      Object valor = fila.get(filtro.columna);
      if (valor == null || !seleccion.toString().equalsIgnoreCase(valor.toString())) {
        return false;
      }
    }
    return true;
  }
}
