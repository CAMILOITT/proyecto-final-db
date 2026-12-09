package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Controladores.FacturasController;
import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Models.DetalleFactura;
import proyectofinal.Models.Factura;
import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Validaciones;
import proyectofinal.Widgets.Actualizable;
import proyectofinal.Widgets.AppButton;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.CampoFecha;
import proyectofinal.Widgets.BuscadorComboBox;
import proyectofinal.Widgets.DialogoVistaPreviaImpresion;
import proyectofinal.Widgets.FiltrosEstadoFechaPanel;
import proyectofinal.Widgets.ListadoPanel;
import proyectofinal.Widgets.PanelTitulo;
import proyectofinal.Widgets.TablaUtils;
import proyectofinal.impresion.FacturaDocumentoImprimible;
import proyectofinal.impresion.TicketFormatter;

public class FacturasFrame extends JPanel implements Actualizable {

  private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 12);
  private static final String[] COLUMNAS = {
      "Quitar", "Código", "Producto", "Unidad", "Stock Disp.", "Cantidad",
      "Precio Unit.", "IVA %", "Subtotal"
  };

  private final FacturasController controlador = new FacturasController();
  private final MainFrame padre;
  private ListadoPanel listado;

  private final BuscadorComboBox comboBuscar = new BuscadorComboBox();
  private final AppTextField txtCodigo = new AppTextField(12);
  private final CampoFecha txtFecha = new CampoFecha();
  private final AppComboBox comboCliente = new AppComboBox(new String[0]);
  private final AppTextField txtRuc = new AppTextField(14);
  private final AppTextField txtDireccion = new AppTextField(30);
  private final AppTextField txtTelefono = new AppTextField(14);
  private final AppTextField txtCiudad = new AppTextField(14);
  private final AppComboBox comboFormaPago = new AppComboBox(new String[0]);
  private final AppTextField txtVendedor = new AppTextField(14);
  private final AppTextField txtEstado = new AppTextField(6);
  private final AppTextField txtDescripcion = new AppTextField(40);

  private DefaultTableModel modeloDetalle;
  private JTable tablaDetalle;

  private final AppComboBox comboProducto = new AppComboBox(new String[0]);
  private final AppTextField txtCantidad = new AppTextField(6);

  private final JLabel lblSub15 = new JLabel("Subtotal 15%: $0.00");
  private final JLabel lblSub0 = new JLabel("Subtotal 0%: $0.00");
  private final JLabel lblDescuento = new JLabel("Descuento: $0.00");
  private final JLabel lblIva = new JLabel("IVA 15%: $0.00");
  private final JLabel lblTotal = new JLabel("TOTAL A PAGAR: $0.00");

  private final AppButton btnGuardar = new AppButton("Guardar", "guardar");
  private final AppButton btnAprobar = new AppButton("Aprobar", "aprobar");
  private final AppButton btnAnular = new AppButton("Anular", "anular");

  private String usuarioActual;
  private String facturaActual;
  private boolean esNuevo = true;
  private EstadoDocumento estadoActual = EstadoDocumento.ABIERTO;

  private List<String[]> clientesData = new ArrayList<>();
  private List<String[]> productosData = new ArrayList<>();
  private List<String[]> formasPagoData = new ArrayList<>();

  public FacturasFrame(MainFrame padre) {
    this.padre = padre;
    setBackground(Palette.FONDO);
    setLayout(new CardLayout());

    JPanel formulario = new JPanel(new BorderLayout(8, 8));
    formulario.setBackground(Palette.FONDO);
    formulario.setBorder(new EmptyBorder(8, 8, 8, 8));

    JPanel norte = new JPanel(new BorderLayout(0, 4));
    norte.setOpaque(false);
    norte.add(new PanelTitulo("Facturas", Palette.VENTAS), BorderLayout.NORTH);
    norte.add(crearBarraSuperior(), BorderLayout.CENTER);
    formulario.add(norte, BorderLayout.NORTH);

    JPanel centro = new JPanel(new BorderLayout(8, 8));
    centro.setOpaque(false);
    centro.add(crearCabecera(), BorderLayout.NORTH);
    centro.add(crearDetalle(), BorderLayout.CENTER);
    formulario.add(centro, BorderLayout.CENTER);

    formulario.add(crearPie(), BorderLayout.SOUTH);

    txtCodigo.setEditable(false);
    txtRuc.setEditable(false);
    txtDireccion.setEditable(false);
    txtTelefono.setEditable(false);
    txtCiudad.setEditable(false);
    txtVendedor.setEditable(false);
    txtEstado.setEditable(false);
    txtFecha.setText(LocalDate.now().toString());

    cargarCatalogos();
    comboBuscar.buscarCon(texto -> {
      try { return controlador.buscarCodigos(texto); } catch (SQLException e) { return List.of(); }
    }).alSeleccionar(e -> buscar());
    comboBuscar.setPreferredSize(new java.awt.Dimension(180, 26));
    comboBuscar.consultarAhora();
    try {
      usuarioActual = controlador.usuarioActivo();
    } catch (SQLException e) {
      usuarioActual = "";
    }
    txtVendedor.setText(usuarioActual == null ? "" : usuarioActual);

    comboCliente.accion(e -> autocompletarCliente());
    nuevo();

    listado = crearListado();
    add(listado, "lista");
    add(formulario, "formulario");
    ((CardLayout) getLayout()).show(this, "lista");
  }

  private JPanel crearBarraSuperior() {
    JPanel barra = new JPanel(new BorderLayout(8, 0));
    barra.setOpaque(false);

    JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    izq.setOpaque(false);
    izq.add(comboBuscar);
    barra.add(izq, BorderLayout.WEST);

    JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    der.setOpaque(false);
    AppButton btnNuevo = new AppButton("Nuevo", "mas");
    btnNuevo.setFont(FUENTE);
    btnNuevo.setBackground(Palette.INVENTARIOS);
    btnNuevo.setBorderPainted(false);
    btnNuevo.setFocusPainted(false);
    btnNuevo.accion(e -> mostrarNuevo());
    der.add(btnNuevo.build());

    AppButton btnListado = new AppButton("Listado", "cuadricula");
    btnListado.accion(e -> mostrarListado());
    der.add(btnListado.build());

    btnGuardar.setFont(FUENTE);
    btnGuardar.setBackground(Palette.COMPRAS);
    btnGuardar.setBorderPainted(false);
    btnGuardar.setFocusPainted(false);
    btnGuardar.accion(e -> guardar());
    der.add(btnGuardar.build());

    btnAprobar.setFont(FUENTE);
    btnAprobar.setBackground(Palette.INVENTARIOS);
    btnAprobar.setBorderPainted(false);
    btnAprobar.setFocusPainted(false);
    btnAprobar.accion(e -> aprobar());
    der.add(btnAprobar.build());

    btnAnular.setFont(FUENTE);
    btnAnular.setBackground(Palette.CONTABILIDAD);
    btnAnular.setBorderPainted(false);
    btnAnular.setFocusPainted(false);
    btnAnular.accion(e -> anular());
    der.add(btnAnular.build());

    AppButton btnImprimir = new AppButton("Imprimir", "imprimir");
    btnImprimir.setFont(FUENTE);
    btnImprimir.setBackground(Palette.COMPRAS);
    btnImprimir.setBorderPainted(false);
    btnImprimir.setFocusPainted(false);
    btnImprimir.tooltip("Vista previa e impresión del ticket de la factura");
    btnImprimir.accion(e -> imprimir());
    der.add(btnImprimir.build());

    barra.add(der, BorderLayout.EAST);
    return barra;
  }

  private ListadoPanel crearListado() {
    String[] columnas = {
        "Anular", "Editar", "Código", "Fecha", "Cliente", "Forma de pago", "Descripción",
        "Subtotal", "IVA", "Total", "Estado"
    };
    int[] anchos = { 70, 70, 100, 120, 180, 130, 240, 100, 90, 100, 80 };
    ListadoPanel panel = new ListadoPanel(padre, "Facturas", Palette.VENTAS, columnas, anchos,
        2, 10, new int[] { 7, 8, 9 },
        () -> {
          List<Vector<Object>> filas = new ArrayList<>();
          for (Object[] factura : controlador.listar()) {
            java.sql.Timestamp fecha = (java.sql.Timestamp) factura[1];
            filas.add(new Vector<>(java.util.Arrays.asList(
                "", "", factura[0],
                fecha == null ? "" : fecha.toLocalDateTime().toLocalDate().toString(),
                factura[2], factura[3], factura[4], factura[5], factura[6], factura[7], factura[8])));
          }
          return filas;
        },
        id -> {
          controlador.anular(id);
          return true;
        },
        id -> {
          Factura factura = controlador.buscarPorId(id);
          if (factura != null) {
            cargarFactura(factura);
            mostrarFormulario();
          }
          return false;
        },
        () -> {
          mostrarNuevo();
          return false;
        });
    FiltrosEstadoFechaPanel filtros = new FiltrosEstadoFechaPanel(
        new String[] { "ACT - Activa", "ABI - Abierta", "APR - Aprobada", "ANU - Anulada" },
        9, 3, 3, panel::filtrar);
    panel.agregarPanelFiltros(filtros);
    panel.setFiltro(filtros::coincide);
    return panel;
  }

  private void mostrarListado() {
    listado.recargar();
    ((CardLayout) getLayout()).show(this, "lista");
  }

  private void mostrarFormulario() {
    ((CardLayout) getLayout()).show(this, "formulario");
  }

  private void mostrarNuevo() {
    nuevo();
    mostrarFormulario();
  }

  private JPanel crearCabecera() {
    JPanel cab = new JPanel(new GridBagLayout());
    cab.setBackground(Color.WHITE);
    cab.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Palette.BORDE_SUAVE),
        "CABECERA", TitledBorder.LEFT, TitledBorder.TOP, FUENTE.deriveFont(Font.BOLD), Palette.TITULO));

    GridBagConstraints g = new GridBagConstraints();
    g.insets = new Insets(4, 6, 4, 6);
    g.anchor = GridBagConstraints.WEST;

    g.gridx = 0;
    g.gridy = 0;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("N° Factura:"), g);
    g.gridx = 1;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(txtCodigo, g);

    g.gridx = 2;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Fecha:"), g);
    g.gridx = 3;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(txtFecha, g);

    g.gridx = 4;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Estado:"), g);
    g.gridx = 5;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.1;
    cab.add(txtEstado, g);

    g.gridx = 0;
    g.gridy = 1;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Cliente:"), g);
    g.gridx = 1;
    g.gridwidth = 3;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.6;
    cab.add(comboCliente, g);
    g.gridwidth = 1;

    g.gridx = 4;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("RUC/Cédula:"), g);
    g.gridx = 5;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(txtRuc, g);

    g.gridx = 0;
    g.gridy = 2;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Dirección:"), g);
    g.gridx = 1;
    g.gridwidth = 3;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.6;
    cab.add(txtDireccion, g);
    g.gridwidth = 1;

    g.gridx = 4;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Teléfono:"), g);
    g.gridx = 5;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(txtTelefono, g);

    g.gridx = 0;
    g.gridy = 3;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Ciudad:"), g);
    g.gridx = 1;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(txtCiudad, g);

    g.gridx = 2;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Forma Pago:"), g);
    g.gridx = 3;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(comboFormaPago, g);

    g.gridx = 4;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Vendedor:"), g);
    g.gridx = 5;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(txtVendedor, g);

    g.gridx = 0;
    g.gridy = 4;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Descripción:"), g);
    g.gridx = 1;
    g.gridwidth = 5;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 1.0;
    cab.add(txtDescripcion, g);
    g.gridwidth = 1;

    return cab;
  }

  private JPanel crearDetalle() {
    JPanel panel = new JPanel(new BorderLayout(4, 4));
    panel.setOpaque(false);
    panel.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Palette.BORDE_SUAVE),
        "DETALLE", TitledBorder.LEFT, TitledBorder.TOP, FUENTE.deriveFont(Font.BOLD), Palette.TITULO));

    JPanel insercion = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    insercion.setOpaque(false);
    insercion.add(new JLabel("Producto:"));
    comboProducto.setPreferredSize(new java.awt.Dimension(360, 26));
    insercion.add(comboProducto);
    insercion.add(new JLabel("Cant:"));
    insercion.add(txtCantidad);
    AppButton btnAgregar = new AppButton("Agregar", "agregar-linea");
    btnAgregar.setFont(FUENTE);
    btnAgregar.setBackground(Palette.INVENTARIOS);
    btnAgregar.setBorderPainted(false);
    btnAgregar.setFocusPainted(false);
    btnAgregar.accion(e -> agregarLinea());
    insercion.add(btnAgregar.build());
    panel.add(insercion, BorderLayout.NORTH);

    modeloDetalle = new DefaultTableModel(COLUMNAS, 0) {
      @Override
      public boolean isCellEditable(int fila, int columna) {
        return columna == 0 || columna == 5;
      }

      @Override
      public void setValueAt(Object valor, int fila, int columna) {
        super.setValueAt(valor, fila, columna);
        if (columna == 5)
          recalcularFila(fila);
      }
    };
    tablaDetalle = new JTable(modeloDetalle);
    tablaDetalle.setFont(FUENTE);
    TablaUtils.estilizar(tablaDetalle, -1, false);
    tablaDetalle.setRowHeight(28);

    for (int i = 0; i < COLUMNAS.length; i++) {
      javax.swing.table.TableColumn col = tablaDetalle.getColumnModel().getColumn(i);
      col.setPreferredWidth(i == 0 ? 60 : (i == 2 ? 180 : 85));
    }
    TablaUtils.instalarColumnaQuitar(tablaDetalle, modeloDetalle, this::recalcularTotales);

    JScrollPane scroll = TablaUtils.envolverTabla(tablaDetalle);
    panel.add(scroll, BorderLayout.CENTER);
    return panel;
  }

  private JPanel crearPie() {
    JPanel pie = new JPanel(new GridBagLayout());
    pie.setOpaque(false);
    GridBagConstraints g = new GridBagConstraints();
    g.insets = new Insets(2, 8, 2, 8);
    g.anchor = GridBagConstraints.EAST;
    g.gridx = 0;
    g.gridy = 0;
    g.fill = GridBagConstraints.NONE;
    pie.add(lblSub15, g);
    g.gridy = 1;
    pie.add(lblSub0, g);
    g.gridy = 2;
    pie.add(lblDescuento, g);
    g.gridy = 3;
    pie.add(lblIva, g);
    g.gridy = 4;
    lblTotal.setFont(FUENTE.deriveFont(Font.BOLD, 14f));
    pie.add(lblTotal, g);
    return pie;
  }

  private void cargarCatalogos() {
    Object clienteSel = comboCliente.getSelectedItem();
    Object formaSel = comboFormaPago.getSelectedItem();
    Object productoSel = comboProducto.getSelectedItem();
    try {
      comboFormaPago.removeAllItems();
      comboCliente.removeAllItems();
      comboProducto.removeAllItems();

      formasPagoData = controlador.formasPago();
      for (String[] formaPago : formasPagoData)
        comboFormaPago.addItem(formaPago[1]);

      clientesData = controlador.clientesParaCombo();
      for (String[] c : clientesData)
        comboCliente.addItem(c[0] + " - " + c[1]);

      productosData = controlador.productosParaCombo();
      for (String[] p : productosData) {
        comboProducto.addItem(p[0] + " - " + p[1] + " (Stock: " + p[3] + ", $" + p[4] + ")");
      }

      if (formaSel != null) comboFormaPago.setSelectedItem(formaSel);
      if (clienteSel != null) comboCliente.setSelectedItem(clienteSel);
      if (productoSel != null) comboProducto.setSelectedItem(productoSel);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "No se pudo cargar catálogos: " + e.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void autocompletarCliente() {
    Object sel = comboCliente.getSelectedItem();
    if (sel == null)
      return;
    String id = sel.toString();
    int idx = id.indexOf(" - ");
    if (idx > 0)
      id = id.substring(0, idx).trim();
    for (String[] c : clientesData) {
      if (c[0].equals(id)) {
        txtRuc.setText(c[2]);
        txtDireccion.setText(c[3]);
        txtTelefono.setText(c[4]);
        txtCiudad.setText(c[6]);
        break;
      }
    }
  }

  private void aplicarEstado(EstadoDocumento estado) {
    estadoActual = estado == null ? EstadoDocumento.ABIERTO : estado;
    txtEstado.setText(estadoActual.getCodigo());
    boolean anulada = estadoActual == EstadoDocumento.ANULADO;
    boolean aprobada = estadoActual == EstadoDocumento.APROBADO;
    btnGuardar.setEnabled(!anulada);
    btnAprobar.setEnabled(!anulada && !aprobada);
    btnAnular.setEnabled(!anulada);
  }

  @Override
  public void alMostrar() {
    cargarCatalogos();
    listado.recargar();
  }

  private void nuevo() {
    cargarCatalogos();
    try {
      facturaActual = controlador.generarCodigo();
    } catch (SQLException e) {
      facturaActual = "FAC000001";
    }
    esNuevo = true;
    txtCodigo.setText(facturaActual);
    txtFecha.setText(LocalDate.now().toString());
    txtDescripcion.setText("");
    txtRuc.setText("");
    txtDireccion.setText("");
    txtTelefono.setText("");
    txtCiudad.setText("");
    txtVendedor.setText(usuarioActual == null ? "" : usuarioActual);
    if (comboCliente.getItemCount() > 0) comboCliente.setSelectedIndex(0);
    if (comboFormaPago.getItemCount() > 0) comboFormaPago.setSelectedIndex(0);
    modeloDetalle.setRowCount(0);
    recalcularTotales();
    aplicarEstado(EstadoDocumento.ABIERTO);
  }

  private void buscar() {
    Object seleccionado = comboBuscar.getSelectedItem();
    String numero = seleccionado == null ? "" : seleccionado.toString().trim();
    if (numero.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Ingrese código de factura", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    try {
      Factura f = controlador.buscarPorId(numero);
      if (f == null) {
        JOptionPane.showMessageDialog(this, "No se encontró la factura", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }
      cargarFactura(f);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void cargarFactura(Factura f) {
    facturaActual = f.id();
    esNuevo = false;
    txtCodigo.setText(f.id());
    txtFecha.setText(f.fechaHora() == null ? "" : f.fechaHora().toString().substring(0, 10));
    txtDescripcion.setText(f.descripcion() == null ? "" : f.descripcion());
    comboFormaPago.setSelectedIndex(-1);
    if (f.idFormaPago() != null) {
      for (int i = 0; i < formasPagoData.size(); i++) {
        if (formasPagoData.get(i)[0].equals(f.idFormaPago())) {
          comboFormaPago.setSelectedIndex(i);
          break;
        }
      }
    }
    // seleccionar cliente
    for (int i = 0; i < comboCliente.getItemCount(); i++) {
      String item = comboCliente.getItemAt(i);
      String id = item;
      int idx = item.indexOf(" - ");
      if (idx > 0)
        id = item.substring(0, idx).trim();
      if (id.equals(f.idCliente())) {
        comboCliente.setSelectedIndex(i);
        break;
      }
    }
    autocompletarCliente();

    modeloDetalle.setRowCount(0);
    try {
      for (Object[] d : controlador.listarDetalleConProducto(f.id())) {
        int stock = (Integer) d[3];
        BigDecimal precio = (BigDecimal) d[4];
        boolean grava = (Boolean) d[5];
        int cant = (Integer) d[6];
        BigDecimal sub = precio.multiply(new BigDecimal(cant));
        modeloDetalle.addRow(new Object[] { "", d[0], d[1], d[2], stock, cant,
            precio.toPlainString(), grava ? "15%" : "0%", String.format("%.2f", sub) });
      }
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error al cargar detalle: " + e.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }
    recalcularTotales();
    aplicarEstado(f.estado());
  }

  private void agregarLinea() {
    Object sel = comboProducto.getSelectedItem();
    if (sel == null)
      return;
    String item = sel.toString();
    String idProd = item;
    int idx = item.indexOf(" - ");
    if (idx > 0)
      idProd = item.substring(0, idx).trim();

    String desc = "", um = "", stockStr = "0", precioStr = "0", grava = "0";
    for (String[] p : productosData) {
      if (p[0].equals(idProd)) {
        desc = p[1];
        um = p[2];
        stockStr = p[3];
        precioStr = p[4];
        grava = p[5];
        break;
      }
    }
    int stock = 0;
    try {
      stock = Integer.parseInt(stockStr);
    } catch (Exception ignored) {
    }
    String textoCantidad = txtCantidad.getText().trim();
    String errorCantidad = Validaciones.requerido(textoCantidad, "Cantidad");
    if (errorCantidad != null) {
      JOptionPane.showMessageDialog(this, errorCantidad, "Aviso", JOptionPane.WARNING_MESSAGE);
      txtCantidad.requestFocusInWindow();
      return;
    }
    int cant;
    try {
      cant = Integer.parseInt(textoCantidad);
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "El campo Cantidad debe ser un número entero.",
          "Aviso", JOptionPane.WARNING_MESSAGE);
      txtCantidad.requestFocusInWindow();
      return;
    }
    if (cant <= 0) {
      JOptionPane.showMessageDialog(this, "Cantidad inválida", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    if (cant > stock) {
      JOptionPane.showMessageDialog(this, "Cantidad mayor al stock disponible (" + stock + ")", "Aviso",
          JOptionPane.WARNING_MESSAGE);
      return;
    }
    BigDecimal precio = new BigDecimal(precioStr.replace(",", "."));
    BigDecimal sub = precio.multiply(new BigDecimal(cant));
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      if (String.valueOf(modeloDetalle.getValueAt(i, 1)).equals(idProd)) {
        int existente = 0;
        try {
          existente = Integer.parseInt(String.valueOf(modeloDetalle.getValueAt(i, 5)).trim());
        } catch (Exception ignored) {
        }
        int nuevo = existente + cant;
        if (nuevo > stock) {
          JOptionPane.showMessageDialog(this, "Cantidad mayor al stock disponible (" + stock + ")", "Aviso",
              JOptionPane.WARNING_MESSAGE);
          return;
        }
        modeloDetalle.setValueAt(nuevo, i, 5);
        recalcularFila(i);
        recalcularTotales();
        return;
      }
    }
    modeloDetalle.addRow(new Object[] { "", idProd, desc, um, stock, cant,
        precio.toPlainString(), "1".equals(grava) ? "15%" : "0%", String.format("%.2f", sub) });
    recalcularTotales();
  }

  private void recalcularFila(int fila) {
    if (fila < 0 || fila >= modeloDetalle.getRowCount())
      return;
    int stock = 0;
    try {
      stock = Integer.parseInt(String.valueOf(modeloDetalle.getValueAt(fila, 4)));
    } catch (Exception ignored) {
    }
    int q = 0;
    try {
      q = Integer.parseInt(String.valueOf(modeloDetalle.getValueAt(fila, 5)).trim());
    } catch (Exception ignored) {
    }
    if (q > stock) {
      JOptionPane.showMessageDialog(this, "Cantidad mayor al stock disponible", "Aviso", JOptionPane.WARNING_MESSAGE);
      q = stock;
      modeloDetalle.setValueAt(q, fila, 5);
    }
    if (q <= 0) {
      q = 1;
      modeloDetalle.setValueAt(q, fila, 5);
    }
    BigDecimal precio = parseBD(String.valueOf(modeloDetalle.getValueAt(fila, 6)));
    BigDecimal sub = precio.multiply(new BigDecimal(q));
    modeloDetalle.setValueAt(stock, fila, 4);
    modeloDetalle.setValueAt(String.format("%.2f", sub), fila, 8);
  }

  private void recalcularTotales() {
    BigDecimal sub15 = BigDecimal.ZERO;
    BigDecimal sub0 = BigDecimal.ZERO;
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      BigDecimal sub = parseBD(String.valueOf(modeloDetalle.getValueAt(i, 8)));
      String iva = String.valueOf(modeloDetalle.getValueAt(i, 7));
      if (iva.startsWith("15"))
        sub15 = sub15.add(sub);
      else
        sub0 = sub0.add(sub);
    }
    BigDecimal descuento = parseBD("0");
    BigDecimal iva = sub15.multiply(new BigDecimal("0.15"));
    BigDecimal total = sub15.add(sub0).subtract(descuento).add(iva);
    lblSub15.setText("Subtotal 15%: $" + String.format("%.2f", sub15));
    lblSub0.setText("Subtotal 0%: $" + String.format("%.2f", sub0));
    lblDescuento.setText("Descuento: $" + String.format("%.2f", descuento));
    lblIva.setText("IVA 15%: $" + String.format("%.2f", iva));
    lblTotal.setText("TOTAL A PAGAR: $" + String.format("%.2f", total));
  }

  private void guardar() {
    if (estadoActual == EstadoDocumento.ANULADO) {
      JOptionPane.showMessageDialog(this, "La factura está anulada y no se puede guardar.", "Aviso",
          JOptionPane.WARNING_MESSAGE);
      return;
    }
    Object cliSel = comboCliente.getSelectedItem();
    if (cliSel == null) {
      JOptionPane.showMessageDialog(this, "Seleccione un cliente", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    String idCliente = cliSel.toString();
    int idx = idCliente.indexOf(" - ");
    if (idx > 0)
      idCliente = idCliente.substring(0, idx).trim();

    if (modeloDetalle.getRowCount() == 0) {
      JOptionPane.showMessageDialog(this, "Agregue al menos una línea", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }

    BigDecimal sub15 = BigDecimal.ZERO, sub0 = BigDecimal.ZERO;
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      BigDecimal sub = parseBD(String.valueOf(modeloDetalle.getValueAt(i, 8)));
      String ivaTxt = String.valueOf(modeloDetalle.getValueAt(i, 7));
      if (ivaTxt.startsWith("15"))
        sub15 = sub15.add(sub);
      else
        sub0 = sub0.add(sub);
    }
    BigDecimal descuento = BigDecimal.ZERO;
    BigDecimal iva = sub15.multiply(new BigDecimal("0.15"));
    BigDecimal subtotal = sub15.add(sub0).subtract(descuento);

    String idFormaPago = idFormaPagoSeleccionada();
    if (idFormaPago.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Seleccione una forma de pago", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    String desc = txtDescripcion.getText().trim();

    Timestamp fecha;
    try {
      fecha = Timestamp.valueOf(txtFecha.getText().trim() + " 00:00:00");
    } catch (Exception e) {
      JOptionPane.showMessageDialog(this, "Fecha inválida (yyyy-MM-dd)", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }

    EstadoDocumento estadoGuardar = (!esNuevo && estadoActual == EstadoDocumento.APROBADO)
        ? EstadoDocumento.APROBADO
        : EstadoDocumento.ABIERTO;

    List<DetalleFactura> detalles = new ArrayList<>();
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      String prod = String.valueOf(modeloDetalle.getValueAt(i, 1));
      int cant = 0;
      try {
        cant = Integer.parseInt(String.valueOf(modeloDetalle.getValueAt(i, 5)).trim());
      } catch (Exception ignored) {
      }
      if (cant <= 0) {
        JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor que cero.", "Aviso",
            JOptionPane.WARNING_MESSAGE);
        return;
      }
      BigDecimal valor = parseBD(String.valueOf(modeloDetalle.getValueAt(i, 6)));
      detalles.add(new DetalleFactura(facturaActual, prod, cant, valor, estadoGuardar));
    }

    Factura factura = new Factura(facturaActual, idCliente, null, idFormaPago,
        desc, fecha, subtotal, iva, estadoGuardar);
    try {
      controlador.guardar(factura, detalles);
      esNuevo = false;
      aplicarEstado(estadoGuardar);
      cargarCatalogos();
      listado.recargar();
      JOptionPane.showMessageDialog(this, "Factura guardada. N° " + facturaActual, "Guardado",
          JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage(), "Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private void aprobar() {
    if (facturaActual == null || esNuevo) {
      JOptionPane.showMessageDialog(this, "Guarde la factura antes de aprobarla.", "Aviso",
          JOptionPane.WARNING_MESSAGE);
      return;
    }
    if (estadoActual == EstadoDocumento.APROBADO) {
      JOptionPane.showMessageDialog(this, "La factura ya está aprobada.", "Aviso",
          JOptionPane.WARNING_MESSAGE);
      return;
    }
    int resp = JOptionPane.showConfirmDialog(this, "¿Aprobar/facturar? Esto descontará el stock y generará la entrega.",
        "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (resp != JOptionPane.YES_OPTION)
      return;
    try {
      controlador.aprobar(facturaActual);
      Factura f = controlador.buscarPorId(facturaActual);
      if (f != null) {
        cargarFactura(f);
      } else {
        aplicarEstado(EstadoDocumento.APROBADO);
      }
      listado.recargar();
      JOptionPane.showMessageDialog(this, "Factura aprobada", "Aprobado", JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void anular() {
    if (facturaActual == null)
      return;
    if (estadoActual == EstadoDocumento.ANULADO) {
      JOptionPane.showMessageDialog(this, "La factura ya está anulada.", "Aviso",
          JOptionPane.WARNING_MESSAGE);
      return;
    }
    int resp = JOptionPane.showConfirmDialog(this, "¿Anular la factura?", "Confirmar",
        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (resp != JOptionPane.YES_OPTION)
      return;
    try {
      controlador.anular(facturaActual);
      Factura f = controlador.buscarPorId(facturaActual);
      if (f != null) {
        cargarFactura(f);
      } else {
        aplicarEstado(EstadoDocumento.ANULADO);
      }
      listado.recargar();
      JOptionPane.showMessageDialog(this, "Factura anulada", "Anulado", JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void imprimir() {
    if (facturaActual == null || facturaActual.isBlank()) {
      Mensajes.aviso(this, "Cargue o guarde una factura antes de imprimir.");
      return;
    }
    if (modeloDetalle.getRowCount() == 0) {
      Mensajes.aviso(this, "La factura no tiene líneas para imprimir.");
      return;
    }
    try {
      Object cliSel = comboCliente.getSelectedItem();
      String cliente = cliSel == null ? "" : cliSel.toString();
      int idx = cliente.indexOf(" - ");
      if (idx > 0)
        cliente = cliente.substring(0, idx).trim();

      List<FacturaDocumentoImprimible.Linea> lineas = new ArrayList<>();
      for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
        lineas.add(new FacturaDocumentoImprimible.Linea(
            String.valueOf(modeloDetalle.getValueAt(i, 5)),
            String.valueOf(modeloDetalle.getValueAt(i, 2)),
            String.valueOf(modeloDetalle.getValueAt(i, 6)),
            String.valueOf(modeloDetalle.getValueAt(i, 8))));
      }

      BigDecimal sub15 = BigDecimal.ZERO;
      BigDecimal sub0 = BigDecimal.ZERO;
      for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
        BigDecimal sub = parseBD(String.valueOf(modeloDetalle.getValueAt(i, 8)));
        String iva = String.valueOf(modeloDetalle.getValueAt(i, 7));
        if (iva.startsWith("15"))
          sub15 = sub15.add(sub);
        else
          sub0 = sub0.add(sub);
      }
      BigDecimal descuento = BigDecimal.ZERO;
      BigDecimal iva = sub15.multiply(new BigDecimal("0.15"));
      BigDecimal total = sub15.add(sub0).subtract(descuento).add(iva);

      Object seleccionadoFormaPago = comboFormaPago.getSelectedItem();
      String formaPago = seleccionadoFormaPago == null ? "" : seleccionadoFormaPago.toString();

      FacturaDocumentoImprimible documento = new FacturaDocumentoImprimible(
          facturaActual,
          txtFecha.getText().trim(),
          txtEstado.getText().trim(),
          cliente,
          txtRuc.getText().trim(),
          txtDireccion.getText().trim(),
          txtTelefono.getText().trim(),
          txtCiudad.getText().trim(),
          txtVendedor.getText().trim(),
          formaPago,
          txtDescripcion.getText().trim(),
          lineas,
          sub15, sub0, descuento, iva, total);

      String ticket = documento.generarTicket();
      // Vista previa en consola para verificar alineamiento de 32 columnas.
      System.out.println(TicketFormatter.enmarcarParaConsola(ticket));

      new DialogoVistaPreviaImpresion(
          SwingUtilities.getWindowAncestor(this),
          documento.titulo(),
          ticket).abrir();
    } catch (Exception e) {
      Mensajes.error(this, "No se pudo preparar la impresión: " + e.getMessage());
    }
  }

  private BigDecimal parseBD(String s) {
    if (s == null)
      return BigDecimal.ZERO;
    s = s.trim();
    if (s.isEmpty())
      return BigDecimal.ZERO;
    s = s.replace(",", ".");
    try {
      return new BigDecimal(s);
    } catch (NumberFormatException e) {
      return BigDecimal.ZERO;
    }
  }

  private String idFormaPagoSeleccionada() {
    int indice = comboFormaPago.getSelectedIndex();
    return indice < 0 || indice >= formasPagoData.size() ? "" : formasPagoData.get(indice)[0];
  }
}
