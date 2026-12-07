package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.CardLayout;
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
import proyectofinal.Models.DatosOrdenCompra;
import proyectofinal.Models.OrdenCompra;
import proyectofinal.Utils.Estados;
import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.AppButton;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.BuscadorComboBox;
import proyectofinal.Widgets.DatePickerDialog;
import proyectofinal.Widgets.ListadoPanel;
import proyectofinal.Widgets.PanelTitulo;
import proyectofinal.Widgets.TablaUtils;

/**
 * Formulario de Orden de Compra.
 */
public class ComprasFrame extends JPanel {

  private ListadoPanel listado;

  private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 12);
  private static final String[] COLUMNAS = {
      "Eliminar", "Producto", "Cantidad", "Precio Unit.", "Subtotal"
  };

  private final ComprasController controlador = new ComprasController();

  private final AppComboBox comboEstado = new AppComboBox(
      "ABI - Abierto", "APR - Aprobado", "ANU - Anulado");
  private final AppComboBox comboProveedor = new AppComboBox(new String[0]);
  private final AppTextField txtFechaCreacion = new AppTextField(12);
  private final BuscadorComboBox comboBodega = new BuscadorComboBox();
  private final AppTextField txtFechaEntrega = new AppTextField(12);

  private final DefaultTableModel modeloLineas;
  private final JTable tablaLineas;

  private final AppTextField txtSubtotal = new AppTextField(12);
  private final AppTextField txtDescuento = new AppTextField(12);
  private final AppTextField txtIva = new AppTextField(12);
  private final AppTextField txtTotal = new AppTextField(12);

  private final AppButton btnGuardar = new AppButton("Guardar OC", "guardar");

  private String depCodigo;
  private String empCodigoSolicita;
  private String ocCodigoActual;
  private String estadoOriginal = "ABI";
  private String estadoNuevo = "ABI";
  private boolean cargandoOrden;
  private boolean cambiosPendientes;

  private final Map<String, String> productoDisplay = new HashMap<>();
  private final Map<String, String> bodegaDisplay = new HashMap<>();
  private final List<String> opcionesBodega = new java.util.ArrayList<>();
  private final List<String[]> productosDisponibles = new java.util.ArrayList<>();

  public ComprasFrame(MainFrame padre) {
    setBackground(Palette.FONDO);
    setLayout(new CardLayout());

    JPanel formulario = new JPanel(new BorderLayout(8, 8));
    formulario.setBackground(Palette.FONDO);

    PanelTitulo panelTitulo = new PanelTitulo("Compras", Palette.COMPRAS);
    AppButton btnSalir = new AppButton("Salir", "regresar").primario();
    btnSalir.setBackground(Palette.PELIGRO);
    btnSalir.setForeground(Color.WHITE);
    btnSalir.setBorderPainted(false);
    btnSalir.setFocusPainted(false);
    btnSalir.setToolTipText("Volver al listado de compras");
    btnSalir.accion(e -> salirFormulario());
    panelTitulo.addAccion(btnSalir);
    formulario.add(panelTitulo, BorderLayout.NORTH);

    cargarCatalogos();

    modeloLineas = new DefaultTableModel(COLUMNAS, 0) {
      @Override
      public boolean isCellEditable(int fila, int columna) {
        return columna == 0 || columna == 1 || columna == 2;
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
    TablaUtils.estilizar(tablaLineas, -1, false);
    tablaLineas.setRowHeight(28);
    tablaLineas.setSelectionBackground(new Color(220, 235, 252));

    configurarTabla();

    comboEstado.setSelectedItem(opcionEstado("ABI"));
    comboEstado.setEnabled(false);
    cambiosPendientes = false;
    comboEstado.setToolTipText("Seleccione el estado para aprobar o anular la orden");
    comboEstado.accion(e -> cambiarEstado());
    comboProveedor.addActionListener(e -> marcarCambio());
    comboBodega.alSeleccionar(e -> marcarCambio());
    txtFechaCreacion.setText(LocalDate.now().toString());
    txtFechaCreacion.setEditable(false);
    txtFechaEntrega.setEditable(false);
    txtFechaEntrega.setToolTipText("Seleccione la fecha con el calendario");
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
    addG(centro, new JLabel("Estado"), 0, 0, 1, 1, 0, 0, GridBagConstraints.NONE);
    addG(centro, comboEstado, 1, 0, 5, 1, 1.0, 0, GridBagConstraints.HORIZONTAL);

    // Fila 1
    addG(centro, new JLabel("Proveedor"), 0, 1, 1, 1, 0, 0, GridBagConstraints.NONE);
    addG(centro, comboProveedor, 1, 1, 3, 1, 1.0, 0, GridBagConstraints.HORIZONTAL);
    addG(centro, new JLabel("Fecha Creación"), 4, 1, 1, 1, 0, 0, GridBagConstraints.NONE);
    addG(centro, txtFechaCreacion, 5, 1, 1, 1, 0.6, 0, GridBagConstraints.HORIZONTAL);

    // Fila 2
    addG(centro, new JLabel("Bodega Destino"), 0, 2, 1, 1, 0, 0, GridBagConstraints.NONE);
    addG(centro, comboBodega, 1, 2, 3, 1, 1.0, 0, GridBagConstraints.HORIZONTAL);
    addG(centro, new JLabel("Fecha Entrega"), 4, 2, 1, 1, 0, 0, GridBagConstraints.NONE);
    JPanel campoFechaEntrega = new JPanel(new BorderLayout(4, 0));
    campoFechaEntrega.setOpaque(false);
    campoFechaEntrega.add(txtFechaEntrega, BorderLayout.CENTER);
    AppButton btnCalendario = new AppButton("", "calendario", 20);
    btnCalendario.setToolTipText("Seleccionar fecha de entrega");
    btnCalendario.accion(e -> seleccionarFechaEntrega());
    campoFechaEntrega.add(btnCalendario, BorderLayout.EAST);
    addG(centro, campoFechaEntrega, 5, 2, 1, 1, 0.6, 0, GridBagConstraints.HORIZONTAL);

    // Fila 3: productos
    JPanel panelLineas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    panelLineas.setOpaque(false);

    AppButton btnAgregarLinea = new AppButton("Agregar producto", "agregar-linea");
    btnAgregarLinea.setFont(FUENTE);
    btnAgregarLinea.setBackground(Palette.INVENTARIOS);
    btnAgregarLinea.setBorderPainted(false);
    btnAgregarLinea.setFocusPainted(false);
    btnAgregarLinea.setToolTipText("Agregar producto a la orden");
    btnAgregarLinea.accion(e -> agregarLinea());
    panelLineas.add(btnAgregarLinea.build());

    addG(centro, panelLineas, 0, 3, 6, 1, 1.0, 0, GridBagConstraints.HORIZONTAL);

    // Fila 4 tabla de productos
    JScrollPane scroll = TablaUtils.envolverTabla(tablaLineas);
    addG(centro, scroll, 0, 4, 6, 1, 1.0, 1.0, GridBagConstraints.BOTH);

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
    gTot.gridx = 3;
    gTot.gridy = 5;
    gTot.gridwidth = 3;
    gTot.weightx = 0;
    gTot.weighty = 0;
    gTot.fill = GridBagConstraints.NONE;
    gTot.anchor = GridBagConstraints.EAST;
    gTot.insets = new Insets(6, 4, 4, 4);
    centro.add(panelTotales, gTot);

    JPanel panelGuardar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
    panelGuardar.setOpaque(false);
    btnGuardar.setFont(FUENTE);
    btnGuardar.setBackground(Palette.VERDE_OK);
    btnGuardar.setForeground(Color.WHITE);
    btnGuardar.setBorderPainted(false);
    btnGuardar.setFocusPainted(false);
    btnGuardar.setToolTipText("Crear orden de compra");
    btnGuardar.accion(e -> guardar());
    panelGuardar.add(btnGuardar.build());

    GridBagConstraints gGuardar = new GridBagConstraints();
    gGuardar.gridx = 3;
    gGuardar.gridy = 6;
    gGuardar.gridwidth = 3;
    gGuardar.weightx = 1.0;
    gGuardar.fill = GridBagConstraints.HORIZONTAL;
    gGuardar.anchor = GridBagConstraints.EAST;
    gGuardar.insets = new Insets(2, 4, 8, 4);
    centro.add(panelGuardar, gGuardar);

    formulario.add(centro, BorderLayout.CENTER);

    modeloLineas.addTableModelListener(new TableModelListener() {
      @Override
      public void tableChanged(TableModelEvent e) {
        recalcularTotales();
        marcarCambio();
      }
    });

    String[] columnas = { "Anular", "Editar", "Código", "Fecha", "Proveedor", "Subtotal", "IVA", "Total",
        "Estado" };
    int[] anchos = { 70, 70, 90, 130, 200, 100, 90, 100, 100 };
    listado = new ListadoPanel(padre, "Compras", Palette.COMPRAS, columnas, anchos,
        2, 8, new int[] { 5, 6, 7 },
        () -> {
          Map<String, String> proveedores = new HashMap<>();
          for (String[] proveedor : controlador.proveedores()) {
            proveedores.put(proveedor[0], proveedor[1]);
          }

          java.util.List<java.util.Vector<Object>> filas = new java.util.ArrayList<>();
          for (OrdenCompra orden : controlador.listar()) {
            java.util.Vector<Object> fila = new java.util.Vector<>();
            fila.add("");
            fila.add("");
            fila.add(orden.ocCodigo());
            fila.add(orden.ocFecha() == null ? "" : orden.ocFecha().toString());
            fila.add(proveedores.getOrDefault(orden.provCodigo(), orden.provCodigo()));
            fila.add(formatBD(orden.ocSubtotal()));
            fila.add(formatBD(orden.ocIva()));
            fila.add(formatBD(orden.ocTotal()));
            fila.add(Estados.documento(orden.ocEstado()));
            filas.add(fila);
          }
          return filas;
        },
        (id) -> {
          controlador.anular(id);
          return true;
        },
        (id) -> {
          OrdenCompra orden = controlador.buscarPorCodigo(id);
          if (orden != null) {
            cargarOrden(orden);
            mostrarFormulario();
          }
          return false;
        },
        () -> {
          nuevaOrden();
          mostrarFormulario();
          return false;
        });

    add(listado, "lista");
    add(formulario, "formulario");
    ((CardLayout) getLayout()).show(this, "lista");
  }

  private void mostrarListado() {
    listado.recargar();
    ((CardLayout) getLayout()).show(this, "lista");
  }

  private void salirFormulario() {
    if (cambiosPendientes
        && JOptionPane.showConfirmDialog(this, "Hay cambios sin guardar. ¿Desea salir igualmente?",
            "Cambios pendientes", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
      return;
    }
    mostrarListado();
  }

  private void mostrarFormulario() {
    ((CardLayout) getLayout()).show(this, "formulario");
  }

  private void nuevaOrden() {
    ocCodigoActual = null;
    estadoOriginal = "ABI";
    estadoNuevo = "ABI";
    cargandoOrden = true;
    comboEstado.setSelectedItem(opcionEstado("ABI"));
    if (comboProveedor.getItemCount() > 0) {
      comboProveedor.setSelectedIndex(0);
    } else {
      comboProveedor.setSelectedItem(null);
    }
    restaurarOpcionesBodega(null);
    txtFechaCreacion.setText(LocalDate.now().toString());
    txtFechaEntrega.setText("");
    modeloLineas.setRowCount(0);
    txtSubtotal.setText("0.00");
    txtDescuento.setText("0.00");
    txtIva.setText("0.00");
    txtTotal.setText("0.00");
    cargandoOrden = false;
    btnGuardar.setText("Guardar OC");
    btnGuardar.setToolTipText("Crear orden de compra");
    btnGuardar.setEnabled(true);
    comboEstado.setSelectedItem(opcionEstado("ABI"));
    comboEstado.setEnabled(true);
    cambiosPendientes = false;
  }

  private List<String> filtrarBodegas(String texto) {
    String filtro = texto == null ? "" : texto.trim().toLowerCase();
    List<String> resultado = new java.util.ArrayList<>();
    for (String opcion : opcionesBodega) {
      if (opcion.toLowerCase().contains(filtro)) {
        resultado.add(opcion);
      }
    }
    return resultado;
  }

  private void restaurarOpcionesBodega(String codigo) {
    comboBodega.removeAllItems();
    for (String opcion : opcionesBodega) {
      comboBodega.addItem(opcion);
    }
    if (codigo == null || codigo.trim().isEmpty()) {
      comboBodega.getEditor().setItem("");
    } else {
      seleccionarComboPorCodigo(comboBodega, codigo);
    }
  }

  private void seleccionarFechaEntrega() {
    LocalDate inicial;
    try {
      inicial = txtFechaEntrega.getText().trim().isEmpty()
          ? LocalDate.now()
          : LocalDate.parse(txtFechaEntrega.getText().trim());
    } catch (java.time.format.DateTimeParseException e) {
      inicial = LocalDate.now();
    }
    LocalDate fecha = DatePickerDialog.seleccionar(this, inicial);
    if (fecha != null) {
      txtFechaEntrega.setText(fecha.toString());
      marcarCambio();
    }
  }

  private void marcarCambio() {
    if (!cargandoOrden) {
      cambiosPendientes = true;
    }
  }

  private String opcionEstado(String codigo) {
    return codigo + " - " + Estados.documento(codigo);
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
        String opcion = b[0] + " - " + b[1];
        opcionesBodega.add(opcion);
        bodegaDisplay.put(b[0], opcion);
        comboBodega.addItem(opcion);
      }
      comboBodega.buscarCon(this::filtrarBodegas);
      for (String[] pr : controlador.productos()) {
        productosDisponibles.add(pr);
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
      for (String[] pr : productosDisponibles) {
        modeloProd.addElement(pr[0] + " - " + pr[1]);
      }
      JComboBox<String> comboProd = new JComboBox<>(modeloProd);

      // configurar editores después de crear tabla? se hace en configurarTabla con
      // campos
      this.comboProdEditor = comboProd;
    } catch (SQLException e) {
      Mensajes.errorSql(this, "cargar los catálogos de compras", e);
    }
  }

  private JComboBox<String> comboProdEditor;

  private void configurarTabla() {
    for (int i = 0; i < COLUMNAS.length; i++) {
      TableColumn col = tablaLineas.getColumnModel().getColumn(i);
      col.setPreferredWidth(i == 1 ? 240 : (i == 0 ? 44 : 100));
    }
    if (comboProdEditor != null) {
      tablaLineas.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(comboProdEditor));
      comboProdEditor.addActionListener(e -> completarPrecioProducto());
    }
    TablaUtils.instalarColumnaIcono(tablaLineas, 0, "equis", "Eliminar producto", Palette.PELIGRO,
        filaModelo -> modeloLineas.removeRow(filaModelo));
    TableColumn columnaEliminar = tablaLineas.getColumnModel().getColumn(0);
    columnaEliminar.setPreferredWidth(52);
    columnaEliminar.setWidth(52);
    columnaEliminar.setMaxWidth(52);
  }

  private void agregarLinea() {
    if (comboProdEditor == null || comboProdEditor.getItemCount() == 0) {
      JOptionPane.showMessageDialog(this, "No hay productos disponibles para agregar.",
          "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    int fila = modeloLineas.getRowCount();
    modeloLineas.addRow(new Object[] { "", "", "1", "0.00", "0.00" });
    tablaLineas.changeSelection(fila, 1, false, false);
    tablaLineas.editCellAt(fila, 1);
    if (tablaLineas.getEditorComponent() != null) {
      tablaLineas.getEditorComponent().requestFocusInWindow();
    }
  }

  private void completarPrecioProducto() {
    int fila = tablaLineas.getEditingRow();
    Object seleccionado = comboProdEditor.getSelectedItem();
    if (fila < 0 || seleccionado == null) {
      return;
    }
    String codigo = extraerCodigo(seleccionado.toString());
    for (String[] producto : productosDisponibles) {
      if (producto[0].equals(codigo)) {
        modeloLineas.setValueAt(producto[2], fila, 3);
        recalcularFila(fila);
        return;
      }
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

  private void cargarOrden(OrdenCompra oc) {
    ocCodigoActual = oc.ocCodigo();
    cargandoOrden = true;
    try {
      estadoOriginal = oc.ocEstado() == null ? "ABI" : oc.ocEstado().trim().toUpperCase();
      comboEstado.setSelectedItem(opcionEstado(estadoOriginal));
      seleccionarComboPorCodigo(comboProveedor, oc.provCodigo());
      restaurarOpcionesBodega(null);
      txtFechaEntrega.setText("");
      try {
        DatosOrdenCompra datos = controlador.datosComplementarios(oc.ocCodigo());
        if (datos != null) {
          restaurarOpcionesBodega(datos.bodegaCodigo());
          txtFechaEntrega.setText(datos.fechaEntrega() == null ? "" : datos.fechaEntrega().toString());
        }
      } catch (SQLException e) {
        Mensajes.errorSql(this, "cargar la bodega y fecha de entrega", e);
      }
      txtFechaCreacion.setText(oc.ocFecha() == null ? "" : oc.ocFecha().toString().substring(0, 10));

      modeloLineas.setRowCount(0);
      try {
        for (DetalleOrdenCompra d : controlador.listarDetalle(oc.ocCodigo())) {
          String prodDisplay = productoDisplay.getOrDefault(d.prodCodigo(), d.prodCodigo());
          BigDecimal sub = d.dtocCantidad().multiply(d.dtocPrecioUnitario());
          modeloLineas.addRow(new Object[] {
              "", prodDisplay,
              d.dtocCantidad().toPlainString(),
              d.dtocPrecioUnitario().toPlainString(),
              String.format("%.2f", sub)
          });
        }
      } catch (SQLException e) {
        Mensajes.errorSql(this, "cargar los productos de la orden", e);
      }
    } finally {
      cargandoOrden = false;
    }
    cambiosPendientes = false;

    // Totales oficiales: provienen de la BD (fn_consultar_orden_compra).
    txtSubtotal.setText(formatBD(oc.ocSubtotal()));
    txtDescuento.setText("0.00");
    txtIva.setText(formatBD(oc.ocIva()));
    txtTotal.setText(formatBD(oc.ocTotal()));

    aplicarEstadoControles(oc.ocEstado());
  }

  /** Habilita la selección de transición solo para órdenes abiertas. */
  private void aplicarEstadoControles(String estado) {
    String e = estado == null ? "ABI" : estado.trim().toUpperCase();
    boolean anulada = "ANU".equals(e);
    boolean aprobada = "APR".equals(e);
    btnGuardar.setText("Guardar cambios");
    btnGuardar.setToolTipText("Guardar cambios en la orden de compra");
    btnGuardar.setEnabled(!anulada && !aprobada);
    comboEstado.setEnabled("ABI".equals(e));
  }

  private void guardar() {
    String provSel = comboProveedor.getSelectedItem() == null ? "" : comboProveedor.getSelectedItem().toString();
    String provCodigo = extraerCodigo(provSel);
    if (provCodigo.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Seleccione proveedor", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    Object bodegaSeleccionada = comboBodega.getEditor().getItem();
    String bodegaCodigo = extraerCodigo(bodegaSeleccionada == null ? "" : bodegaSeleccionada.toString());
    if (!bodegaDisplay.containsKey(bodegaCodigo)) {
      JOptionPane.showMessageDialog(this, "Seleccione una bodega de la lista.", "Aviso",
          JOptionPane.WARNING_MESSAGE);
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
      String prodCell = String.valueOf(modeloLineas.getValueAt(i, 1));
      String prodCodigo = extraerCodigo(prodCell);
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
      detalles.add(new DetalleOrdenCompra(null, null, prodCodigo, null, q, p, "ABI"));
    }

    OrdenCompra orden = new OrdenCompra(
        null, null, empCodigoSolicita, null, provCodigo, depCodigo,
        new Timestamp(System.currentTimeMillis()), fechaEntrega,
        subtotal, BigDecimal.ZERO, iva, BigDecimal.ZERO, total, estado);

    try {
      boolean edicion = ocCodigoActual != null;
      String ret;
      if (edicion) {
        ret = ocCodigoActual;
        controlador.actualizar(ret, orden, detalles, bodegaCodigo);
      } else {
        ret = controlador.guardar(orden, detalles, bodegaCodigo, estadoNuevo);
      }
      JOptionPane.showMessageDialog(this,
          edicion ? "Orden actualizada." : "Orden guardada. N° " + ret,
          edicion ? "Actualizada" : "Guardado", JOptionPane.INFORMATION_MESSAGE);
      OrdenCompra oc = controlador.buscarPorCodigo(ret);
      if (oc != null) {
        cargarOrden(oc);
      }
      if (edicion) {
        mostrarListado();
      }
    } catch (SQLException e) {
      Mensajes.errorSql(this, "guardar la orden de compra", e);
    }
  }

  private void cambiarEstado() {
    if (cargandoOrden) {
      return;
    }
    String seleccionado = comboEstado.getSelectedItem() == null
        ? estadoOriginal
        : extraerCodigo(comboEstado.getSelectedItem().toString());
    if (ocCodigoActual == null) {
      estadoNuevo = seleccionado;
      if (!"ABI".equals(seleccionado)) {
        marcarCambio();
      }
      return;
    }
    if (seleccionado.equals(estadoOriginal)) {
      return;
    }
    if (cambiosPendientes) {
      comboEstado.setSelectedItem(opcionEstado(estadoOriginal));
      JOptionPane.showMessageDialog(this, "Guarde los cambios de la orden antes de modificar su estado.",
          "Cambios pendientes", JOptionPane.WARNING_MESSAGE);
      return;
    }
    if (!"ABI".equals(estadoOriginal)) {
      comboEstado.setSelectedItem(opcionEstado(estadoOriginal));
      return;
    }
    String confirmacion;
    if ("APR".equals(seleccionado)) {
      confirmacion = "¿Aprobar la orden? Esta acción actualizará el inventario.";
    } else if ("ANU".equals(seleccionado)) {
      confirmacion = "¿Anular la orden?";
    } else {
      comboEstado.setSelectedItem(opcionEstado(estadoOriginal));
      return;
    }
    if (JOptionPane.showConfirmDialog(this, confirmacion, "Confirmar",
        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
      comboEstado.setSelectedItem(opcionEstado(estadoOriginal));
      return;
    }
    try {
      if ("APR".equals(seleccionado)) {
        controlador.aprobar(ocCodigoActual);
      } else {
        controlador.anular(ocCodigoActual);
      }
    } catch (SQLException e) {
      comboEstado.setSelectedItem(opcionEstado(estadoOriginal));
      Mensajes.errorSql(this, "cambiar el estado de la orden de compra", e);
      return;
    }

    try {
      OrdenCompra oc = controlador.buscarPorCodigo(ocCodigoActual);
      if (oc != null) {
        cargarOrden(oc);
      } else {
        JOptionPane.showMessageDialog(this, "El estado cambió, pero no se encontró la orden para actualizar la vista.",
            "Error", JOptionPane.ERROR_MESSAGE);
        return;
      }
      JOptionPane.showMessageDialog(this,
          "Orden " + ("APR".equals(seleccionado) ? "aprobada" : "anulada") + ".",
          "Estado actualizado", JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      Mensajes.errorSql(this, "actualizar la vista de la orden",
          "El estado se guardó, pero no se pudo actualizar la pantalla. Vuelva a abrir la orden.", e);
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
