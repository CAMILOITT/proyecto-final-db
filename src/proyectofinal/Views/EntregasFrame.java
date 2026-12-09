package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Controladores.BodegaController;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.Actualizable;
import proyectofinal.Widgets.AppButton;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.FiltrosEstadoFechaPanel;
import proyectofinal.Widgets.ListadoPanel;
import proyectofinal.Widgets.PanelTitulo;
import proyectofinal.Widgets.TablaUtils;

public class EntregasFrame extends JPanel implements Actualizable {

  private static final String LISTADO = "listado";
  private static final String DETALLE = "detalle";

  private final BodegaController controlador = new BodegaController();
  private final CardLayout tarjetas = new CardLayout();
  private final AppTextField txtCodigo = campoSoloLectura();
  private final AppTextField txtFactura = campoSoloLectura();
  private final AppTextField txtCliente = campoSoloLectura();
  private final AppTextField txtIdentificacion = campoSoloLectura();
  private final AppTextField txtFecha = campoSoloLectura();
  private final AppTextField txtEstado = campoSoloLectura();
  private final AppTextField txtMotivo = new AppTextField(40);
  private final DefaultTableModel modeloDetalle = new DefaultTableModel(
      new Object[] { "Línea", "Código", "Detalle", "Cantidad", "U/M", "Cantidad Entregada", "DIFERENCIA" }, 0) {
    @Override
    public boolean isCellEditable(int fila, int columna) {
      return columna == 5 && "PEN".equals(txtEstado.getText());
    }

    @Override
    public void setValueAt(Object valor, int fila, int columna) {
      super.setValueAt(valor, fila, columna);
      if (columna == 5 && fila >= 0 && fila < getRowCount()) {
        int facturada = numero(getValueAt(fila, 3));
        int entregada = numero(valor);
        super.setValueAt(facturada - entregada, fila, 6);
      }
    }
  };
  private final JTable tablaDetalle = new JTable(modeloDetalle);
  private final AppButton btnGuardar = new AppButton("Guardar avance", "guardar");
  private final AppButton btnConfirmar = new AppButton("Confirmar Entrega", "aprobar");
  private final AppButton btnCancelar = new AppButton("Cancelar Entrega", "anular");

  private ListadoPanel listado;
  private String entregaActual;

  public EntregasFrame(MainFrame padre) {
    setLayout(tarjetas);
    setBackground(Palette.FONDO);

    listado = crearListado(padre);
    add(listado, LISTADO);
    add(crearDetalle(), DETALLE);
    mostrarListado();
  }

  private ListadoPanel crearListado(MainFrame padre) {
    String[] columnas = { "Ver / Editar", "Código", "Factura", "Cliente", "Fecha/Hora", "Productos", "Estado" };
    int[] anchos = { 58, 110, 110, 220, 165, 90, 100 };
    ListadoPanel panel = new ListadoPanel(padre, "Salidas de Bodega", Palette.INVENTARIOS,
        columnas, anchos, 1, 6, new int[] { 5 },
        () -> filasListado(controlador.listarEntregas("")),
        null, null, null, false);

    FiltrosEstadoFechaPanel filtros = new FiltrosEstadoFechaPanel("Todos",
        new String[] { "PEN - Pendiente", "ENT - Entregada", "CAN - Cancelada" },
        6, 4, 4, panel::filtrar);
    panel.agregarPanelFiltros(filtros);
    panel.setFiltro(filtros::coincide);
    panel.setBuscadorRemoto(texto -> filasListado(controlador.listarEntregas(texto)));
    panel.agregarAccionColumna(0, "lapiz", "Ver / Editar entrega", Palette.AZUL_PILL,
        fila -> abrirEntrega(String.valueOf(panel.getTabla().getModel().getValueAt(fila, 1))));
    return panel;
  }

  private List<Vector<Object>> filasListado(List<Object[]> entregas) {
    List<Vector<Object>> filas = new ArrayList<>();
    for (Object[] entrega : entregas) {
      filas.add(new Vector<>(java.util.Arrays.asList(
          "", entrega[0], entrega[1], entrega[2], entrega[3], entrega[4], entrega[5])));
    }
    return filas;
  }

  private JPanel crearDetalle() {
    JPanel detalle = new JPanel(new BorderLayout(8, 8));
    detalle.setBackground(Palette.FONDO);
    detalle.setBorder(new EmptyBorder(8, 8, 8, 8));

    PanelTitulo titulo = new PanelTitulo("Verificación de Entrega", Palette.INVENTARIOS);
    AppButton btnListado = new AppButton("Listado", "cuadricula").tooltip("Volver al listado de salidas");
    btnListado.accion(e -> mostrarListado());
    titulo.addAccion(btnListado);
    estiloAccion(btnGuardar, Palette.COMPRAS, "Guardar cantidades entregadas sin cerrar la entrega");
    estiloAccion(btnConfirmar, Palette.INVENTARIOS, "Confirmar la entrega");
    estiloAccion(btnCancelar, Palette.PELIGRO, "Cancelar la entrega pendiente");
    btnGuardar.accion(e -> guardarAvance());
    btnConfirmar.accion(e -> confirmarEntrega());
    btnCancelar.accion(e -> cancelarEntrega());
    titulo.addAccion(btnGuardar);
    titulo.addAccion(btnConfirmar);
    titulo.addAccion(btnCancelar);
    detalle.add(titulo, BorderLayout.NORTH);

    JPanel centro = new JPanel(new BorderLayout(8, 8));
    centro.setOpaque(false);
    centro.add(crearCabecera(), BorderLayout.NORTH);
    TablaUtils.estilizar(tablaDetalle, -1, false);
    tablaDetalle.setRowHeight(30);
    tablaDetalle.getColumnModel().getColumn(0).setPreferredWidth(55);
    tablaDetalle.getColumnModel().getColumn(1).setPreferredWidth(100);
    tablaDetalle.getColumnModel().getColumn(2).setPreferredWidth(280);
    tablaDetalle.getColumnModel().getColumn(3).setPreferredWidth(100);
    tablaDetalle.getColumnModel().getColumn(4).setPreferredWidth(80);
    tablaDetalle.getColumnModel().getColumn(5).setPreferredWidth(150);
    tablaDetalle.getColumnModel().getColumn(6).setPreferredWidth(110);
    centro.add(TablaUtils.envolverTabla(tablaDetalle), BorderLayout.CENTER);
    detalle.add(centro, BorderLayout.CENTER);
    return detalle;
  }

  private JPanel crearCabecera() {
    JPanel cabecera = new JPanel(new GridBagLayout());
    cabecera.setBackground(Color.WHITE);
    cabecera.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Palette.BORDE_SUAVE), "CABECERA",
        TitledBorder.LEFT, TitledBorder.TOP));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(4, 6, 4, 6);
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;

    agregarCampo(cabecera, gbc, "N.º Entrega:", txtCodigo, 0, 0);
    agregarCampo(cabecera, gbc, "N.º Factura:", txtFactura, 2, 0);
    agregarCampo(cabecera, gbc, "Cliente:", txtCliente, 0, 1);
    agregarCampo(cabecera, gbc, "CI/RUC:", txtIdentificacion, 2, 1);
    agregarCampo(cabecera, gbc, "Fecha/Hora:", txtFecha, 0, 2);
    agregarCampo(cabecera, gbc, "Estado:", txtEstado, 2, 2);
    agregarCampo(cabecera, gbc, "Motivo / Observación:", txtMotivo, 0, 3);
    txtMotivo.setToolTipText("Indique el motivo si existe una diferencia de cantidades");
    return cabecera;
  }

  private void agregarCampo(JPanel panel, GridBagConstraints gbc, String etiqueta,
      AppTextField campo, int x, int y) {
    gbc.gridx = x;
    gbc.gridy = y;
    gbc.weightx = 0;
    panel.add(new JLabel(etiqueta), gbc);
    gbc.gridx = x + 1;
    gbc.weightx = 1;
    campo.setPreferredSize(new Dimension(180, 34));
    panel.add(campo, gbc);
  }

  private void abrirEntrega(String id) {
    try {
      Object[] cabecera = controlador.cabeceraEntrega(id);
      if (cabecera == null) {
        JOptionPane.showMessageDialog(this, "La entrega ya no está disponible",
            "Aviso", JOptionPane.WARNING_MESSAGE);
        listado.recargar();
        return;
      }
      entregaActual = id;
      txtCodigo.setText(texto(cabecera[0]));
      txtFactura.setText(texto(cabecera[1]));
      txtCliente.setText(texto(cabecera[2]));
      txtIdentificacion.setText(texto(cabecera[3]));
      txtFecha.setText(fecha(cabecera[4]));
      txtEstado.setText(texto(cabecera[5]));
      txtMotivo.setText(texto(cabecera[6]));
      cargarDetalle(controlador.detalleEntrega(id));
      actualizarAcciones();
      tarjetas.show(this, DETALLE);
    } catch (SQLException e) {
      mostrarError(e);
    }
  }

  private void cargarDetalle(List<Object[]> lineas) {
    modeloDetalle.setRowCount(0);
    int numeroLinea = 1;
    for (Object[] linea : lineas) {
      int facturada = numero(linea[2]);
      int entregada = numero(linea[3]);
      modeloDetalle.addRow(new Object[] {
          numeroLinea++, linea[0], linea[1], facturada, linea[5], entregada, facturada - entregada
      });
    }
  }

  private void guardarAvance() {
    String json = cantidadesValidas();
    if (json == null) {
      return;
    }
    try {
      controlador.guardarAvanceEntrega(entregaActual, json, txtMotivo.getText().trim());
      JOptionPane.showMessageDialog(this, "Avance de entrega guardado",
          "Guardado", JOptionPane.INFORMATION_MESSAGE);
      listado.recargar();
    } catch (SQLException e) {
      mostrarError(e);
    }
  }

  private void confirmarEntrega() {
    String json = cantidadesValidas();
    if (json == null) {
      return;
    }
    if (hayDiferencia() && txtMotivo.getText().trim().isEmpty()) {
      JOptionPane.showMessageDialog(this, "Indique el motivo de la diferencia antes de confirmar.",
          "Motivo requerido", JOptionPane.WARNING_MESSAGE);
      txtMotivo.requestFocusInWindow();
      return;
    }
    if (JOptionPane.showConfirmDialog(this, "¿Confirmar la entrega de estos productos?",
        "Confirmar entrega", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
        != JOptionPane.YES_OPTION) {
      return;
    }
    try {
      controlador.confirmarEntrega(entregaActual, json, txtMotivo.getText().trim());
      listado.recargar();
      mostrarListado();
      JOptionPane.showMessageDialog(this, "Entrega confirmada",
          "Confirmación", JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      mostrarError(e);
    }
  }

  private void cancelarEntrega() {
    if (JOptionPane.showConfirmDialog(this, "¿Cancelar esta entrega pendiente?",
        "Cancelar entrega", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
        != JOptionPane.YES_OPTION) {
      return;
    }
    String motivo = JOptionPane.showInputDialog(this, "Motivo de cancelación:",
        txtMotivo.getText().trim());
    if (motivo == null) {
      return;
    }
    try {
      controlador.cancelarEntrega(entregaActual, motivo.trim());
      listado.recargar();
      mostrarListado();
    } catch (SQLException e) {
      mostrarError(e);
    }
  }

  private String cantidadesValidas() {
    if (tablaDetalle.isEditing() && !tablaDetalle.getCellEditor().stopCellEditing()) {
      return null;
    }
    StringBuilder json = new StringBuilder("[");
    for (int fila = 0; fila < modeloDetalle.getRowCount(); fila++) {
      int facturada = numero(modeloDetalle.getValueAt(fila, 3));
      String valor = String.valueOf(modeloDetalle.getValueAt(fila, 5)).trim();
      int entregada;
      try {
        entregada = Integer.parseInt(valor);
      } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Ingrese una cantidad entregada entera y válida.",
            "Cantidad inválida", JOptionPane.WARNING_MESSAGE);
        return null;
      }
      if (entregada < 0 || entregada > facturada) {
        JOptionPane.showMessageDialog(this,
            "La cantidad entregada debe estar entre 0 y " + facturada + ".",
            "Cantidad inválida", JOptionPane.WARNING_MESSAGE);
        return null;
      }
      if (fila > 0) {
        json.append(',');
      }
      json.append("{\"id_producto\":\"").append(modeloDetalle.getValueAt(fila, 1))
          .append("\",\"cantidad\":").append(entregada).append('}');
    }
    return json.append(']').toString();
  }

  private boolean hayDiferencia() {
    for (int fila = 0; fila < modeloDetalle.getRowCount(); fila++) {
      if (numero(modeloDetalle.getValueAt(fila, 6)) != 0) {
        return true;
      }
    }
    return false;
  }

  private void actualizarAcciones() {
    boolean pendiente = "PEN".equals(txtEstado.getText());
    txtMotivo.setEditable(pendiente);
    btnGuardar.setEnabled(pendiente);
    btnConfirmar.setEnabled(pendiente);
    btnCancelar.setEnabled(pendiente);
    tablaDetalle.repaint();
  }

  private void mostrarListado() {
    listado.recargar();
    tarjetas.show(this, LISTADO);
  }

  @Override
  public void alMostrar() {
    listado.recargar();
    if (entregaActual != null && !entregaActual.isBlank()) {
      try {
        abrirEntrega(entregaActual);
      } catch (Exception e) {
        mostrarListado();
      }
    }
  }

  private static AppTextField campoSoloLectura() {
    return new AppTextField(18).soloLectura();
  }

  private static void estiloAccion(AppButton boton, Color color, String tooltip) {
    boton.estiloAccion(color);
    boton.setBorderPainted(false);
    boton.setFocusPainted(false);
    boton.setToolTipText(tooltip);
  }

  private static int numero(Object valor) {
    if (valor instanceof Number) {
      return ((Number) valor).intValue();
    }
    try {
      return Integer.parseInt(String.valueOf(valor).trim());
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  private static String texto(Object valor) {
    return valor == null ? "" : valor.toString();
  }

  private static String fecha(Object valor) {
    return valor instanceof Timestamp ? valor.toString() : texto(valor);
  }

  private void mostrarError(SQLException e) {
    JOptionPane.showMessageDialog(this, "No se pudo procesar la entrega: " + e.getMessage(),
        "Error", JOptionPane.ERROR_MESSAGE);
  }
}
