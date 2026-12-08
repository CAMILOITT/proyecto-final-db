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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Controladores.AjustesController;
import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Models.Ajuste;
import proyectofinal.Models.DetalleAjuste;
import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Validaciones;
import proyectofinal.Widgets.Actualizable;
import proyectofinal.Widgets.AppButton;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.CampoFecha;
import proyectofinal.Widgets.BuscadorComboBox;
import proyectofinal.Widgets.FiltrosEstadoFechaPanel;
import proyectofinal.Widgets.ListadoPanel;
import proyectofinal.Widgets.PanelTitulo;
import proyectofinal.Widgets.TablaUtils;

public class AjustesFrame extends JPanel implements Actualizable {

  private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 12);
  private static final String[] COLUMNAS = {
      "Eliminar", "Código", "Descripción", "UM", "Stock Actual", "Cant. Ajuste",
      "Nuevo Stock", "Costo Unit.", "Subtotal"
  };

  private final AjustesController controlador = new AjustesController();
  private ListadoPanel listado;

  // componentes de la aplicacion
  private final BuscadorComboBox comboBuscar = new BuscadorComboBox();
  private final AppTextField txtCodigo = new AppTextField(12);
  private final CampoFecha txtFecha = new CampoFecha();
  private final AppComboBox comboTipo = new AppComboBox("Ingreso por sobrante",
      "Egreso por merma/daño", "Ajuste de conteo físico");
  private final AppTextField txtResponsable = new AppTextField(14);
  private final AppTextField txtEstado = new AppTextField(6);
  private final AppTextField txtMotivo = new AppTextField(40);

  // componentes de detalle (tabla)
  private DefaultTableModel modeloDetalle;
  private JTable tablaDetalle;
  private final AppComboBox comboProducto = new AppComboBox(new String[0]);
  private final AppTextField txtCantidad = new AppTextField(6);

  // informacion de los ajustes
  private final JLabel lblTotalUnidades = new JLabel("Total unidades ajustadas: 0");
  private final JLabel lblTotalValor = new JLabel("Valor total del ajuste: $0.00");

  private String usuarioActual;
  private String ajusteActual;
  private boolean esNuevo = true;

  public AjustesFrame(MainFrame padre) {
    setBackground(Palette.FONDO);
    setLayout(new CardLayout());

    JPanel formulario = new JPanel(new BorderLayout(8, 8));
    formulario.setBackground(Palette.FONDO);
    formulario.setBorder(new EmptyBorder(8, 8, 8, 8));

    JPanel norte = new JPanel(new BorderLayout(0, 4));
    norte.setOpaque(false);
    norte.add(new PanelTitulo("Ajustes", Palette.INVENTARIOS), BorderLayout.NORTH);
    norte.add(crearBarraSuperior(), BorderLayout.CENTER);
    formulario.add(norte, BorderLayout.NORTH);

    JPanel centro = new JPanel(new BorderLayout(8, 8));
    centro.setOpaque(false);
    centro.add(crearCabecera(), BorderLayout.NORTH);
    centro.add(crearDetalle(), BorderLayout.CENTER);
    formulario.add(centro, BorderLayout.CENTER);

    formulario.add(crearPie(), BorderLayout.SOUTH);

    txtCodigo.setEditable(false);
    txtResponsable.setEditable(false);
    txtEstado.setEditable(false);
    txtFecha.setText(LocalDate.now().toString());

    cargarCatalogos();
    comboBuscar.buscarCon(texto -> {
      try {
        return controlador.buscarCodigos(texto);
      } catch (SQLException e) {
        return List.of();
      }
    }).alSeleccionar(e -> buscar());
    comboBuscar.setPreferredSize(new java.awt.Dimension(180, 26));
    comboBuscar.consultarAhora();
    try {
      usuarioActual = controlador.usuarioActivo();
    } catch (SQLException e) {
      usuarioActual = "";
    }
    txtResponsable.setText(usuarioActual == null ? "" : usuarioActual);
    nuevo();

    listado = crearListado(padre);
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

    AppButton btnGuardar = new AppButton("Guardar", "guardar");
    btnGuardar.setFont(FUENTE);
    btnGuardar.setBackground(Palette.COMPRAS);
    btnGuardar.setBorderPainted(false);
    btnGuardar.setFocusPainted(false);
    btnGuardar.accion(e -> guardar());
    der.add(btnGuardar.build());

    AppButton btnAprobar = new AppButton("Aprobar", "aprobar");
    btnAprobar.setFont(FUENTE);
    btnAprobar.setBackground(Palette.INVENTARIOS);
    btnAprobar.setBorderPainted(false);
    btnAprobar.setFocusPainted(false);
    btnAprobar.accion(e -> aprobar());
    der.add(btnAprobar.build());

    AppButton btnAnular = new AppButton("Anular", "anular");
    btnAnular.setFont(FUENTE);
    btnAnular.setBackground(Palette.CONTABILIDAD);
    btnAnular.setBorderPainted(false);
    btnAnular.setFocusPainted(false);
    btnAnular.accion(e -> anular());
    der.add(btnAnular.build());

    barra.add(der, BorderLayout.EAST);
    return barra;
  }

  private ListadoPanel crearListado(MainFrame padre) {
    String[] columnas = { "Anular", "Editar", "Código", "Fecha", "Motivo", "Productos", "Estado" };
    int[] anchos = { 70, 70, 100, 120, 360, 90, 90 };
    ListadoPanel panel = new ListadoPanel(padre, "Ajustes", Palette.INVENTARIOS, columnas, anchos,
        2, 6, new int[0],
        () -> {
          List<Vector<Object>> filas = new ArrayList<>();
          for (Object[] ajuste : controlador.listar()) {
            java.sql.Timestamp fecha = (java.sql.Timestamp) ajuste[1];
            filas.add(new Vector<>(java.util.Arrays.asList(
                "", "", ajuste[0],
                fecha == null ? "" : fecha.toLocalDateTime().toLocalDate().toString(),
                ajuste[2], ajuste[3], ajuste[4])));
          }
          return filas;
        },
        id -> {
          controlador.cambiarEstado(id, EstadoDocumento.ANULADO);
          return true;
        },
        id -> {
          Ajuste ajuste = controlador.buscarPorId(id);
          if (ajuste != null) {
            cargarAjuste(ajuste);
            mostrarFormulario();
          }
          return false;
        },
        () -> {
          mostrarNuevo();
          return false;
        });
    FiltrosEstadoFechaPanel filtros = new FiltrosEstadoFechaPanel(
        new String[] { "ABI - Abierto", "APR - Aprobado", "ANU - Anulado", "ACT - Activo" },
        6, 3, 3, panel::filtrar);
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
    cab.add(new JLabel("Código:"), g);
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
    cab.add(new JLabel("Tipo:"), g);
    g.gridx = 1;
    g.gridwidth = 3;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.6;
    cab.add(comboTipo, g);
    g.gridwidth = 1;

    g.gridx = 4;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Responsable:"), g);
    g.gridx = 5;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(txtResponsable, g);

    g.gridx = 0;
    g.gridy = 2;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Motivo:"), g);
    g.gridx = 1;
    g.gridwidth = 5;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 1.0;
    cab.add(txtMotivo, g);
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
    comboProducto.setPreferredSize(new java.awt.Dimension(320, 26));
    insercion.add(comboProducto);
    insercion.add(new JLabel("Cantidad:"));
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
    tablaDetalle.setSelectionBackground(new Color(220, 235, 252));

    for (int i = 0; i < COLUMNAS.length; i++) {
      javax.swing.table.TableColumn col = tablaDetalle.getColumnModel().getColumn(i);
      col.setPreferredWidth(i == 0 ? 60 : (i == 2 ? 180 : 90));
    }
    // columna Quitar con boton rojo
    TablaUtils.instalarColumnaQuitar(tablaDetalle, modeloDetalle, this::recalcularTotales);

    JScrollPane scroll = TablaUtils.envolverTabla(tablaDetalle);
    panel.add(scroll, BorderLayout.CENTER);
    return panel;
  }

  private JPanel crearPie() {
    JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 6));
    pie.setOpaque(false);
    lblTotalUnidades.setFont(FUENTE.deriveFont(Font.BOLD));
    lblTotalValor.setFont(FUENTE.deriveFont(Font.BOLD));
    pie.add(lblTotalUnidades);
    pie.add(lblTotalValor);
    return pie;
  }

  private void cargarCatalogos() {
    try {
      comboProducto.removeAllItems();
      for (String[] p : controlador.productosParaCombo()) {
        comboProducto.addItem(p[0] + " - " + p[1]);
      }
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "No se pudo cargar productos: " + e.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void nuevo() {
    try {
      ajusteActual = controlador.generarCodigo();
    } catch (SQLException e) {
      ajusteActual = "AJU000001";
    }
    esNuevo = true;
    txtCodigo.setText(ajusteActual);
    txtFecha.setText(LocalDate.now().toString());
    comboTipo.setSelectedIndex(0);
    txtEstado.setText(EstadoDocumento.ABIERTO.getCodigo());
    txtMotivo.setText("");
    modeloDetalle.setRowCount(0);
    recalcularTotales();
  }

  private void buscar() {
    Object seleccionado = comboBuscar.getSelectedItem();
    String numero = seleccionado == null ? "" : seleccionado.toString().trim();
    if (numero.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Ingrese código de ajuste", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    try {
      Ajuste a = controlador.buscarPorId(numero);
      if (a == null) {
        JOptionPane.showMessageDialog(this, "No se encontró el ajuste", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }
      cargarAjuste(a);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void cargarAjuste(Ajuste a) {
    ajusteActual = a.id();
    esNuevo = false;
    txtCodigo.setText(a.id());
    txtFecha.setText(a.fechaHora() == null ? "" : a.fechaHora().toString().substring(0, 10));
    txtEstado.setText(a.estado().getCodigo());
    txtMotivo.setText(a.descripcion() == null ? "" : a.descripcion());
    if (a.descripcion() != null) {
      String d = a.descripcion();
      if (d.startsWith("Ingreso"))
        comboTipo.setSelectedIndex(0);
      else if (d.startsWith("Egreso"))
        comboTipo.setSelectedIndex(1);
      else
        comboTipo.setSelectedIndex(2);
    }
    modeloDetalle.setRowCount(0);
    try {
      for (Object[] d : controlador.listarDetalleConProducto(a.id())) {
        int stock = (Integer) d[3];
        int cant = (Integer) d[5];
        BigDecimal costo = (BigDecimal) d[4];
        BigDecimal sub = costo.multiply(new BigDecimal(cant));
        modeloDetalle.addRow(new Object[] { "", d[0], d[1], d[2], stock, cant, stock + cant,
            costo.toPlainString(), String.format("%.2f", sub) });
      }
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error al cargar detalle: " + e.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }
    recalcularTotales();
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

    // buscar datos del producto seleccionado
    String desc = "", um = "", stockStr = "0", costoStr = "0";
    try {
      for (String[] p : controlador.productosParaCombo()) {
        if (p[0].equals(idProd)) {
          desc = p[1];
          um = p[2];
          stockStr = p[3];
          costoStr = p[4];
          break;
        }
      }
    } catch (SQLException ignored) {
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
      JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor que cero.",
          "Aviso", JOptionPane.WARNING_MESSAGE);
      txtCantidad.requestFocusInWindow();
      return;
    }

    BigDecimal costo = new BigDecimal(costoStr.replace(",", "."));
    BigDecimal sub = costo.multiply(new BigDecimal(cant));
    modeloDetalle.addRow(new Object[] { "", idProd, desc, um, stock, cant, stock + cant,
        costo.toPlainString(), String.format("%.2f", sub) });
    recalcularTotales();
  }

  private void recalcularFila(int fila) {
    if (fila < 0 || fila >= modeloDetalle.getRowCount())
      return;
    Object qObj = modeloDetalle.getValueAt(fila, 5);
    int stock = 0;
    try {
      stock = Integer.parseInt(String.valueOf(modeloDetalle.getValueAt(fila, 4)));
    } catch (Exception ignored) {
    }
    int q = 0;
    try {
      q = Integer.parseInt(String.valueOf(qObj).trim().replace("+", ""));
    } catch (Exception ignored) {
    }
    // permitir signo negativo
    try {
      q = Integer.parseInt(String.valueOf(qObj).trim());
    } catch (Exception ignored) {
    }
    BigDecimal costo = parseBD(String.valueOf(modeloDetalle.getValueAt(fila, 7)));
    BigDecimal sub = costo.multiply(new BigDecimal(q));
    modeloDetalle.setValueAt(stock + q, fila, 6);
    modeloDetalle.setValueAt(String.format("%.2f", sub), fila, 8);
  }

  private void recalcularTotales() {
    int totalU = 0;
    BigDecimal totalV = BigDecimal.ZERO;
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      int q = 0;
      try {
        q = Integer.parseInt(String.valueOf(modeloDetalle.getValueAt(i, 5)).trim());
      } catch (Exception ignored) {
      }
      totalU += q;
      totalV = totalV.add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 8))));
    }
    lblTotalUnidades.setText("Total unidades ajustadas: " + totalU);
    lblTotalValor.setText("Valor total del ajuste: $" + String.format("%.2f", totalV));
  }

  private void guardar() {
    String motivo = txtMotivo.getText().trim();

    if (motivo.isEmpty()) {
      JOptionPane.showMessageDialog(this, "El motivo es obligatorio", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }

    if (modeloDetalle.getRowCount() == 0) {
      JOptionPane.showMessageDialog(this, "Agregue al menos una línea", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }

    int num = modeloDetalle.getRowCount();
    String tipo = comboTipo.getSelectedItem() == null ? "" : comboTipo.getSelectedItem().toString();
    String desc = tipo + " - " + motivo;
    LocalDateTime fecha;

    try {
      fecha = LocalDateTime.parse(txtFecha.getText().trim() + "T00:00:00");
    } catch (Exception e) {
      JOptionPane.showMessageDialog(this, "Fecha inválida (yyyy-MM-dd)", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }

    List<DetalleAjuste> detalles = new ArrayList<>();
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

      detalles.add(new DetalleAjuste(ajusteActual, prod, cant, cant, EstadoDocumento.ABIERTO));
    }

    Ajuste ajuste = new Ajuste(ajusteActual, usuarioActual, null, desc, fecha, num, EstadoDocumento.ABIERTO);
    try {
      controlador.guardar(ajuste, detalles);
      txtEstado.setText(EstadoDocumento.ABIERTO.getCodigo());
      JOptionPane.showMessageDialog(this, "Ajuste guardado. Código " + ajusteActual, "Guardado",
          JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage(), "Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private void aprobar() {
    if (ajusteActual == null)
      return;
    int resp = JOptionPane.showConfirmDialog(this, "¿Aprobar el ajuste? Esto actualizará el stock.",
        "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (resp != JOptionPane.YES_OPTION)
      return;
    try {
      controlador.aprobar(ajusteActual);
      txtEstado.setText(EstadoDocumento.APROBADO.getCodigo());
      JOptionPane.showMessageDialog(this, "Ajuste aprobado y stock actualizado", "Aprobado",
          JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void anular() {
    if (ajusteActual == null)
      return;
    int resp = JOptionPane.showConfirmDialog(this, "¿Anular el ajuste?", "Confirmar", JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE);
    if (resp != JOptionPane.YES_OPTION)
      return;
    try {
      controlador.cambiarEstado(ajusteActual, EstadoDocumento.ANULADO);
      txtEstado.setText(EstadoDocumento.ANULADO.getCodigo());
      JOptionPane.showMessageDialog(this, "Ajuste anulado", "Anulado", JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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

  @Override
  public void alMostrar() {
    cargarCatalogos();
    listado.recargar();
  }

}
