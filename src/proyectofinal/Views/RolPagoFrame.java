package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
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

import proyectofinal.Controladores.RolPagoController;
import proyectofinal.Enum.EstadoDocumento;
import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.DetallePago;
import proyectofinal.Models.Pago;
import proyectofinal.Models.Rubro;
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

public class RolPagoFrame extends JPanel implements Actualizable {

  private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 12);
  private static final String[] COLUMNAS = {
      "Quitar", "Código/Cédula", "Empleado", "Cargo/Depto", "Sueldo Base",
      "Bonos (+)", "Fondos Res. (+)", "Total Ingresos", "IESS (-)",
      "Descuentos (-)", "Total Egresos", "Líquido a Recibir"
  };

  private final RolPagoController controlador = new RolPagoController();
  private final MainFrame padre;
  private ListadoPanel listado;

  private final BuscadorComboBox comboBuscar = new BuscadorComboBox();
  private final AppTextField txtCodigo = new AppTextField(12);
  private final AppComboBox comboPeriodo = new AppComboBox();
  private final CampoFecha txtFecha = new CampoFecha();
  private final AppComboBox comboDepto = new AppComboBox();
  private final AppTextField txtEstado = new AppTextField(6);
  private final AppTextField txtObs = new AppTextField(40);

  private DefaultTableModel modeloDetalle;
  private JTable tablaDetalle;

  private final AppComboBox comboEmpleado = new AppComboBox(new String[0]);
  private final AppComboBox comboRubro = new AppComboBox(new String[0]);
  private final AppTextField txtValor = new AppTextField(8);

  private final JLabel lblTotalIng = new JLabel("Total Ingresos: $0.00");
  private final JLabel lblTotalIESS = new JLabel("Total Aporte IESS Personal: $0.00");
  private final JLabel lblTotalDesc = new JLabel("Total Otros Descuentos: $0.00");
  private final JLabel lblTotalLiquido = new JLabel("TOTAL LÍQUIDO A PAGAR: $0.00");

  private String usuarioActual;
  private String pagoActual;
  private boolean esNuevo = true;

  private List<Object[]> empleadosData = new ArrayList<>();
  private List<Rubro> bonosData = new ArrayList<>();
  private List<Rubro> descuentosData = new ArrayList<>();

  public RolPagoFrame(MainFrame padre) {
    this.padre = padre;
    setBackground(Palette.FONDO);
    setLayout(new CardLayout());

    JPanel formulario = new JPanel(new BorderLayout(8, 8));
    formulario.setBackground(Palette.FONDO);
    formulario.setBorder(new EmptyBorder(8, 8, 8, 8));

    JPanel norte = new JPanel(new BorderLayout(0, 4));
    norte.setOpaque(false);
    norte.add(new PanelTitulo("Rol de Pago", Palette.TALENTO), BorderLayout.NORTH);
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
    izq.add(new JLabel("Buscar rol:"));
    comboBuscar.setPreferredSize(new Dimension(220, 30));
    izq.add(comboBuscar);
    barra.add(izq, BorderLayout.WEST);

    JPanel der = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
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

    AppButton btnGenerar = new AppButton("Generar/Calcular", "agregar-linea");
    btnGenerar.setFont(FUENTE);
    btnGenerar.setBackground(Palette.INVENTARIOS);
    btnGenerar.setBorderPainted(false);
    btnGenerar.setFocusPainted(false);
    btnGenerar.accion(e -> generar());
    der.add(btnGenerar.build());

    AppButton btnGuardar = new AppButton("Guardar", "guardar");
    btnGuardar.setFont(FUENTE);
    btnGuardar.setBackground(Palette.COMPRAS);
    btnGuardar.setBorderPainted(false);
    btnGuardar.setFocusPainted(false);
    btnGuardar.accion(e -> guardar());
    der.add(btnGuardar.build());

    AppButton btnAprobar = new AppButton("Aprobar/Pagar", "aprobar");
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

    barra.add(der, BorderLayout.CENTER);
    return barra;
  }

  private ListadoPanel crearListado() {
    String[] columnas = {
        "Anular", "Editar", "Código", "Descripción", "Desde", "Hasta",
        "Empleados", "Total Neto", "Estado"
    };
    int[] anchos = { 70, 70, 120, 240, 110, 110, 90, 120, 80 };
    ListadoPanel panel = new ListadoPanel(padre, "Roles de Pago", Palette.TALENTO, columnas, anchos,
        2, 8, new int[] { 6, 7 },
        () -> {
          List<Vector<Object>> filas = new ArrayList<>();
          for (Object[] pago : controlador.listar()) {
            filas.add(new Vector<>(java.util.Arrays.asList(
                "", "", pago[0], pago[1], pago[2], pago[3], pago[4], pago[5], pago[6])));
          }
          return filas;
        },
        id -> {
          controlador.cambiarEstado(id, EstadoDocumento.ANULADO);
          return true;
        },
        id -> {
          Pago pago = controlador.buscarPorId(id);
          if (pago != null) {
            cargarPago(pago);
            mostrarFormulario();
          }
          return false;
        },
        () -> {
          mostrarNuevo();
          return false;
        });
    FiltrosEstadoFechaPanel filtros = new FiltrosEstadoFechaPanel(
        new String[] { "ABI - Abierto", "CER - Cerrado", "ANU - Anulado" },
        8, 4, 5, panel::filtrar);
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
    cab.add(new JLabel("Código Rol:"), g);
    g.gridx = 1;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(txtCodigo, g);

    g.gridx = 2;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Período:"), g);
    g.gridx = 3;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(comboPeriodo, g);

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
    cab.add(new JLabel("Fecha Emisión:"), g);
    g.gridx = 1;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(txtFecha, g);

    g.gridx = 2;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Departamento:"), g);
    g.gridx = 3;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.2;
    cab.add(comboDepto, g);

    g.gridx = 4;
    g.fill = GridBagConstraints.NONE;
    g.weightx = 0;
    cab.add(new JLabel("Observación:"), g);
    g.gridx = 5;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.weightx = 0.3;
    cab.add(txtObs, g);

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
    insercion.add(new JLabel("Empleado:"));
    comboEmpleado.setPreferredSize(new java.awt.Dimension(260, 26));
    insercion.add(comboEmpleado);
    insercion.add(new JLabel("Rubro:"));
    comboRubro.setPreferredSize(new java.awt.Dimension(220, 26));
    insercion.add(comboRubro);
    insercion.add(new JLabel("Valor:"));
    insercion.add(txtValor);
    AppButton btnAplicar = new AppButton("+ Aplicar", "agregar-linea");
    btnAplicar.setFont(FUENTE);
    btnAplicar.setBackground(Palette.INVENTARIOS);
    btnAplicar.setBorderPainted(false);
    btnAplicar.setFocusPainted(false);
    btnAplicar.accion(e -> aplicarRubro());
    insercion.add(btnAplicar.build());
    panel.add(insercion, BorderLayout.NORTH);

    modeloDetalle = new DefaultTableModel(COLUMNAS, 0) {
      @Override
      public boolean isCellEditable(int fila, int columna) {
        return columna == 0 || columna == 5 || columna == 9;
      }

      @Override
      public void setValueAt(Object valor, int fila, int columna) {
        super.setValueAt(valor, fila, columna);
        if (columna == 5 || columna == 9)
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
      col.setPreferredWidth(i == 0 ? 60 : (i == 2 ? 150 : 95));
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
    pie.add(lblTotalIng, g);
    g.gridy = 1;
    pie.add(lblTotalIESS, g);
    g.gridy = 2;
    pie.add(lblTotalDesc, g);
    g.gridy = 3;
    lblTotalLiquido.setFont(FUENTE.deriveFont(Font.BOLD, 14f));
    pie.add(lblTotalLiquido, g);
    return pie;
  }

  private void cargarCatalogos() {
    try {
      // periodos
      comboPeriodo.removeAllItems();
      String[] meses = { "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre",
          "Octubre", "Noviembre", "Diciembre" };
      int anio = LocalDate.now().getYear();
      for (String m : meses)
        comboPeriodo.addItem(m + " " + anio);
      int mesActual = LocalDate.now().getMonthValue() - 1;
      comboPeriodo.setSelectedIndex(mesActual);

      // departamentos
      comboDepto.removeAllItems();
      for (String[] d : controlador.departamentos()) {
        comboDepto.addItem(d[0].isEmpty() ? "Todos" : d[0] + " - " + d[1]);
      }
      comboDepto.setSelectedIndex(0);

      // empleados
      comboEmpleado.removeAllItems();
      empleadosData = controlador.empleadosActivos("");
      for (Object[] e : empleadosData)
        comboEmpleado.addItem(e[0] + " - " + e[2]);

      // rubros (bonos + descuentos)
      comboRubro.removeAllItems();
      bonosData = controlador.catalogoBonos();
      descuentosData = controlador.catalogoDescuentos();
      for (Rubro r : bonosData)
        comboRubro.addItem("BONO: " + r.id() + " - " + r.descripcion());
      for (Rubro r : descuentosData)
        comboRubro.addItem("DESC: " + r.id() + " - " + r.descripcion());

    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "No se pudo cargar catálogos: " + e.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private String periodoSeleccionado() {
    Object sel = comboPeriodo.getSelectedItem();
    if (sel == null)
      return LocalDate.now().getYear() + "-" + String.format("%02d", LocalDate.now().getMonthValue());
    String s = sel.toString();
    String[] meses = { "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre",
        "Octubre", "Noviembre", "Diciembre" };
    int mes = 1;
    for (int i = 0; i < meses.length; i++)
      if (s.startsWith(meses[i])) {
        mes = i + 1;
        break;
      }
    String anio = s.replaceAll(".* ", "");
    return anio + "-" + String.format("%02d", mes);
  }

  private void nuevo() {
    try {
      pagoActual = controlador.generarCodigo(periodoSeleccionado());
    } catch (SQLException e) {
      pagoActual = "ROL0001";
    }
    esNuevo = true;
    txtCodigo.setText(pagoActual);
    txtFecha.setText(LocalDate.now().toString());
    txtEstado.setText(EstadoDocumento.ABIERTO.getCodigo());
    txtObs.setText("");
    modeloDetalle.setRowCount(0);
    recalcularTotales();
  }

  private void buscar() {
    Object seleccionado = comboBuscar.getSelectedItem();
    String numero = seleccionado == null ? "" : seleccionado.toString().trim();
    if (numero.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Ingrese código de rol", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    try {
      Pago p = controlador.buscarPorId(numero);
      if (p == null) {
        JOptionPane.showMessageDialog(this, "No se encontró el rol", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
      }
      cargarPago(p);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void cargarPago(Pago p) {
    pagoActual = p.id();
    esNuevo = false;
    txtCodigo.setText(p.id());
    txtEstado.setText(p.estado().getCodigo());
    txtObs.setText(p.descripcion() == null ? "" : p.descripcion());
    if (p.fechaFin() != null)
      txtFecha.setText(p.fechaFin().toString());

    modeloDetalle.setRowCount(0);
    try {
      for (Object[] d : controlador.listarDetalle(p.id())) {
        BigDecimal sueldo = (BigDecimal) d[3];
        BigDecimal bonos = (BigDecimal) d[4];
        BigDecimal desc = (BigDecimal) d[5];
        BigDecimal neto = (BigDecimal) d[6];
        BigDecimal iess = desc; // simplificacion: descuentos incluyen IESS

        // separar IESS (9.45%) aproximado
        BigDecimal iessCalc = sueldo.multiply(new BigDecimal("0.0945"));
        BigDecimal otrosDesc = desc.subtract(iessCalc);
        if (otrosDesc.compareTo(BigDecimal.ZERO) < 0) {
          otrosDesc = BigDecimal.ZERO;
          iessCalc = desc;
        }
        BigDecimal fondos = bonos; // fondos de reserva incluido en bonos
        BigDecimal totalIng = sueldo.add(bonos);
        BigDecimal totalEgr = iessCalc.add(otrosDesc);
        modeloDetalle.addRow(new Object[] { "", d[1], d[2], d[8], sueldo.toPlainString(),
            bonos.subtract(fondos).toPlainString(), fondos.toPlainString(), totalIng.toPlainString(),
            iessCalc.toPlainString(), otrosDesc.toPlainString(), totalEgr.toPlainString(), neto.toPlainString() });
      }
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error al cargar detalle: " + e.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }
    recalcularTotales();
  }

  private void generar() {
    modeloDetalle.setRowCount(0);
    String idDepto = "";
    Object sel = comboDepto.getSelectedItem();
    if (sel != null) {
      String s = sel.toString();
      int idx = s.indexOf(" - ");
      if (idx > 0)
        idDepto = s.substring(0, idx).trim();
    }
    try {
      List<Object[]> emps = controlador.empleadosActivos(idDepto);
      for (Object[] e : emps) {
        BigDecimal sueldo = (BigDecimal) e[3];
        BigDecimal fondos = sueldo.multiply(new BigDecimal("0.0833")).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal iess = sueldo.multiply(new BigDecimal("0.0945")).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal bonos = fondos;
        BigDecimal totalIng = sueldo.add(bonos);
        BigDecimal totalEgr = iess;
        BigDecimal neto = totalIng.subtract(totalEgr);
        modeloDetalle.addRow(new Object[] { "", e[1], e[2], e[6], sueldo.toPlainString(),
            BigDecimal.ZERO.toPlainString(), fondos.toPlainString(), totalIng.toPlainString(),
            iess.toPlainString(), BigDecimal.ZERO.toPlainString(), totalEgr.toPlainString(), neto.toPlainString() });
      }
    } catch (SQLException ex) {
      JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
    recalcularTotales();
  }

  private void aplicarRubro() {
    Object empSel = comboEmpleado.getSelectedItem();
    Object rubSel = comboRubro.getSelectedItem();
    if (empSel == null || rubSel == null)
      return;
    String idEmp = empSel.toString();
    int idx = idEmp.indexOf(" - ");
    if (idx > 0)
      idEmp = idEmp.substring(0, idx).trim();

    int fila = -1;
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      if (String.valueOf(modeloDetalle.getValueAt(i, 1)).equals(idEmp)) {
        fila = i;
        break;
      }
    }
    if (fila < 0) {
      JOptionPane.showMessageDialog(this, "Empleado no está en la nómina", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    BigDecimal valor = parseBD(txtValor.getText());
    String rubroStr = rubSel.toString();
    boolean esBono = rubroStr.startsWith("BONO:");
    if (esBono) {
      BigDecimal actual = parseBD(String.valueOf(modeloDetalle.getValueAt(fila, 5)));
      modeloDetalle.setValueAt(String.format("%.2f", actual.add(valor)), fila, 5);
    } else {
      BigDecimal actual = parseBD(String.valueOf(modeloDetalle.getValueAt(fila, 9)));
      modeloDetalle.setValueAt(String.format("%.2f", actual.add(valor)), fila, 9);
    }
    recalcularFila(fila);
  }

  private void recalcularFila(int fila) {
    if (fila < 0 || fila >= modeloDetalle.getRowCount())
      return;
    BigDecimal sueldo = parseBD(String.valueOf(modeloDetalle.getValueAt(fila, 4)));
    BigDecimal bonos = parseBD(String.valueOf(modeloDetalle.getValueAt(fila, 5)));
    BigDecimal fondos = parseBD(String.valueOf(modeloDetalle.getValueAt(fila, 6)));
    BigDecimal iess = parseBD(String.valueOf(modeloDetalle.getValueAt(fila, 8)));
    BigDecimal otrosDesc = parseBD(String.valueOf(modeloDetalle.getValueAt(fila, 9)));
    BigDecimal totalIng = sueldo.add(bonos).add(fondos);
    BigDecimal totalEgr = iess.add(otrosDesc);
    BigDecimal neto = totalIng.subtract(totalEgr);
    modeloDetalle.setValueAt(String.format("%.2f", totalIng), fila, 7);
    modeloDetalle.setValueAt(String.format("%.2f", totalEgr), fila, 10);
    modeloDetalle.setValueAt(String.format("%.2f", neto), fila, 11);
  }

  private void recalcularTotales() {
    BigDecimal totalIng = BigDecimal.ZERO;
    BigDecimal totalIESS = BigDecimal.ZERO;
    BigDecimal totalDesc = BigDecimal.ZERO;
    BigDecimal totalLiquido = BigDecimal.ZERO;
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      recalcularFila(i);
      totalIng = totalIng.add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 7))));
      totalIESS = totalIESS.add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 8))));
      totalDesc = totalDesc.add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 9))));
      totalLiquido = totalLiquido.add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 11))));
    }
    lblTotalIng.setText("Total Ingresos: $" + String.format("%.2f", totalIng));
    lblTotalIESS.setText("Total Aporte IESS Personal: $" + String.format("%.2f", totalIESS));
    lblTotalDesc.setText("Total Otros Descuentos: $" + String.format("%.2f", totalDesc));
    lblTotalLiquido.setText("TOTAL LÍQUIDO A PAGAR: $" + String.format("%.2f", totalLiquido));
  }

  private void guardar() {
    if (modeloDetalle.getRowCount() == 0) {
      JOptionPane.showMessageDialog(this, "No hay empleados en la nómina", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }
    String periodo = periodoSeleccionado();
    String[] partes = periodo.split("-");
    java.sql.Date fechaInicio, fechaFin;
    try {
      fechaInicio = java.sql.Date.valueOf(partes[0] + "-" + partes[1] + "-01");
      YearMonth ym = YearMonth.of(Integer.parseInt(partes[0]), Integer.parseInt(partes[1]));
      fechaFin = java.sql.Date.valueOf(ym.atEndOfMonth());
    } catch (Exception e) {
      JOptionPane.showMessageDialog(this, "Período inválido", "Aviso", JOptionPane.WARNING_MESSAGE);
      return;
    }

    List<DetallePago> detalles = new ArrayList<>();
    for (int i = 0; i < modeloDetalle.getRowCount(); i++) {
      String idEmp = String.valueOf(modeloDetalle.getValueAt(i, 1));
      BigDecimal sueldo = parseBD(String.valueOf(modeloDetalle.getValueAt(i, 4)));
      BigDecimal bonos = parseBD(String.valueOf(modeloDetalle.getValueAt(i, 5)))
          .add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 6))));
      BigDecimal desc = parseBD(String.valueOf(modeloDetalle.getValueAt(i, 8)))
          .add(parseBD(String.valueOf(modeloDetalle.getValueAt(i, 9))));
      BigDecimal neto = parseBD(String.valueOf(modeloDetalle.getValueAt(i, 11)));
      detalles.add(new DetallePago(pagoActual, idEmp, sueldo, bonos, desc, neto, EstadoGeneral.ACTIVO));
    }

    Pago pago = new Pago(pagoActual, null, txtObs.getText().trim(), fechaInicio, fechaFin,
        EstadoDocumento.ABIERTO);
    try {
      controlador.guardar(pago, detalles);
      txtEstado.setText(EstadoDocumento.ABIERTO.getCodigo());
      JOptionPane.showMessageDialog(this, "Rol guardado. Código " + pagoActual, "Guardado",
          JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage(), "Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private void aprobar() {
    if (pagoActual == null)
      return;
    int resp = JOptionPane.showConfirmDialog(this, "¿Aprobar y pagar? Esto generará el asiento contable.",
        "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (resp != JOptionPane.YES_OPTION)
      return;
    try {
      controlador.aprobar(pagoActual);
      txtEstado.setText(EstadoDocumento.CERRADO.getCodigo());
      JOptionPane.showMessageDialog(this, "Rol aprobado y asiento generado", "Aprobado",
          JOptionPane.INFORMATION_MESSAGE);
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void anular() {
    if (pagoActual == null)
      return;
    int resp = JOptionPane.showConfirmDialog(this, "¿Anular el rol?", "Confirmar",
        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (resp != JOptionPane.YES_OPTION)
      return;
    try {
      controlador.cambiarEstado(pagoActual, EstadoDocumento.ANULADO);
      txtEstado.setText(EstadoDocumento.ANULADO.getCodigo());
      JOptionPane.showMessageDialog(this, "Rol anulado", "Anulado", JOptionPane.INFORMATION_MESSAGE);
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