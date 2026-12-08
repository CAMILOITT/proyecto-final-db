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
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Controladores.AsientosController;
import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Asiento;
import proyectofinal.Models.LineaAsiento;
import proyectofinal.Utils.Palette;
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

public class AsientosFrame extends JPanel implements Actualizable {

  private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 12);
  private static final String[] COLUMNAS = {
      "Quitar", "Código Cuenta", "Nombre Cuenta", "Referencia", "Debe", "Haber"
  };

  private final AsientosController controlador = new AsientosController();
  private final MainFrame padre;
  private ListadoPanel listado;

  private final BuscadorComboBox comboBuscar = new BuscadorComboBox();
  private final AppTextField txtCodigo = new AppTextField(12);
  private final CampoFecha txtFecha = new CampoFecha();
  private final AppComboBox comboTipo = new AppComboBox("Diario", "Ingreso", "Egreso", "Ajuste", "Automático");
  private final AppTextField txtOrigen = new AppTextField(16);
  private final AppTextField txtEstado = new AppTextField(6);
  private final AppTextField txtGlosa = new AppTextField(50);

  private DefaultTableModel modeloDetalle;
  private JTable tablaDetalle;

  private final AppComboBox comboCuenta = new AppComboBox(new String[0]);
  private final AppTextField txtDebe = new AppTextField(8);
  private final AppTextField txtHaber = new AppTextField(8);

  private final JLabel lblTotalDebe = new JLabel("Total Debe: $0.00");
  private final JLabel lblTotalHaber = new JLabel("Total Haber: $0.00");
  private final JLabel lblDiferencia = new JLabel("Diferencia: $0.00");

  private String usuarioActual;
  private String asientoActual;
  private boolean esNuevo = true;
  private boolean soloLectura = false;

  private List<String[]> cuentasData = new ArrayList<>();

  public AsientosFrame(MainFrame padre) {
    this.padre = padre;
    setBackground(Palette.FONDO);
    setLayout(new CardLayout());

    JPanel formulario = new JPanel(new BorderLayout(8, 8));
    formulario.setBackground(Palette.FONDO);
    formulario.setBorder(new EmptyBorder(8, 8, 8, 8));

    JPanel norte = new JPanel(new BorderLayout(0, 4));
    norte.setOpaque(false);
    norte.add(new PanelTitulo("Asientos Contables", Palette.CONTABILIDAD), BorderLayout.NORTH);
    norte.add(crearBarraSuperior(), BorderLayout.CENTER);
    formulario.add(norte, BorderLayout.NORTH);

    JPanel centro = new JPanel(new BorderLayout(8, 8));
    centro.setOpaque(false);
    centro.add(crearCabecera(), BorderLayout.NORTH);
    centro.add(crearDetalle(), BorderLayout.CENTER);
    formulario.add(centro, BorderLayout.CENTER);

    formulario.add(crearPie(), BorderLayout.SOUTH);

    txtCodigo.setEditable(false);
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

    AppButton btnGuardar = new AppButton("Guardar", "guardar");
    btnGuardar.setFont(FUENTE);
    btnGuardar.setBackground(Palette.COMPRAS);
    btnGuardar.setBorderPainted(false);
    btnGuardar.setFocusPainted(false);
    btnGuardar.accion(e -> guardar());
    der.add(btnGuardar.build());

    AppButton btnMayorizar = new AppButton("Mayorizar", "aprobar");
    btnMayorizar.setFont(FUENTE);
    btnMayorizar.setBackground(Palette.INVENTARIOS);
    btnMayorizar.setBorderPainted(false);
    btnMayorizar.setFocusPainted(false);
    btnMayorizar.accion(e -> mayorizar());
    der.add(btnMayorizar.build());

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

  private ListadoPanel crearListado() {
    String[] columnas = {
        "Anular", "Editar", "Código", "Fecha", "Descripción", "Debe", "Haber", "Estado"
    };
    int[] anchos = { 70, 70, 100, 120, 300, 120, 120, 80 };
    ListadoPanel panel = new ListadoPanel(padre, "Asientos Contables", Palette.CONTABILIDAD,
        columnas, anchos, 2, 7, new int[] { 5, 6 },
        () -> {
          List<Vector<Object>> filas = new ArrayList<>();
          for (Object[] asiento : controlador.listar()) {
            java.sql.Timestamp fecha = (java.sql.Timestamp) asiento[1];
            filas.add(new Vector<>(java.util.Arrays.asList(
                "", "", asiento[0],
                fecha == null ? "" : fecha.toLocalDateTime().toLocalDate().toString(),
                asiento[2], asiento[3], asiento[4], asiento[5])));
          }
          return filas;
        },
        id -> {
          controlador.anular(id);
          return true;
        },
        id -> {
          Asiento asiento = controlador.buscarPorId(id);
          if (asiento != null) {
            cargarAsiento(asiento);
            mostrarFormulario();
          }
          return false;
        },
        () -> {
          mostrarNuevo();
          return false;
        });
    FiltrosEstadoFechaPanel filtros = new FiltrosEstadoFechaPanel(
        new String[] { "ABI - Abierto", "MAY - Mayorizado", "ANU - Anulado" },
        7, 3, 3, panel::filtrar);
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
    cab.add(new JLabel("N° Asiento:"), g);
    g.gridx = 1;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(txtCodigo, g);

    g.gridx = 2;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Fecha Contable:"), g);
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
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(comboTipo, g);

    g.gridx = 2;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Origen:"), g);
    g.gridx = 3;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(txtOrigen, g);

    g.gridx = 4;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Glosa:"), g);
    g.gridx = 5;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.3;
    cab.add(txtGlosa, g);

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
    insercion.add(new JLabel("Cuenta:"));
    comboCuenta.setPreferredSize(new java.awt.Dimension(320, 26));
    insercion.add(comboCuenta);
    insercion.add(new JLabel("Debe:"));
    insercion.add(txtDebe);
    insercion.add(new JLabel("Haber:"));
    insercion.add(txtHaber);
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
        return columna == 0 || columna == 3 || columna == 4 || columna == 5;
      }

      @Override
      public void setValueAt(Object valor, int fila, int columna) {
        super.setValueAt(valor, fila, columna);
        if (columna == 4 || columna == 5) {
          // regla: si debe>0 haber=0 y viceversa
          if (columna == 4) {
            BigDecimal d = parseBD(String.valueOf(valor));
            if (d.compareTo(BigDecimal.ZERO) > 0)
              super.setValueAt("0.00", fila, 5);
          } else {
            BigDecimal h = parseBD(String.valueOf(valor));
            if (h.compareTo(BigDecimal.ZERO) > 0)
              super.setValueAt("0.00", fila, 4);
          }
          recalcularTotales();
        }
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
    TablaUtils.instalarColumnaQuitar(tablaDetalle, modeloDetalle, this::recalcularTotales);

    JScrollPane scroll = TablaUtils.envolverTabla(tablaDetalle);
    panel.add(scroll, BorderLayout.CENTER);
    return panel;
  }

  private JPanel crearPie() {
    JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 6));
    pie.setOpaque(false);
    lblTotalDebe.setFont(FUENTE.deriveFont(Font.BOLD));
    lblTotalHaber.setFont(FUENTE.deriveFont(Font.BOLD));
    lblDiferencia.setFont(FUENTE.deriveFont(Font.BOLD));
    pie.add(lblTotalDebe);
    pie.add(lblTotalHaber);
    pie.add(lblDiferencia);
    return pie;
  }

  private void cargarCatalogos() {
    try {
      cuentasData = controlador.cuentasParaCombo();
      comboCuenta.removeAllItems();
      for (String[] c : cuentasData)
        comboCuenta.addItem(c[0] + " - " + c[1]);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "No se pudo cargar cuentas: " + e.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void nuevo() {
    try {
      asientoActual = controlador.generarCodigo();
    } catch (SQLException e) {
      asientoActual = "ASI00001";
    }
    esNuevo = true;
    soloLectura = false;
    txtCodigo.setText(asientoActual);
    txtFecha.setText(LocalDate.now().toString());
    txtEstado.setText(EstadoDocumento.ABIERTO.getCodigo());
    txtGlosa.setText("");
    txtOrigen.setText("Manual");
    comboTipo.setSelectedIndex(0);
    modeloDetalle.setRowCount(0);
    aplicarSoloLectura(false);
    recalcularTotales();
  }

  private void buscar() {
    Object seleccionado = comboBuscar.getSelectedItem();
    String numero = seleccionado == null ? "" : seleccionado.toString().trim();
    if (numero.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Ingrese número o glosa", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    try {
      Asiento a = controlador.buscarPorId(numero);
      if (a == null) {
        JOptionPane.showMessageDialog(this, "No se encontró el asiento", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }
      cargarAsiento(a);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void cargarAsiento(Asiento a) {
    asientoActual = a.id();
    esNuevo = false;
    txtCodigo.setText(a.id());
    txtFecha.setText(a.fechaHora() == null ? "" : a.fechaHora().toString().substring(0, 10));
    txtEstado.setText(a.estado().getCodigo());
    txtGlosa.setText(a.descripcion() == null ? "" : a.descripcion());

    modeloDetalle.setRowCount(0);
    try {
      soloLectura = controlador.esAutomatico(a.id());
      for (Object[] l : controlador.listarLineas(a.id())) {
        modeloDetalle.addRow(new Object[] { "", l[1], l[2], "", l[3], l[4] });
      }
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error al cargar líneas: " + e.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }
    aplicarSoloLectura(soloLectura);
    recalcularTotales();
  }

  private void aplicarSoloLectura(boolean sl) {
    soloLectura = sl;
    txtGlosa.setEditable(!sl);
    txtOrigen.setEditable(!sl);
    comboTipo.setEnabled(!sl);
    txtFecha.setEditable(!sl);
    tablaDetalle.setEnabled(!sl);
    for (int i = 0; i < tablaDetalle.getColumnCount(); i++) {
      // no-op
    }
  }

  private void agregarLinea() {
    if (soloLectura)
      return;
    Object sel = comboCuenta.getSelectedItem();
    if (sel == null)
      return;
    String item = sel.toString();
    String idCuenta = item;
    int idx = item.indexOf(" - ");
    if (idx > 0)
      idCuenta = item.substring(0, idx).trim();
    String nombre = item;
    if (idx > 0)
      nombre = item.substring(idx + 3).trim();

    BigDecimal debe = parseBD(txtDebe.getText());
    BigDecimal haber = parseBD(txtHaber.getText());
    if (debe.compareTo(BigDecimal.ZERO) <= 0 && haber.compareTo(BigDecimal.ZERO) <= 0) {
      JOptionPane.showMessageDialog(this, "Ingrese Debe o Haber", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    if (debe.compareTo(BigDecimal.ZERO) > 0)
      haber = BigDecimal.ZERO;
    if (haber.compareTo(BigDecimal.ZERO) > 0)
      debe = BigDecimal.ZERO;

    modeloDetalle.addRow(new Object[] { "", idCuenta, nombre, "", debe.toPlainString(), haber.toPlainString() });
    txtDebe.setText("");
    txtHaber.setText("");
    recalcularTotales();
  }

  private void recalcularTotales() {
    BigDecimal debe = BigDecimal.ZERO, haber = BigDecimal.ZERO;
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      debe = debe.add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 4))));
      haber = haber.add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 5))));
    }
    BigDecimal diff = debe.subtract(haber).abs();
    lblTotalDebe.setText("Total Debe: $" + String.format("%.2f", debe));
    lblTotalHaber.setText("Total Haber: $" + String.format("%.2f", haber));
    boolean cuadrado = debe.compareTo(haber) == 0 && debe.compareTo(BigDecimal.ZERO) > 0;
    if (cuadrado) {
      lblDiferencia.setText("Diferencia: $0.00  (Asiento Cuadrado)");
      lblDiferencia.setForeground(Palette.VERDE_OK);
    } else {
      lblDiferencia.setText("Diferencia: $" + String.format("%.2f", diff) + "  (Descuadrado)");
      lblDiferencia.setForeground(Color.RED);
    }
  }

  private void guardar() {
    if (soloLectura) {
      JOptionPane.showMessageDialog(this, "Asiento automático: solo lectura", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    String glosa = txtGlosa.getText().trim();
    if (glosa.isEmpty()) {
      JOptionPane.showMessageDialog(this, "La glosa es obligatoria", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    if (modeloDetalle.getRowCount() == 0) {
      JOptionPane.showMessageDialog(this, "Agregue al menos una línea", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }

    BigDecimal debe = BigDecimal.ZERO, haber = BigDecimal.ZERO;
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      debe = debe.add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 4))));
      haber = haber.add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 5))));
    }

    String tipo = comboTipo.getSelectedItem() == null ? "" : comboTipo.getSelectedItem().toString();
    String origen = txtOrigen.getText().trim();
    String desc = tipo + " | " + origen + " | " + glosa;

    Timestamp fecha;
    try {
      fecha = Timestamp.valueOf(txtFecha.getText().trim() + " 00:00:00");
    } catch (Exception e) {
      JOptionPane.showMessageDialog(this, "Fecha inválida (yyyy-MM-dd)", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }

    List<LineaAsiento> lineas = new ArrayList<>();
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      String cuenta = String.valueOf(modeloDetalle.getValueAt(i, 1));
      String ref = String.valueOf(modeloDetalle.getValueAt(i, 3));
      if (ref.equals("null"))
        ref = "";
      BigDecimal d = parseBD(String.valueOf(modeloDetalle.getValueAt(i, 4)));
      BigDecimal h = parseBD(String.valueOf(modeloDetalle.getValueAt(i, 5)));
      lineas.add(new LineaAsiento(asientoActual, i + 1, cuenta, d, h, EstadoGeneral.ACTIVO));
    }

    Asiento asiento = new Asiento(asientoActual, usuarioActual, desc, fecha, haber, debe, EstadoDocumento.ABIERTO);

    try {
      controlador.guardar(asiento, lineas);
      txtEstado.setText(EstadoDocumento.ABIERTO.getCodigo());
      JOptionPane.showMessageDialog(this, "Asiento guardado. N° " + asientoActual, "Guardado",
          JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage(), "Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private void mayorizar() {
    if (soloLectura)
      return;
    recalcularTotales();
    BigDecimal debe = BigDecimal.ZERO, haber = BigDecimal.ZERO;
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      debe = debe.add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 4))));
      haber = haber.add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 5))));
    }
    if (debe.compareTo(haber) != 0 || debe.compareTo(BigDecimal.ZERO) <= 0) {
      JOptionPane.showMessageDialog(this, "El asiento no está cuadrado", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    int resp = JOptionPane.showConfirmDialog(this, "¿Mayorizar el asiento? Esto actualizará los saldos.",
        "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (resp != JOptionPane.YES_OPTION)
      return;
    try {
      controlador.mayorizar(asientoActual);
      txtEstado.setText(EstadoDocumento.MAYORIZADO.getCodigo());
      JOptionPane.showMessageDialog(this, "Asiento mayorizado", "Mayorizado", JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void anular() {
    if (asientoActual == null)
      return;
    int resp = JOptionPane.showConfirmDialog(this, "¿Anular el asiento?", "Confirmar",
        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (resp != JOptionPane.YES_OPTION)
      return;
    try {
      controlador.anular(asientoActual);
      txtEstado.setText(EstadoDocumento.ANULADO.getCodigo());
      JOptionPane.showMessageDialog(this, "Asiento anulado", "Anulado", JOptionPane.INFORMATION_MESSAGE);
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
