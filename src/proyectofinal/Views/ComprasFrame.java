package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.DefaultCellEditor;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

import proyectofinal.Controladores.ComprasController;
import proyectofinal.Models.DetalleOrdenCompra;
import proyectofinal.Models.OrdenCompra;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.AppButton;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.TablaUtils;
import proyectofinal.Widgets.PanelTitulo;
import proyectofinal.Widgets.TitleLabel;

/**
 * Formulario de Orden de Compra.
 */
public class ComprasFrame extends JPanel {

  private final MainFrame padre;

  private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 12);
  private static final String[] COLUMNAS = {
      "ID Producto", "ID Medida", "Cantidad", "Precio Unit.", "Subtotal", "Estado Línea"
  };

  private final ComprasController controlador = new ComprasController();

  private final AppComboBox comboNumero = new AppComboBox(new String[0]);
  private final AppComboBox comboEstado = new AppComboBox("ABI", "APR", "ANU");
  private final AppComboBox comboProveedor = new AppComboBox(new String[0]);
  private final AppTextField txtFechaCreacion = new AppTextField(12);
  private final AppComboBox comboBodega = new AppComboBox(new String[0]);
  private final AppTextField txtFechaEntrega = new AppTextField(12);
  private final AppTextField txtObservacion = new AppTextField(30);

  private final DefaultTableModel modeloLineas;
  private final JTable tablaLineas;

  private final AppTextField txtSubtotal = new AppTextField(12);
  private final AppTextField txtDescuento = new AppTextField(12);
  private final AppTextField txtIva = new AppTextField(12);
  private final AppTextField txtTotal = new AppTextField(12);

  private final AppButton btnGuardar = new AppButton("Guardar OC", "guardar");
  private final AppButton btnAprobar = new AppButton("Aprobar OC", "aprobar");
  private final AppButton btnAnular = new AppButton("Anular OC", "anular");

  private String depCodigo;
  private String empCodigoSolicita;
  private String ocCodigoActual;
  private boolean cargandoOrden;

  private final Map<String, String> productoDisplay = new HashMap<>();
  private final Map<String, String> unidadDisplay = new HashMap<>();

  public ComprasFrame(MainFrame padre) {
    this.padre = padre;
    setBackground(Palette.FONDO);
    setLayout(new BorderLayout(8, 8));

    PanelTitulo panelTitulo = new PanelTitulo("Compras", Palette.COMPRAS);
    add(panelTitulo, BorderLayout.NORTH);

    cargarCatalogos();

    modeloLineas = new DefaultTableModel(COLUMNAS, 0) {
      @Override
      public boolean isCellEditable(int fila, int columna) {
        return columna != 4;
      }

      @Override
      public void setValueAt(Object valor, int fila, int columna) {
        super.setValueAt(valor, fila, columna);
        if (columna == 2 || columna == 3) {
          recalcularFila(fila);
        }
      }
    };

    tablaLineas = new JTable(modeloLineas);
    tablaLineas.setFont(FUENTE);
    TablaUtils.estilizar(tablaLineas, 5, false);
    TablaUtils.instalarPillEstado(tablaLineas, 5);
    tablaLineas.setRowHeight(28);
    tablaLineas.setSelectionBackground(new Color(220, 235, 252));

    configurarTabla();

    comboNumero.setEditable(true);
    comboEstado.setSelectedItem("ABI");
    comboEstado.setEnabled(false);
    comboEstado.setFocusable(false);
    comboEstado.setToolTipText("Estado de la orden (lo controla la base de datos)");
    txtFechaCreacion.setText(LocalDate.now().toString());
    txtFechaCreacion.setEditable(false);
    txtDescuento.setText("0.00");
    txtDescuento.setEditable(false);
    txtDescuento.setEnabled(false);
    txtDescuento.setToolTipText("La tabla compras no registra descuentos");
    txtSubtotal.setEditable(false);
    txtIva.setEditable(false);
    txtTotal.setEditable(false);

    JPanel centro = new JPanel(new GridBagLayout());
    centro.setOpaque(false);
    centro.setBorder(new EmptyBorder(8, 16, 8, 16));

    // Fila 0
    addG(centro, new JLabel("N° Orden"), 0, 0, 1, 1, 0, 0, GridBagConstraints.NONE);
    addG(centro, comboNumero, 1, 0, 1, 1, 0.6, 0, GridBagConstraints.HORIZONTAL);
    AppButton btnVer = new AppButton("Ver OC", "buscar");
    btnVer.setFont(FUENTE);
    btnVer.setBackground(Palette.COMPRAS);
    btnVer.setBorderPainted(false);
    btnVer.setFocusPainted(false);
    btnVer.setToolTipText("Ver / Detalles OC");
    btnVer.accion(e -> buscar());
    addG(centro, btnVer.build(), 2, 0, 1, 1, 0, 0, GridBagConstraints.NONE);

    addG(centro, new JLabel("Estado"), 3, 0, 1, 1, 0, 0, GridBagConstraints.NONE);
    addG(centro, comboEstado, 4, 0, 2, 1, 0.6, 0, GridBagConstraints.HORIZONTAL);

    // Fila 1
    addG(centro, new JLabel("Proveedor"), 0, 1, 1, 1, 0, 0, GridBagConstraints.NONE);
    addG(centro, comboProveedor, 1, 1, 3, 1, 1.0, 0, GridBagConstraints.HORIZONTAL);
    addG(centro, new JLabel("Fecha Creación"), 4, 1, 1, 1, 0, 0, GridBagConstraints.NONE);
    addG(centro, txtFechaCreacion, 5, 1, 1, 1, 0.6, 0, GridBagConstraints.HORIZONTAL);

    // Fila 2
    addG(centro, new JLabel("Bodega Destino"), 0, 2, 1, 1, 0, 0, GridBagConstraints.NONE);
    addG(centro, comboBodega, 1, 2, 3, 1, 1.0, 0, GridBagConstraints.HORIZONTAL);
    addG(centro, new JLabel("Fecha Entrega"), 4, 2, 1, 1, 0, 0, GridBagConstraints.NONE);
    addG(centro, txtFechaEntrega, 5, 2, 1, 1, 0.6, 0, GridBagConstraints.HORIZONTAL);

    // Fila 3
    addG(centro, new JLabel("Observación"), 0, 3, 1, 1, 0, 0, GridBagConstraints.NONE);
    addG(centro, txtObservacion, 1, 3, 5, 1, 1.0, 0, GridBagConstraints.HORIZONTAL);

    // Fila 4 botones de línea
    JPanel panelLineas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    panelLineas.setOpaque(false);

    AppButton btnAgregarLinea = new AppButton("Agregar Línea", "agregar-linea");
    btnAgregarLinea.setFont(FUENTE);
    btnAgregarLinea.setBackground(Palette.INVENTARIOS);
    btnAgregarLinea.setBorderPainted(false);
    btnAgregarLinea.setFocusPainted(false);
    btnAgregarLinea.setToolTipText("Agregar línea");
    btnAgregarLinea.accion(e -> agregarLinea());
    panelLineas.add(btnAgregarLinea.build());

    AppButton btnEliminarLinea = new AppButton("- Eliminar Línea", "eliminar-linea");
    btnEliminarLinea.setFont(FUENTE);
    btnEliminarLinea.setBackground(Palette.CONTABILIDAD);
    btnEliminarLinea.setBorderPainted(false);
    btnEliminarLinea.setFocusPainted(false);
    btnEliminarLinea.setToolTipText("Eliminar línea");
    btnEliminarLinea.accion(e -> eliminarLinea());
    panelLineas.add(btnEliminarLinea.build());

    addG(centro, panelLineas, 0, 4, 6, 1, 1.0, 0, GridBagConstraints.HORIZONTAL);

    // Fila 5 tabla
    JScrollPane scroll = TablaUtils.envolverTabla(tablaLineas);
    addG(centro, scroll, 0, 5, 6, 1, 1.0, 1.0, GridBagConstraints.BOTH);

    // Fila 6 totales
    JPanel panelTotales = new JPanel(new GridBagLayout());
    panelTotales.setOpaque(false);
    GridBagConstraints gt = new GridBagConstraints();
    gt.insets = new Insets(2, 8, 2, 8);
    gt.anchor = GridBagConstraints.EAST;

    gt.gridx = 0;
    gt.gridy = 0;
    gt.fill = GridBagConstraints.NONE;
    panelTotales.add(new JLabel("Subtotal"), gt);
    gt.gridx = 1;
    gt.fill = GridBagConstraints.HORIZONTAL;
    panelTotales.add(txtSubtotal, gt);

    gt.gridx = 0;
    gt.gridy = 1;
    gt.fill = GridBagConstraints.NONE;
    panelTotales.add(new JLabel("Descuento"), gt);
    gt.gridx = 1;
    gt.fill = GridBagConstraints.HORIZONTAL;
    panelTotales.add(txtDescuento, gt);

    gt.gridx = 0;
    gt.gridy = 2;
    gt.fill = GridBagConstraints.NONE;
    panelTotales.add(new JLabel("IVA (15%)"), gt);
    gt.gridx = 1;
    gt.fill = GridBagConstraints.HORIZONTAL;
    panelTotales.add(txtIva, gt);

    gt.gridx = 0;
    gt.gridy = 3;
    gt.fill = GridBagConstraints.NONE;
    panelTotales.add(new JLabel("TOTAL"), gt);
    gt.gridx = 1;
    gt.fill = GridBagConstraints.HORIZONTAL;
    panelTotales.add(txtTotal, gt);

    GridBagConstraints gTot = new GridBagConstraints();
    gTot.gridx = 0;
    gTot.gridy = 6;
    gTot.gridwidth = 6;
    gTot.weightx = 1.0;
    gTot.weighty = 0;
    gTot.fill = GridBagConstraints.HORIZONTAL;
    gTot.anchor = GridBagConstraints.EAST;
    gTot.insets = new Insets(6, 4, 4, 4);
    centro.add(panelTotales, gTot);

    add(centro, BorderLayout.CENTER);

    // SUR
    JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
    sur.setOpaque(false);
    sur.setBorder(new EmptyBorder(4, 14, 8, 14));

    btnGuardar.setFont(FUENTE);
    btnGuardar.setBackground(Palette.COMPRAS);
    btnGuardar.setBorderPainted(false);
    btnGuardar.setFocusPainted(false);
    btnGuardar.setToolTipText("Crear orden de compra");
    btnGuardar.accion(e -> guardar());
    sur.add(btnGuardar.build());

    btnAprobar.setFont(FUENTE);
    btnAprobar.setBackground(Palette.INVENTARIOS);
    btnAprobar.setBorderPainted(false);
    btnAprobar.setFocusPainted(false);
    btnAprobar.setToolTipText("Aprobar orden de compra");
    btnAprobar.accion(e -> aprobar());
    sur.add(btnAprobar.build());

    btnAnular.setFont(FUENTE);
    btnAnular.setBackground(Palette.CONTABILIDAD);
    btnAnular.setBorderPainted(false);
    btnAnular.setFocusPainted(false);
    btnAnular.setToolTipText("Anular orden de compra");
    btnAnular.accion(e -> anular());
    sur.add(btnAnular.build());

    AppButton btnRegresar = new AppButton("Regresar", "regresar");
    btnRegresar.setFont(FUENTE);
    btnRegresar.setBorderPainted(false);
    btnRegresar.setFocusPainted(false);
    btnRegresar.setToolTipText("Regresar");
    btnRegresar.accion(e -> padre.mostrar("reportes"));
    sur.add(btnRegresar.build());

    add(sur, BorderLayout.SOUTH);

    modeloLineas.addTableModelListener(new TableModelListener() {
      @Override
      public void tableChanged(TableModelEvent e) {
        recalcularTotales();
      }
    });

  }

  private void addG(JPanel p, Component c, int x, int y, int w, int h,
      double wx, double wy, int fill) {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = x;
    gbc.gridy = y;
    gbc.gridwidth = w;
    gbc.gridheight = h;
    gbc.weightx = wx;
    gbc.weighty = wy;
    gbc.fill = fill;
    gbc.insets = new Insets(4, 4, 4, 4);
    gbc.anchor = GridBagConstraints.WEST;
    p.add(c, gbc);
  }

  private void cargarCatalogos() {
    try {
      for (String[] p : controlador.proveedores()) {
        comboProveedor.addItem(p[0] + " - " + p[1]);
      }
      for (String[] b : controlador.bodegas()) {
        comboBodega.addItem(b[0] + " - " + b[1]);
      }
      for (String[] u : controlador.unidades()) {
        unidadDisplay.put(u[0], u[0] + " - " + u[1]);
      }
      for (String[] pr : controlador.productos()) {
        productoDisplay.put(pr[0], pr[0] + " - " + pr[1]);
      }
      for (String[] d : controlador.departamentos()) {
        if (depCodigo == null) {
          depCodigo = d[0];
        }
      }
      for (String[] e : controlador.empleados()) {
        if (empCodigoSolicita == null) {
          empCodigoSolicita = e[0];
        }
      }

      // combos para celdas
      javax.swing.DefaultComboBoxModel<String> modeloProd = new DefaultComboBoxModel<>();
      for (String[] pr : controlador.productos()) {
        modeloProd.addElement(pr[0] + " - " + pr[1]);
      }
      JComboBox<String> comboProd = new JComboBox<>(modeloProd);
      TableColumn colProd = null;

      javax.swing.DefaultComboBoxModel<String> modeloUni = new DefaultComboBoxModel<>();
      for (String[] u : controlador.unidades()) {
        modeloUni.addElement(u[0] + " - " + u[1]);
      }
      JComboBox<String> comboUni = new JComboBox<>(modeloUni);

      // configurar editores después de crear tabla? se hace en configurarTabla con
      // campos
      this.comboProdEditor = comboProd;
      this.comboUniEditor = comboUni;
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "No se pudo cargar catálogos: " + e.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private JComboBox<String> comboProdEditor;
  private JComboBox<String> comboUniEditor;

  private void configurarTabla() {
    for (int i = 0; i < COLUMNAS.length; i++) {
      TableColumn col = tablaLineas.getColumnModel().getColumn(i);
      col.setPreferredWidth(i == 0 ? 160 : (i == 1 ? 120 : 90));
    }
    if (comboProdEditor != null) {
      tablaLineas.getColumnModel().getColumn(0).setCellEditor(new DefaultCellEditor(comboProdEditor));
    }
    if (comboUniEditor != null) {
      tablaLineas.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(comboUniEditor));
    }
  }

  private void agregarLinea() {
    modeloLineas.addRow(new Object[] { "", "", "1", "0.00", "0.00", "ACT" });
  }

  private void eliminarLinea() {
    int fila = tablaLineas.getSelectedRow();
    if (fila < 0) {
      JOptionPane.showMessageDialog(this, "Seleccione una línea", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    int resp = JOptionPane.showConfirmDialog(this, "¿Eliminar la línea seleccionada?",
        "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (resp == JOptionPane.YES_OPTION) {
      modeloLineas.removeRow(fila);
    }
  }

  private void recalcularFila(int fila) {
    if (fila < 0 || fila >= modeloLineas.getRowCount()) {
      return;
    }
    Object qObj = modeloLineas.getValueAt(fila, 2);
    Object pObj = modeloLineas.getValueAt(fila, 3);
    BigDecimal q = parseBD(String.valueOf(qObj == null ? "" : qObj));
    BigDecimal p = parseBD(String.valueOf(pObj == null ? "" : pObj));
    BigDecimal sub = q.multiply(p);
    modeloLineas.setValueAt(String.format("%.2f", sub), fila, 4);
  }

  private void recalcularTotales() {
    if (cargandoOrden) {
      return;
    }
    BigDecimal subtotal = BigDecimal.ZERO;
    for (int i = 0; i < modeloLineas.getRowCount(); i++) {
      Object v = modeloLineas.getValueAt(i, 4);
      subtotal = subtotal.add(parseBD(String.valueOf(v == null ? "" : v)));
    }
    BigDecimal base = subtotal;
    if (base.compareTo(BigDecimal.ZERO) < 0) {
      base = BigDecimal.ZERO;
    }
    BigDecimal iva = base.multiply(new BigDecimal("0.15"));
    BigDecimal total = base.add(iva);
    txtSubtotal.setText(String.format("%.2f", subtotal));
    txtIva.setText(String.format("%.2f", iva));
    txtTotal.setText(String.format("%.2f", total));
  }

  private void buscar() {
    String numero = "";
    Object ed = comboNumero.getEditor().getItem();
    if (ed != null) {
      numero = ed.toString().trim();
    }
    if (numero.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Ingrese N° de orden", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    try {
      OrdenCompra oc = controlador.buscarPorNumero(numero);
      if (oc == null) {
        JOptionPane.showMessageDialog(this, "No se encontró la orden", "Aviso", JOptionPane.WARNING_MESSAGE);
      } else {
        cargarOrden(oc);
      }
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void cargarOrden(OrdenCompra oc) {
    ocCodigoActual = oc.ocCodigo();
    cargandoOrden = true;
    try {
      comboNumero.setSelectedItem(oc.ocNumero());
      comboEstado.setSelectedItem(oc.ocEstado() == null ? "ABI" : oc.ocEstado());
      seleccionarComboPorCodigo(comboProveedor, oc.provCodigo());
      txtFechaCreacion.setText(oc.ocFecha() == null ? "" : oc.ocFecha().toString().substring(0, 10));
      if (oc.ocFechaEntregaEstimada() != null) {
        txtFechaEntrega.setText(oc.ocFechaEntregaEstimada().toString());
      } else {
        txtFechaEntrega.setText("");
      }
      txtObservacion.setText("");

      modeloLineas.setRowCount(0);
      try {
        for (DetalleOrdenCompra d : controlador.listarDetalle(oc.ocCodigo())) {
          String prodDisplay = productoDisplay.getOrDefault(d.prodCodigo(), d.prodCodigo());
          String uniDisplay = d.uniCodigo() == null ? "" : unidadDisplay.getOrDefault(d.uniCodigo(), d.uniCodigo());
          BigDecimal sub = d.dtocCantidad().multiply(d.dtocPrecioUnitario());
          modeloLineas.addRow(new Object[] {
              prodDisplay, uniDisplay,
              d.dtocCantidad().toPlainString(),
              d.dtocPrecioUnitario().toPlainString(),
              String.format("%.2f", sub),
              d.dtocEstado()
          });
        }
      } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error al cargar detalle: " + e.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
      }
    } finally {
      cargandoOrden = false;
    }

    // Totales oficiales: provienen de la BD (fn_consultar_orden_compra).
    txtSubtotal.setText(formatBD(oc.ocSubtotal()));
    txtDescuento.setText("0.00");
    txtIva.setText(formatBD(oc.ocIva()));
    txtTotal.setText(formatBD(oc.ocTotal()));

    aplicarEstadoBotones(oc.ocEstado());
  }

  /** Habilita/deshabilita acciones según la máquina de estados de la BD. */
  private void aplicarEstadoBotones(String estado) {
    String e = estado == null ? "ABI" : estado.trim().toUpperCase();
    boolean anulada = "ANU".equals(e);
    boolean aprobada = "APR".equals(e);
    btnGuardar.setEnabled(!anulada && !aprobada);
    btnAprobar.setEnabled(!anulada && !aprobada);
    btnAnular.setEnabled(!anulada);
  }

  private void guardar() {
    String provSel = comboProveedor.getSelectedItem() == null ? "" : comboProveedor.getSelectedItem().toString();
    String provCodigo = extraerCodigo(provSel);
    if (provCodigo.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Seleccione proveedor", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    String estado = "ABI";
    // El estado inicial lo fija la BD (sp_crear_orden_compra); la UI no lo cambia.

    BigDecimal subtotal = parseBD(txtSubtotal.getText());
    BigDecimal iva = parseBD(txtIva.getText());
    BigDecimal total = parseBD(txtTotal.getText());

    java.sql.Date fechaEntrega = null;
    String fe = txtFechaEntrega.getText().trim();
    if (!fe.isEmpty()) {
      try {
        fechaEntrega = java.sql.Date.valueOf(fe);
      } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(this, "Fecha de entrega inválida (yyyy-MM-dd)", "Aviso",
            JOptionPane.WARNING_MESSAGE);
        return;
      }
    }

    if (modeloLineas.getRowCount() == 0) {
      JOptionPane.showMessageDialog(this, "Agregue al menos una línea", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }

    List<DetalleOrdenCompra> detalles = new java.util.ArrayList<>();
    for (int i = 0; i < modeloLineas.getRowCount(); i++) {
      String prodCell = String.valueOf(modeloLineas.getValueAt(i, 0));
      String uniCell = String.valueOf(modeloLineas.getValueAt(i, 1));
      String prodCodigo = extraerCodigo(prodCell);
      String uniCodigo = extraerCodigo(uniCell);
      if (prodCodigo.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Línea " + (i + 1) + " incompleta", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }
      BigDecimal q;
      BigDecimal p;
      try {
        q = new BigDecimal(modeloLineas.getValueAt(i, 2).toString().trim().replace(",", "."));
        p = new BigDecimal(modeloLineas.getValueAt(i, 3).toString().trim().replace(",", "."));
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Cantidad/Precio inválido en línea " + (i + 1), "Aviso",
            JOptionPane.WARNING_MESSAGE);
        return;
      }
      String estLinea = String.valueOf(modeloLineas.getValueAt(i, 5));
      if (estLinea == null || estLinea.trim().isEmpty()) {
        estLinea = "ACT";
      }
      detalles.add(new DetalleOrdenCompra(null, null, prodCodigo, uniCodigo.isEmpty() ? null : uniCodigo, q, p,
          estLinea.trim()));
    }

    String numero = "";
    Object ed = comboNumero.getEditor().getItem();
    if (ed != null) {
      numero = ed.toString().trim();
    }

    OrdenCompra orden = new OrdenCompra(
        null, numero, empCodigoSolicita, null, provCodigo, depCodigo,
        new Timestamp(System.currentTimeMillis()), fechaEntrega,
        subtotal, BigDecimal.ZERO, iva, BigDecimal.ZERO, total, estado);

    try {
      String ret = controlador.guardar(orden, detalles);
      JOptionPane.showMessageDialog(this, "Orden guardada. N° " + ret, "Guardado", JOptionPane.INFORMATION_MESSAGE);
      OrdenCompra oc = controlador.buscarPorNumero(ret);
      if (oc != null) {
        cargarOrden(oc);
      }
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void aprobar() {
    if (ocCodigoActual == null) {
      JOptionPane.showMessageDialog(this, "No hay orden cargada", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    try {
      controlador.aprobar(ocCodigoActual);
      OrdenCompra oc = controlador.buscarPorNumero(ocCodigoActual);
      if (oc != null) {
        cargarOrden(oc);
      }
      JOptionPane.showMessageDialog(this, "Orden aprobada", "Aprobado", JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void anular() {
    if (ocCodigoActual == null) {
      JOptionPane.showMessageDialog(this, "No hay orden cargada", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    int resp = JOptionPane.showConfirmDialog(this, "¿Anular la orden?", "Confirmar",
        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (resp != JOptionPane.YES_OPTION) {
      return;
    }
    try {
      controlador.anular(ocCodigoActual);
      OrdenCompra oc = controlador.buscarPorNumero(ocCodigoActual);
      if (oc != null) {
        cargarOrden(oc);
      }
      JOptionPane.showMessageDialog(this, "Orden anulada", "Anulado", JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void seleccionarComboPorCodigo(AppComboBox combo, String codigo) {
    if (codigo == null) {
      return;
    }
    for (int i = 0; i < combo.getItemCount(); i++) {
      String item = combo.getItemAt(i);
      String c = item;
      int idx = item.indexOf(" - ");
      if (idx > 0) {
        c = item.substring(0, idx).trim();
      }
      if (c.equals(codigo)) {
        combo.setSelectedIndex(i);
        return;
      }
    }
    combo.addItem(codigo);
    combo.setSelectedItem(codigo);
  }

  private String extraerCodigo(String s) {
    if (s == null) {
      return "";
    }
    s = s.trim();
    int idx = s.indexOf(" - ");
    if (idx > 0) {
      return s.substring(0, idx).trim();
    }
    return s;
  }

  private BigDecimal parseBD(String s) {
    if (s == null) {
      return BigDecimal.ZERO;
    }
    s = s.trim();
    if (s.isEmpty()) {
      return BigDecimal.ZERO;
    }
    s = s.replace(",", ".");
    try {
      return new BigDecimal(s);
    } catch (NumberFormatException e) {
      return BigDecimal.ZERO;
    }
  }

  private String formatBD(BigDecimal bd) {
    if (bd == null) {
      return "0.00";
    }
    return String.format("%.2f", bd);
  }
}
