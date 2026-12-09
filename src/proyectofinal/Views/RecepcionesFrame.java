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

public class RecepcionesFrame extends JPanel implements Actualizable {

  private static final String LISTADO = "listado";
  private static final String DETALLE = "detalle";

  private final BodegaController controlador = new BodegaController();
  private final CardLayout tarjetas = new CardLayout();
  private final AppTextField txtCodigo = campoSoloLectura();
  private final AppTextField txtCompra = campoSoloLectura();
  private final AppTextField txtProveedor = campoSoloLectura();
  private final AppTextField txtIdentificacion = campoSoloLectura();
  private final AppTextField txtBodega = campoSoloLectura();
  private final AppTextField txtFecha = campoSoloLectura();
  private final AppTextField txtEstado = campoSoloLectura();
  private final AppTextField txtMotivo = new AppTextField(40);
  private final DefaultTableModel modeloDetalle = new DefaultTableModel(
      new Object[] { "Línea", "Código", "Detalle", "Cantidad", "U/M", "Cantidad Recibida", "DIFERENCIA" }, 0) {
    @Override
    public boolean isCellEditable(int fila, int columna) {
      return columna == 5 && "PEN".equals(txtEstado.getText());
    }

    @Override
    public void setValueAt(Object valor, int fila, int columna) {
      super.setValueAt(valor, fila, columna);
      if (columna == 5 && fila >= 0 && fila < getRowCount()) {
        int solicitada = numero(getValueAt(fila, 3));
        int recibida = numero(valor);
        super.setValueAt(solicitada - recibida, fila, 6);
      }
    }
  };
  private final JTable tablaDetalle = new JTable(modeloDetalle);
  private final AppButton btnGuardar = new AppButton("Guardar avance", "guardar");
  private final AppButton btnConfirmar = new AppButton("Confirmar Recepción", "aprobar");
  private final AppButton btnCancelar = new AppButton("Cancelar Recepción", "anular");

  private ListadoPanel listado;
  private String reciboActual;

  public RecepcionesFrame(MainFrame padre) {
    setLayout(tarjetas);
    setBackground(Palette.FONDO);

    listado = crearListado(padre);
    add(listado, LISTADO);
    add(crearDetalle(), DETALLE);
    mostrarListado();
  }

  private ListadoPanel crearListado(MainFrame padre) {
    String[] columnas = { "Ver / Editar", "Código", "Orden Compra", "Proveedor", "Fecha/Hora", "Productos", "Estado" };
    int[] anchos = { 58, 110, 125, 210, 165, 90, 100 };
    ListadoPanel panel = new ListadoPanel(padre, "Ingresos a Bodega", Palette.INVENTARIOS,
        columnas, anchos, 1, 6, new int[] { 5 },
        () -> filasListado(controlador.listarRecepciones("")),
        null, null, null, false);

    FiltrosEstadoFechaPanel filtros = new FiltrosEstadoFechaPanel("Todos",
        new String[] { "PEN - Pendiente", "REC - Recibida", "CAN - Cancelada" },
        6, 4, 4, panel::filtrar);
    panel.agregarPanelFiltros(filtros);
    panel.setFiltro(filtros::coincide);
    panel.setBuscadorRemoto(texto -> filasListado(controlador.listarRecepciones(texto)));
    panel.agregarAccionColumna(0, "lapiz", "Ver / Editar recepción", Palette.AZUL_PILL,
        fila -> abrirRecepcion(String.valueOf(panel.getTabla().getModel().getValueAt(fila, 1))));
    return panel;
  }

  private List<Vector<Object>> filasListado(List<Object[]> recepciones) {
    List<Vector<Object>> filas = new ArrayList<>();
    for (Object[] r : recepciones) {
      filas.add(new Vector<>(java.util.Arrays.asList(
          "", r[0], r[1], r[2], r[3], r[4], r[5])));
    }
    return filas;
  }

  private JPanel crearDetalle() {
    JPanel detalle = new JPanel(new BorderLayout(8, 8));
    detalle.setBackground(Palette.FONDO);
    detalle.setBorder(new EmptyBorder(8, 8, 8, 8));

    PanelTitulo titulo = new PanelTitulo("Verificación de Recepción", Palette.INVENTARIOS);
    AppButton btnListado = new AppButton("Listado", "cuadricula").tooltip("Volver al listado de ingresos");
    btnListado.accion(e -> mostrarListado());
    titulo.addAccion(btnListado);
    estiloAccion(btnGuardar, Palette.COMPRAS, "Guardar cantidades recibidas sin cerrar la recepción");
    estiloAccion(btnConfirmar, Palette.INVENTARIOS, "Confirmar la recepción");
    estiloAccion(btnCancelar, Palette.PELIGRO, "Cancelar la recepción pendiente");
    btnGuardar.accion(e -> guardarAvance());
    btnConfirmar.accion(e -> confirmarRecepcion());
    btnCancelar.accion(e -> cancelarRecepcion());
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

    agregarCampo(cabecera, gbc, "N.º Recepción:", txtCodigo, 0, 0);
    agregarCampo(cabecera, gbc, "N.º Orden de Compra:", txtCompra, 2, 0);
    agregarCampo(cabecera, gbc, "Proveedor:", txtProveedor, 0, 1);
    agregarCampo(cabecera, gbc, "RUC/Cédula:", txtIdentificacion, 2, 1);
    agregarCampo(cabecera, gbc, "Bodega destino:", txtBodega, 0, 2);
    agregarCampo(cabecera, gbc, "Fecha/Hora:", txtFecha, 2, 2);
    agregarCampo(cabecera, gbc, "Estado:", txtEstado, 0, 3);
    agregarCampo(cabecera, gbc, "Observación / Motivo:", txtMotivo, 2, 3);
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

  private void abrirRecepcion(String id) {
    try {
      Object[] cabecera = controlador.cabeceraRecepcion(id);
      if (cabecera == null) {
        JOptionPane.showMessageDialog(this, "La recepción ya no está disponible",
            "Aviso", JOptionPane.WARNING_MESSAGE);
        listado.recargar();
        return;
      }
      reciboActual = id;
      txtCodigo.setText(texto(cabecera[0]));
      txtCompra.setText(texto(cabecera[1]));
      txtProveedor.setText(texto(cabecera[2]));
      txtIdentificacion.setText(texto(cabecera[3]));
      txtBodega.setText(texto(cabecera[4]));
      txtFecha.setText(fecha(cabecera[5]));
      txtEstado.setText(texto(cabecera[6]));
      txtMotivo.setText(texto(cabecera[7]));
      cargarDetalle(controlador.detalleRecepcion(id));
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
      int solicitada = numero(linea[2]);
      int recibida = numero(linea[3]);
      modeloDetalle.addRow(new Object[] {
          numeroLinea++, linea[0], linea[1], solicitada, linea[5], recibida, solicitada - recibida
      });
    }
  }

  private void guardarAvance() {
    String json = cantidadesValidas();
    if (json == null) {
      return;
    }
    try {
      controlador.guardarAvanceRecepcion(reciboActual, json, txtMotivo.getText().trim());
      JOptionPane.showMessageDialog(this, "Avance de recepción guardado",
          "Guardado", JOptionPane.INFORMATION_MESSAGE);
      listado.recargar();
    } catch (SQLException e) {
      mostrarError(e);
    }
  }

  private void confirmarRecepcion() {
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
    if (JOptionPane.showConfirmDialog(this, "¿Confirmar la recepción de estos productos?",
        "Confirmar recepción", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
        != JOptionPane.YES_OPTION) {
      return;
    }
    try {
      controlador.confirmarRecepcion(reciboActual, json, txtMotivo.getText().trim());
      listado.recargar();
      mostrarListado();
      JOptionPane.showMessageDialog(this, "Recepción confirmada",
          "Confirmación", JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      mostrarError(e);
    }
  }

  private void cancelarRecepcion() {
    if (JOptionPane.showConfirmDialog(this, "¿Cancelar esta recepción pendiente?",
        "Cancelar recepción", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
        != JOptionPane.YES_OPTION) {
      return;
    }
    String motivo = JOptionPane.showInputDialog(this, "Motivo de cancelación:",
        txtMotivo.getText().trim());
    if (motivo == null) {
      return;
    }
    try {
      controlador.cancelarRecepcion(reciboActual, motivo.trim());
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
      int solicitada = numero(modeloDetalle.getValueAt(fila, 3));
      String valor = String.valueOf(modeloDetalle.getValueAt(fila, 5)).trim();
      int recibida;
      try {
        recibida = Integer.parseInt(valor);
      } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Ingrese una cantidad recibida entera y válida.",
            "Cantidad inválida", JOptionPane.WARNING_MESSAGE);
        return null;
      }
      if (recibida < 0 || recibida > solicitada) {
        JOptionPane.showMessageDialog(this,
            "La cantidad recibida debe estar entre 0 y " + solicitada + ".",
            "Cantidad inválida", JOptionPane.WARNING_MESSAGE);
        return null;
      }
      if (fila > 0) {
        json.append(',');
      }
      json.append("{\"id_producto\":\"").append(modeloDetalle.getValueAt(fila, 1))
          .append("\",\"cantidad\":").append(recibida).append('}');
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
    if (reciboActual != null && !reciboActual.isBlank()) {
      try {
        abrirRecepcion(reciboActual);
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
    JOptionPane.showMessageDialog(this, "No se pudo procesar la recepción: " + e.getMessage(),
        "Error", JOptionPane.ERROR_MESSAGE);
  }
}
