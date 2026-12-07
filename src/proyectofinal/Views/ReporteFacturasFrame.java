package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;
import proyectofinal.Widgets.AppButton;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.DialogoVistaPreviaImpresion;
import proyectofinal.Widgets.Paginador;
import proyectofinal.Widgets.PanelTitulo;
import proyectofinal.Widgets.TablaUtils;
import proyectofinal.config.Conexion;
import proyectofinal.impresion.ConfiguracionImpresion;
import proyectofinal.impresion.ReporteDocumentoImprimible;

/**
 * Pantalla dedicada al Reporte de Facturas (Entregable P4.4).
 * Sigue la estética de MiTienda con los parámetros desplegables, tabla con %
 * IVA
 * y pie de totales generales (Subtotal, IVA, Total) + paginación X de Y.
 */
public class ReporteFacturasFrame extends JPanel {

  private static final String[] COLUMNAS = {
      "N° Factura", "Fecha", "Cliente", "Ciudad", "Estado", "Subtotal", "IVA", "Total", "% IVA"
  };
  private static final DecimalFormat DEC_FMT = new DecimalFormat("#,##0.00");
  private static final SimpleDateFormat TS_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm");
  private static final DateTimeFormatter FECHA_HORA_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private static final String USUARIO_ACTUAL = "USR_ADMIN";

  private final MainFrame padre;

  private final DefaultComboBoxModel<String> modeloClientes = new DefaultComboBoxModel<>();
  private final DefaultComboBoxModel<String> modeloCiudades = new DefaultComboBoxModel<>();
  private final AppComboBox cbCliente;
  private final AppComboBox cbCiudad;
  private final AppComboBox cbEstado;
  private final AppTextField txtFechaDesde;
  private final AppTextField txtFechaHasta;

  private final JLabel lblCabeceraInfo = new JLabel();
  private final JLabel lblUsuarioPie = new JLabel();
  private final AppTextField txtSubtotalGeneral = crearCampoTotal();
  private final AppTextField txtIvaGeneral = crearCampoTotal();
  private final AppTextField txtTotalGeneral = crearCampoTotal();

  private final DefaultTableModel modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
    @Override
    public boolean isCellEditable(int r, int c) {
      return false;
    }
  };
  private final JTable tabla = new JTable(modeloTabla);
  private final JScrollPane scroll;
  private final Paginador paginador;

  private List<Vector<Object>> ultimasFilas = new ArrayList<>();
  private BigDecimal sumSubtotal = BigDecimal.ZERO;
  private BigDecimal sumIva = BigDecimal.ZERO;
  private BigDecimal sumTotal = BigDecimal.ZERO;

  public ReporteFacturasFrame(MainFrame padre) {
    this.padre = padre;

    setLayout(new BorderLayout(8, 8));
    setBackground(Palette.FONDO);
    setBorder(new EmptyBorder(12, 16, 12, 16));

    // --- NORTE: Título + Cabecera Institucional + Parámetros Desplegables ---
    JPanel norte = new JPanel();
    norte.setOpaque(false);
    norte.setLayout(new BoxLayout(norte, BoxLayout.Y_AXIS));

    PanelTitulo panelTitulo = new PanelTitulo("Reporte de Facturas", Palette.VENTAS);
    // panelTitulo
    // .setSubtitulo(ConfiguracionImpresion.NOMBRE_COMERCIO + " - Módulo Ventas |
    // Vista: vw_rep_facturas_clientes");

    norte.add(panelTitulo);

    // Cabecera institucional del reporte
    JPanel cabeceraCard = new JPanel(new BorderLayout(12, 4));
    cabeceraCard.setBackground(Color.WHITE);
    cabeceraCard.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Palette.BORDE_SUAVE),
        new EmptyBorder(8, 14, 8, 14)));

    JLabel lblEmpresa = new JLabel(ConfiguracionImpresion.NOMBRE_COMERCIO + " | "
        + ConfiguracionImpresion.SUBTITULO_COMERCIO + " - MÓDULO VENTAS");
    lblEmpresa.setFont(Tema.fuente(Font.BOLD, 13f));
    lblEmpresa.setForeground(Palette.TITULO);

    lblCabeceraInfo.setText("Usuario que genera: " + USUARIO_ACTUAL + "   |   Fecha: -");
    lblCabeceraInfo.setFont(Tema.fuente(Font.PLAIN, 12f));
    lblCabeceraInfo.setForeground(Palette.TEXTO_SUAVE);

    cabeceraCard.add(lblEmpresa, BorderLayout.WEST);
    cabeceraCard.add(lblCabeceraInfo, BorderLayout.EAST);
    norte.add(cabeceraCard);

    // Parámetros de selección desplegables (2 filas ordenadas como la referencia)
    JPanel filtrosCard = new JPanel();
    filtrosCard.setOpaque(false);
    filtrosCard.setLayout(new BoxLayout(filtrosCard, BoxLayout.Y_AXIS));
    filtrosCard.setBorder(new EmptyBorder(6, 0, 4, 0));

    JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
    fila1.setOpaque(false);
    cbCliente = new AppComboBox(modeloClientes).tooltip("Seleccionar cliente");
    cbCliente.setPreferredSize(new Dimension(240, 34));
    cbCiudad = new AppComboBox(modeloCiudades).tooltip("Seleccionar ciudad");
    cbCiudad.setPreferredSize(new Dimension(170, 34));
    cbEstado = new AppComboBox("Todos", "ACT", "ABI", "APR", "ANU").tooltip("Estado de la factura");
    cbEstado.setPreferredSize(new Dimension(130, 34));

    fila1.add(etiqueta("Cliente:"));
    fila1.add(cbCliente);
    fila1.add(etiqueta("Ciudad:"));
    fila1.add(cbCiudad);
    fila1.add(etiqueta("Estado:"));
    fila1.add(cbEstado);

    JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
    fila2.setOpaque(false);
    txtFechaDesde = new AppTextField(10).placeholder("YYYY-MM-DD");
    txtFechaDesde.setText("2025-01-01");
    txtFechaHasta = new AppTextField(10).placeholder("YYYY-MM-DD");
    txtFechaHasta.setText(LocalDate.now().toString());

    AppButton btnBuscar = new AppButton("Buscar", "buscar").estiloAccion(Palette.COMPRAS);
    btnBuscar.accion(e -> ejecutarReporte());

    AppButton btnGenerar = new AppButton("Generar Reporte (Vista Previa)", "imprimir")
        .estiloAccion(Palette.INVENTARIOS);
    btnGenerar.accion(e -> abrirVistaPrevia());

    AppButton btnLimpiar = new AppButton("Limpiar", "equis").estiloAccion(Palette.VENTAS);
    btnLimpiar.accion(e -> limpiarFiltros());

    fila2.add(etiqueta("Fecha desde:"));
    fila2.add(txtFechaDesde);
    fila2.add(etiqueta("Fecha hasta:"));
    fila2.add(txtFechaHasta);
    fila2.add(btnBuscar);
    fila2.add(btnGenerar);
    fila2.add(btnLimpiar);

    filtrosCard.add(fila1);
    filtrosCard.add(fila2);
    norte.add(filtrosCard);
    add(norte, BorderLayout.NORTH);

    // --- CENTRO: Tabla estilizada ---
    TablaUtils.estilizar(tabla, 4, false, 5, 6, 7, 8);
    TablaUtils.instalarPillEstado(tabla, 4);
    scroll = TablaUtils.envolverTabla(tabla);
    add(scroll, BorderLayout.CENTER);

    // --- SUR: Pie de página del reporte (Página X de Y + Totales Generales) ---
    JPanel sur = new JPanel(new BorderLayout(12, 6));
    sur.setBackground(Color.WHITE);
    sur.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Palette.BORDE_SUAVE),
        new EmptyBorder(8, 14, 8, 14)));

    paginador = new Paginador(tabla, modeloTabla, scroll, lblUsuarioPie);
    paginador.setAcento(Palette.VENTAS);

    JPanel pieAbajo = new JPanel(new BorderLayout(12, 0));
    pieAbajo.setOpaque(false);

    lblUsuarioPie.setFont(Tema.fuente(Font.BOLD, 12f));
    lblUsuarioPie.setForeground(Palette.TITULO);
    lblUsuarioPie.setVerticalAlignment(SwingConstants.BOTTOM);
    pieAbajo.add(lblUsuarioPie, BorderLayout.WEST);

    JPanel totalesPanel = new JPanel(new GridLayout(3, 2, 10, 4));
    totalesPanel.setOpaque(false);
    totalesPanel.add(etiqueta("Subtotal General:"));
    totalesPanel.add(txtSubtotalGeneral);
    totalesPanel.add(etiqueta("IVA General:"));
    totalesPanel.add(txtIvaGeneral);
    totalesPanel.add(etiqueta("Total General:"));
    totalesPanel.add(txtTotalGeneral);
    pieAbajo.add(totalesPanel, BorderLayout.EAST);

    sur.add(paginador.getBarra(), BorderLayout.NORTH);
    sur.add(pieAbajo, BorderLayout.CENTER);
    add(sur, BorderLayout.SOUTH);

    cargarCombos();
    SwingUtilities.invokeLater(this::ejecutarReporte);
  }

  private static AppTextField crearCampoTotal() {
    AppTextField f = new AppTextField(12);
    f.setText("0.00");
    f.setEditable(false);
    f.setHorizontalAlignment(SwingConstants.RIGHT);
    f.setFont(Tema.fuente(Font.BOLD, 12f));
    f.setBackground(Palette.FONDO_CLARO);
    return f;
  }

  private JLabel etiqueta(String texto) {
    JLabel l = new JLabel(texto);
    l.setFont(Tema.fuente(Font.BOLD, 12f));
    l.setForeground(Palette.TITULO);
    return l;
  }

  private void cargarCombos() {
    modeloClientes.removeAllElements();
    modeloClientes.addElement("Todos");
    modeloCiudades.removeAllElements();
    modeloCiudades.addElement("Todas");

    try (Connection conn = Conexion.get()) {
      try (PreparedStatement ps = conn.prepareStatement(
          "SELECT id_cliente, cli_nombre FROM public.clientes ORDER BY cli_nombre");
          ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          modeloClientes.addElement(rs.getString("id_cliente") + " - " + rs.getString("cli_nombre"));
        }
      }
      try (PreparedStatement ps = conn.prepareStatement(
          "SELECT id_ciudad, ciu_descripcion FROM public.ciudades ORDER BY ciu_descripcion");
          ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          modeloCiudades.addElement(rs.getString("id_ciudad") + " - " + rs.getString("ciu_descripcion"));
        }
      }
    } catch (SQLException ex) {
      Mensajes.errorSql(this, "cargar listas de clientes y ciudades", ex);
    }
  }

  private void limpiarFiltros() {
    cbCliente.setSelectedIndex(0);
    cbCiudad.setSelectedIndex(0);
    cbEstado.setSelectedIndex(0);
    txtFechaDesde.setText("2025-01-01");
    txtFechaHasta.setText(LocalDate.now().toString());
    ejecutarReporte();
  }

  private void ejecutarReporte() {
    String clienteSel = (String) cbCliente.getSelectedItem();
    String ciudadSel = (String) cbCiudad.getSelectedItem();
    String estadoSel = (String) cbEstado.getSelectedItem();
    String fDesde = txtFechaDesde.getText().trim();
    String fHasta = txtFechaHasta.getText().trim();

    StringBuilder sql = new StringBuilder(
        "SELECT id_factura, fecha_emision, cliente, ciudad, estado, subtotal, iva, total, porcentaje_iva "
            + "FROM public.vw_rep_facturas_clientes WHERE 1=1");
    List<Object> params = new ArrayList<>();

    if (clienteSel != null && !"Todos".equals(clienteSel)) {
      String idCli = clienteSel.split(" - ")[0].trim();
      sql.append(" AND id_cliente = ?");
      params.add(idCli);
    }
    if (ciudadSel != null && !"Todas".equals(ciudadSel)) {
      String idCiu = ciudadSel.split(" - ")[0].trim();
      sql.append(" AND id_ciudad = ?");
      params.add(idCiu);
    }
    if (estadoSel != null && !"Todos".equals(estadoSel)) {
      sql.append(" AND estado = ?");
      params.add(estadoSel);
    }
    if (!fDesde.isEmpty()) {
      sql.append(" AND DATE(fecha_emision) >= CAST(? AS date)");
      params.add(fDesde);
    }
    if (!fHasta.isEmpty()) {
      sql.append(" AND DATE(fecha_emision) <= CAST(? AS date)");
      params.add(fHasta);
    }
    sql.append(" ORDER BY fecha_emision DESC, id_factura DESC");

    List<Vector<Object>> filas = new ArrayList<>();
    sumSubtotal = BigDecimal.ZERO;
    sumIva = BigDecimal.ZERO;
    sumTotal = BigDecimal.ZERO;

    try (Connection conn = Conexion.get();
        PreparedStatement ps = conn.prepareStatement(sql.toString())) {
      for (int i = 0; i < params.size(); i++) {
        ps.setObject(i + 1, params.get(i));
      }
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          BigDecimal sub = rs.getBigDecimal("subtotal");
          BigDecimal iva = rs.getBigDecimal("iva");
          BigDecimal tot = rs.getBigDecimal("total");
          BigDecimal pct = rs.getBigDecimal("porcentaje_iva");
          Timestamp ts = rs.getTimestamp("fecha_emision");

          if (sub != null)
            sumSubtotal = sumSubtotal.add(sub);
          if (iva != null)
            sumIva = sumIva.add(iva);
          if (tot != null)
            sumTotal = sumTotal.add(tot);

          Vector<Object> v = new Vector<>(9);
          v.add(rs.getString("id_factura"));
          v.add(ts == null ? "" : TS_FMT.format(ts));
          v.add(rs.getString("cliente"));
          v.add(rs.getString("ciudad"));
          v.add(rs.getString("estado"));
          v.add(DEC_FMT.format(sub == null ? BigDecimal.ZERO : sub));
          v.add(DEC_FMT.format(iva == null ? BigDecimal.ZERO : iva));
          v.add(DEC_FMT.format(tot == null ? BigDecimal.ZERO : tot));
          v.add(DEC_FMT.format(pct == null ? BigDecimal.ZERO : pct) + "%");
          filas.add(v);
        }
      }

      ultimasFilas = filas;
      paginador.setDatos(filas);
      TablaUtils.estilizar(tabla, 4, false, 5, 6, 7, 8);
      TablaUtils.instalarPillEstado(tabla, 4);

      txtSubtotalGeneral.setText(DEC_FMT.format(sumSubtotal));
      txtIvaGeneral.setText(DEC_FMT.format(sumIva));
      txtTotalGeneral.setText(DEC_FMT.format(sumTotal));
      lblCabeceraInfo.setText("Usuario que genera: " + USUARIO_ACTUAL
          + "   |   Fecha: " + LocalDateTime.now().format(FECHA_HORA_FMT));
      lblUsuarioPie.setText(lblUsuarioPie.getText() + " - Usuario: " + USUARIO_ACTUAL);
    } catch (SQLException ex) {
      Mensajes.errorSql(this, "consultar el reporte de facturas (verifica haber ejecutado reportes_p44.sql)", ex);
    }
  }

  private void abrirVistaPrevia() {
    String filtros = "Cliente=" + cbCliente.getSelectedItem()
        + ", Ciudad=" + cbCiudad.getSelectedItem()
        + ", Estado=" + cbEstado.getSelectedItem()
        + ", Desde=" + txtFechaDesde.getText().trim()
        + " Hasta=" + txtFechaHasta.getText().trim();
    String pie = "Subtotal General: $" + DEC_FMT.format(sumSubtotal)
        + " | IVA General: $" + DEC_FMT.format(sumIva)
        + " | Total General: $" + DEC_FMT.format(sumTotal);

    ReporteDocumentoImprimible doc = new ReporteDocumentoImprimible(
        "REPORTE DE FACTURAS",
        "Ventas",
        LocalDateTime.now().format(FECHA_HORA_FMT),
        filtros,
        COLUMNAS,
        ultimasFilas,
        pie);

    new DialogoVistaPreviaImpresion(
        SwingUtilities.getWindowAncestor(this),
        "Reporte de Facturas",
        doc.renderizar()).abrir();
  }
}
