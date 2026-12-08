package proyectofinal.Views;

import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.Vector;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Controladores.LogsController;
import proyectofinal.Models.Log;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.CampoFecha;
import proyectofinal.Widgets.Paginador;
import proyectofinal.Widgets.PanelTitulo;
import proyectofinal.Widgets.TablaUtils;

public class LogsFrame extends JPanel {

  private final JTable tabla;
  private final DefaultTableModel modeloTabla;
  private final JLabel contador = new JLabel("Total: 0 registro(s)");
  private JScrollPane scroll;
  private Paginador paginador;
  private final SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

  private final AppTextField txtBuscar = new AppTextField(28);
  private final CampoFecha txtFecha = new CampoFecha();
  private final AppComboBox filtroUsuario = new AppComboBox();
  private final AppComboBox filtroAccion = new AppComboBox();
  private final AppComboBox filtroTabla = new AppComboBox();

  private List<Vector<Object>> filasOriginales = new ArrayList<>();
  private List<Vector<Object>> filasFiltradas = new ArrayList<>();
  private boolean actualizandoFiltros;

  public LogsFrame(MainFrame padre) {
    setBackground(Palette.FONDO);
    setLayout(new BorderLayout(8, 8));
    setBorder(new EmptyBorder(8, 8, 8, 8));

    String[] columnas = { "Código", "Fecha", "Usuario", "Dispositivo", "Acción", "Tabla",
        "Detalle", "Data antes", "Data después" };
    int[] anchos = { 90, 170, 130, 130, 120, 120, 220, 300, 300 };

    PanelTitulo panelTitulo = new PanelTitulo("Logs", Palette.DATABASE);

    JPanel norte = new JPanel(new BorderLayout(0, 4));
    norte.setOpaque(false);
    norte.add(panelTitulo, BorderLayout.NORTH);
    norte.add(barraBusqueda(), BorderLayout.SOUTH);

    add(norte, BorderLayout.NORTH);

    modeloTabla = new DefaultTableModel(new Vector<>(), new Vector<>(List.of(columnas))) {
      @Override
      public boolean isCellEditable(int fila, int columna) {
        return false;
      }
    };

    tabla = new JTable(modeloTabla);
    TablaUtils.estilizar(tabla, -1, true, new int[]{});

    for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
      tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
      tabla.getColumnModel().getColumn(i).setWidth(anchos[i]);
    }

    scroll = TablaUtils.envolverTabla(tabla);
    add(scroll, BorderLayout.CENTER);

    paginador = new Paginador(tabla, modeloTabla, scroll, contador);
    paginador.setAcento(Palette.DATABASE);

    JPanel sur = new JPanel(new BorderLayout());
    sur.setOpaque(false);
    sur.add(paginador.getBarra(), BorderLayout.CENTER);
    contador.setBorder(new EmptyBorder(4, 12, 8, 12));
    sur.add(contador, BorderLayout.EAST);
    add(sur, BorderLayout.SOUTH);

    cargar();
  }

  private JPanel barraBusqueda() {
    JPanel barra = new JPanel();
    barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));
    barra.setOpaque(false);

    JPanel filaBusqueda = new JPanel(new GridBagLayout());
    filaBusqueda.setOpaque(false);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridy = 0;
    gbc.insets = new Insets(4, 8, 4, 8);
    gbc.anchor = GridBagConstraints.WEST;
    filaBusqueda.add(new JLabel("Buscar:"), gbc);

    gbc.gridx = 1;
    gbc.weightx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    txtBuscar.setColumns(20);
    txtBuscar.setPreferredSize(new Dimension(220, 34));
    txtBuscar.setMinimumSize(new Dimension(120, 34));
    txtBuscar.placeholder("Texto...");
    txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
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
    filaBusqueda.add(txtBuscar);

    gbc.gridx = 2;
    gbc.weightx = 0;
    gbc.fill = GridBagConstraints.NONE;
    filaBusqueda.add(new JLabel("Fecha:"), gbc);
    txtFecha.setToolTipText("Filtrar por fecha del registro");
    txtFecha.alCambiar(this::filtrar);
    gbc.gridx = 3;
    filaBusqueda.add(txtFecha, gbc);
    barra.add(filaBusqueda);

    JPanel filaFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
    filaFiltros.setOpaque(false);
    agregarFiltro(filaFiltros, "Usuario:", filtroUsuario, "Filtrar por usuario");
    agregarFiltro(filaFiltros, "Acción:", filtroAccion, "Filtrar por acción");
    agregarFiltro(filaFiltros, "Tabla:", filtroTabla, "Filtrar por tabla");
    barra.add(filaFiltros);

    return barra;
  }

  private void agregarFiltro(JPanel fila, String etiqueta, AppComboBox combo, String tooltip) {
    combo.setPreferredSize(new Dimension(150, 28));
    combo.setToolTipText(tooltip);
    combo.accion(e -> {
      if (!actualizandoFiltros) {
        filtrar();
      }
    });
    fila.add(new JLabel(etiqueta));
    fila.add(combo);
  }

  private void cargar() {
    try {
      LogsController ctrl = new LogsController();
      filasOriginales.clear();
      for (Log l : ctrl.listar()) {
        Vector<Object> fila = new Vector<>();
        fila.add(l.id());
        fila.add(l.fecha() == null ? "" : formato.format(l.fecha()));
        fila.add(l.usuario() == null ? "" : l.usuario());
        fila.add(l.dispositivo() == null ? "" : l.dispositivo());
        fila.add(l.accion() == null ? "" : l.accion());
        fila.add(l.tabla() == null ? "" : l.tabla());
        fila.add(l.detalle() == null ? "" : l.detalle());
        fila.add(l.dataAntes() == null ? "" : l.dataAntes());
        fila.add(l.dataDespues() == null ? "" : l.dataDespues());
        filasOriginales.add(fila);
      }
      actualizarOpcionesFiltro(filtroUsuario, 2);
      actualizarOpcionesFiltro(filtroAccion, 4);
      actualizarOpcionesFiltro(filtroTabla, 5);
      filtrar();
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "No se pudo cargar los logs: " + e.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void filtrar() {
    if (actualizandoFiltros) {
      return;
    }
    String texto = txtBuscar.getText().trim().toLowerCase();
    String fecha = txtFecha.getText().trim().toLowerCase();

    filasFiltradas = new ArrayList<>();
    for (Vector<Object> fila : filasOriginales) {
      boolean coincideTexto = texto.isEmpty();
      if (!coincideTexto) {
        for (Object valor : fila) {
          if (valor != null && valor.toString().toLowerCase().contains(texto)) {
            coincideTexto = true;
            break;
          }
        }
      }

      boolean coincideFecha = fecha.isEmpty();
      if (!coincideFecha) {
        Object valorFecha = fila.get(1);
        if (valorFecha != null && valorFecha.toString().toLowerCase().contains(fecha)) {
          coincideFecha = true;
        }
      }

      if (coincideTexto && coincideFecha
          && coincideFiltro(filtroUsuario, fila.get(2))
          && coincideFiltro(filtroAccion, fila.get(4))
          && coincideFiltro(filtroTabla, fila.get(5))) {
        filasFiltradas.add(new Vector<>(fila));
      }
    }
    paginador.setDatos(filasFiltradas);
  }

  private void actualizarOpcionesFiltro(AppComboBox combo, int columna) {
    TreeSet<String> opciones = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    for (Vector<Object> fila : filasOriginales) {
      Object valor = fila.get(columna);
      if (valor != null && !valor.toString().isBlank()) {
        opciones.add(valor.toString());
      }
    }

    Object seleccionActual = combo.getSelectedItem();
    actualizandoFiltros = true;
    try {
      combo.removeAllItems();
      combo.addItem("Todos");
      for (String opcion : opciones) {
        combo.addItem(opcion);
      }
      String seleccion = seleccionActual == null ? "Todos" : seleccionActual.toString();
      combo.setSelectedItem(opciones.contains(seleccion) ? seleccion : "Todos");
    } finally {
      actualizandoFiltros = false;
    }
  }

  private boolean coincideFiltro(AppComboBox combo, Object valor) {
    Object seleccionado = combo.getSelectedItem();
    return seleccionado == null || "Todos".equals(seleccionado.toString())
        || valor != null && seleccionado.toString().equalsIgnoreCase(valor.toString());
  }
}
