package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Models.DefinicionReporte;
import proyectofinal.Repositories.ReportesRepository;
import proyectofinal.Repositories.ReportesRepository.ResultadoReporte;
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
import proyectofinal.impresion.ConfiguracionImpresion;
import proyectofinal.impresion.ReporteDocumentoImprimible;

/**
 * Pantalla del entregable P4.4 (Reportes o Informes).
 * Integra: VIEWs + INDEX en PostgreSQL, parámetros desplegables,
 * cabecera/pie del reporte, paginación y vista previa de impresión.
 */
public class ReportesFrame extends JPanel {

  private static final DecimalFormat DEC_FMT = new DecimalFormat("#,##0.00");
  private static final DateTimeFormatter FECHA_HORA_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private final ReportesRepository repo = new ReportesRepository();
  private final List<DefinicionReporte> catalogo;

  private final PanelTitulo panelTitulo;
  private final JLabel lblEmpresa = new JLabel();
  private final JLabel lblCabeceraReporte = new JLabel();
  private final JLabel lblFechaGeneracion = new JLabel();

  private final AppComboBox cbModulo;
  private final DefaultComboBoxModel<String> modeloReportes = new DefaultComboBoxModel<>();
  private final AppComboBox cbReporte;
  private final AppComboBox cbOperador;
  private final AppTextField txtBuscar;
  private final AppComboBox cbEstado;
  private final AppComboBox cbPeriodo;

  private final DefaultTableModel modeloTabla = new DefaultTableModel() {
    @Override
    public boolean isCellEditable(int r, int c) {
      return false;
    }
  };
  private final JTable tabla = new JTable(modeloTabla);
  private final JScrollPane scroll;
  private final JLabel lblContador = new JLabel("Total: 0 registro(s) | Página 1 de 1");
  private final JLabel lblTotalesPie = new JLabel("Totales: -");
  private final Paginador paginador;

  private List<DefinicionReporte> reportesFiltrados = new ArrayList<>();
  private DefinicionReporte reporteActual;
  private List<Vector<Object>> ultimasFilas = new ArrayList<>();
  private String ultimoResumenPie = "";
  private boolean actualizandoComboReportes;

  public ReportesFrame(MainFrame padre) {
    this.catalogo = repo.obtenerCatalogo();

    setLayout(new BorderLayout(8, 8));
    setBackground(Palette.FONDO);
    setBorder(new EmptyBorder(12, 16, 12, 16));

    // --- NORTE: Título + Cabecera del Reporte + Parámetros Desplegables ---
    JPanel norte = new JPanel();
    norte.setOpaque(false);
    norte.setLayout(new BoxLayout(norte, BoxLayout.Y_AXIS));

    panelTitulo = new PanelTitulo("Reportes e Informes", Palette.HOME_AZUL);
    // panelTitulo.setSubtitulo("Consultas consolidadas mediante VIEW e INDEX en
    // PostgreSQL");

    // AppButton btnVistaPrevia = new AppButton("Vista Previa",
    // "imprimir").estiloAccion(Palette.COMPRAS);
    // btnVistaPrevia.tooltip("Mostrar cabecera, detalle y pie del reporte listo
    // para imprimir");
    // btnVistaPrevia.accion(e -> abrirVistaPrevia());
    // panelTitulo.addAccion(btnVistaPrevia);

    AppButton btnCsv = new AppButton("Exportar CSV", "guardar").estiloAccion(Palette.INVENTARIOS);
    btnCsv.tooltip("Exportar resultados del reporte actual a CSV");
    btnCsv.accion(e -> exportarCsv());
    panelTitulo.addAccion(btnCsv);
    norte.add(panelTitulo);

    // Cabecera institucional del reporte
    JPanel cabeceraCard = new JPanel(new BorderLayout(12, 4));
    cabeceraCard.setBackground(Color.WHITE);
    cabeceraCard.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Palette.BORDE_SUAVE),
        new EmptyBorder(10, 14, 10, 14)));

    lblEmpresa.setText(ConfiguracionImpresion.NOMBRE_COMERCIO + " | " + ConfiguracionImpresion.SUBTITULO_COMERCIO);
    lblEmpresa.setFont(Tema.fuente(Font.BOLD, 13f));
    lblEmpresa.setForeground(Palette.TITULO);

    lblCabeceraReporte.setText("Seleccione un reporte para generar");
    lblCabeceraReporte.setFont(Tema.fuente(Font.PLAIN, 12f));
    lblCabeceraReporte.setForeground(Palette.HOME_TITULO);

    lblFechaGeneracion.setText("Generado: -");
    lblFechaGeneracion.setFont(Tema.fuente(Font.PLAIN, 11f));
    lblFechaGeneracion.setForeground(Palette.TEXTO_SUAVE);

    JPanel cabIzq = new JPanel();
    cabIzq.setOpaque(false);
    cabIzq.setLayout(new BoxLayout(cabIzq, BoxLayout.Y_AXIS));
    cabIzq.add(lblEmpresa);
    cabIzq.add(lblCabeceraReporte);
    cabeceraCard.add(cabIzq, BorderLayout.WEST);
    cabeceraCard.add(lblFechaGeneracion, BorderLayout.EAST);
    norte.add(cabeceraCard);

    // Barra de parámetros de selección desplegables
    JPanel barraFiltros = new JPanel();
    barraFiltros.setOpaque(false);
    barraFiltros.setLayout(new BoxLayout(barraFiltros, BoxLayout.Y_AXIS));
    barraFiltros.setAlignmentX(LEFT_ALIGNMENT);
    JPanel filaFiltrosPrincipales = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    filaFiltrosPrincipales.setOpaque(false);
    filaFiltrosPrincipales.setAlignmentX(LEFT_ALIGNMENT);
    JPanel filaFiltrosSecundarios = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    filaFiltrosSecundarios.setOpaque(false);
    filaFiltrosSecundarios.setAlignmentX(LEFT_ALIGNMENT);

    cbModulo = new AppComboBox("Todos", "Compras", "Inventarios", "Ventas", "Talento Humano", "Contabilidad")
        .tooltip("Filtrar reportes por módulo ERP");
    cbReporte = new AppComboBox(modeloReportes).tooltip("Seleccionar vista de reporte");
    cbOperador = new AppComboBox("Contiene", "Comienza por", "=").tooltip("Operador de búsqueda");
    txtBuscar = new AppTextField(16).placeholder("Valor a buscar...");
    cbEstado = new AppComboBox("Todos", "ACT", "INA", "ABI", "APR", "ANU", "MAY", "CER")
        .tooltip("Filtrar por estado");
    cbPeriodo = new AppComboBox("Todos", "Hoy", "Este mes", "Este año", "Año 2025")
        .tooltip("Filtrar por período");
    cbModulo.setPreferredSize(new Dimension(135, 34));
    cbReporte.setPreferredSize(new Dimension(235, 34));
    cbOperador.setPreferredSize(new Dimension(145, 34));
    txtBuscar.setPreferredSize(new Dimension(190, 34));
    cbEstado.setPreferredSize(new Dimension(135, 34));
    cbPeriodo.setPreferredSize(new Dimension(135, 34));

    AppButton btnGenerar = new AppButton("Generar", "buscar").primario();
    btnGenerar.setBackground(Palette.HOME_AZUL);
    btnGenerar.setForeground(Color.WHITE);
    btnGenerar.accion(e -> ejecutarReporte());

    AppButton btnLimpiar = new AppButton("Limpiar", "equis").secundario();
    btnLimpiar.accion(e -> limpiarFiltros());

    filaFiltrosPrincipales.add(etiqueta("Módulo:"));
    filaFiltrosPrincipales.add(cbModulo);
    filaFiltrosPrincipales.add(etiqueta("Reporte:"));
    filaFiltrosPrincipales.add(cbReporte);
    filaFiltrosPrincipales.add(etiqueta("Filtro:"));
    filaFiltrosPrincipales.add(cbOperador);
    filaFiltrosPrincipales.add(txtBuscar);
    filaFiltrosSecundarios.add(etiqueta("Estado:"));
    filaFiltrosSecundarios.add(cbEstado);
    filaFiltrosSecundarios.add(etiqueta("Período:"));
    filaFiltrosSecundarios.add(cbPeriodo);
    filaFiltrosSecundarios.add(btnGenerar);
    filaFiltrosSecundarios.add(btnLimpiar);
    barraFiltros.add(filaFiltrosPrincipales);
    barraFiltros.add(filaFiltrosSecundarios);
    norte.add(barraFiltros);

    add(norte, BorderLayout.NORTH);

    // --- CENTRO: Tabla paginada ---
    scroll = TablaUtils.envolverTabla(tabla);
    add(scroll, BorderLayout.CENTER);

    // --- SUR: Pie de página del reporte (Totales + Paginación X de Y) ---
    JPanel sur = new JPanel(new BorderLayout(8, 4));
    sur.setBackground(Color.WHITE);
    sur.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Palette.BORDE_SUAVE),
        new EmptyBorder(6, 12, 6, 12)));

    paginador = new Paginador(tabla, modeloTabla, scroll, lblContador);
    paginador.setAcento(Palette.HOME_AZUL);

    lblTotalesPie.setFont(Tema.fuente(Font.BOLD, 12f));
    lblTotalesPie.setForeground(Palette.TITULO);

    lblContador.setFont(Tema.fuente(Font.PLAIN, 12f));
    lblContador.setForeground(Palette.TEXTO_SUAVE);

    JPanel pieInfo = new JPanel(new BorderLayout());
    pieInfo.setOpaque(false);
    pieInfo.add(lblTotalesPie, BorderLayout.WEST);
    pieInfo.add(lblContador, BorderLayout.EAST);

    sur.add(paginador.getBarra(), BorderLayout.CENTER);
    sur.add(pieInfo, BorderLayout.SOUTH);
    add(sur, BorderLayout.SOUTH);

    // Eventos
    cbModulo.accion(e -> actualizarComboReportes());
    cbReporte.accion(e -> {
      if (actualizandoComboReportes) {
        return;
      }
      int idx = cbReporte.getSelectedIndex();
      if (idx >= 0 && idx < reportesFiltrados.size()) {
        reporteActual = reportesFiltrados.get(idx);
        ejecutarReporte();
      }
    });
    txtBuscar.addActionListener(e -> ejecutarReporte());

    actualizarComboReportes();
  }

  private JLabel etiqueta(String texto) {
    JLabel l = new JLabel(texto);
    l.setFont(Tema.fuente(Font.BOLD, 12f));
    l.setForeground(Palette.TITULO);
    return l;
  }

  private void actualizarComboReportes() {
    String mod = (String) cbModulo.getSelectedItem();
    reportesFiltrados.clear();
    actualizandoComboReportes = true;
    try {
      modeloReportes.removeAllElements();
      for (DefinicionReporte r : catalogo) {
        if ("Todos".equals(mod) || r.getModulo().equalsIgnoreCase(mod)) {
          reportesFiltrados.add(r);
          modeloReportes.addElement(r.toString());
        }
      }
      if (!reportesFiltrados.isEmpty()) {
        cbReporte.setSelectedIndex(0);
        reporteActual = reportesFiltrados.get(0);
      }
    } finally {
      actualizandoComboReportes = false;
    }
    if (!reportesFiltrados.isEmpty()) {
      SwingUtilities.invokeLater(this::ejecutarReporte);
    }
  }

  private void limpiarFiltros() {
    cbOperador.setSelectedIndex(0);
    txtBuscar.setText("");
    cbEstado.setSelectedIndex(0);
    cbPeriodo.setSelectedIndex(0);
    ejecutarReporte();
  }

  private void ejecutarReporte() {
    if (reporteActual == null) {
      return;
    }
    String op = (String) cbOperador.getSelectedItem();
    String txt = txtBuscar.getText();
    String est = (String) cbEstado.getSelectedItem();
    String per = (String) cbPeriodo.getSelectedItem();

    try {
      ResultadoReporte res = repo.ejecutar(reporteActual, op, txt, est, per);
      ultimasFilas = res.filas;

      modeloTabla.setDataVector(new Vector<>(), vector(reporteActual.getEncabezados()));
      TablaUtils.estilizar(tabla, reporteActual.getColEstado(), false, reporteActual.getColumnasDerecha());
      if (reporteActual.getColEstado() >= 0) {
        TablaUtils.instalarPillEstado(tabla, reporteActual.getColEstado());
      }

      paginador.setAcento(reporteActual.getAcento());
      paginador.setDatos(ultimasFilas);

      // Actualizar cabecera del reporte
      String ahora = LocalDateTime.now().format(FECHA_HORA_FMT);
      lblCabeceraReporte.setText("Reporte: " + reporteActual.getTitulo()
          + "  |  Vista: " + reporteActual.getVistaSql()
          + "  |  Estado: " + est + "  |  Período: " + per);
      lblFechaGeneracion.setText("Generado: " + ahora);

      // Actualizar pie de página con totales
      ultimoResumenPie = construirResumenPie(reporteActual, res.totalesPorColumna);
      lblTotalesPie.setText(ultimoResumenPie);
    } catch (SQLException ex) {
      Mensajes.errorSql(this, "generar el reporte (verifica haber ejecutado reportes_p44.sql)", ex);
    }
  }

  private String construirResumenPie(DefinicionReporte rep, Map<Integer, BigDecimal> totales) {
    if (totales.isEmpty()) {
      return "Resumen: " + ultimasFilas.size() + " registro(s) mostrados.";
    }
    StringBuilder sb = new StringBuilder("Totales del reporte: ");
    boolean primero = true;
    for (int col : rep.getColumnasSumar()) {
      BigDecimal val = totales.getOrDefault(col, BigDecimal.ZERO);
      if (!primero) {
        sb.append("  |  ");
      }
      sb.append(rep.getEncabezados()[col]).append(": ").append(DEC_FMT.format(val));
      primero = false;
    }
    return sb.toString();
  }

  private void abrirVistaPrevia() {
    if (reporteActual == null) {
      return;
    }
    String filtros = "Operador=" + cbOperador.getSelectedItem()
        + ", Texto='" + txtBuscar.getText().trim() + "'"
        + ", Estado=" + cbEstado.getSelectedItem()
        + ", Período=" + cbPeriodo.getSelectedItem();
    ReporteDocumentoImprimible doc = new ReporteDocumentoImprimible(
        reporteActual.getTitulo(),
        reporteActual.getModulo(),
        LocalDateTime.now().format(FECHA_HORA_FMT),
        filtros,
        reporteActual.getEncabezados(),
        ultimasFilas,
        ultimoResumenPie);
    new DialogoVistaPreviaImpresion(
        SwingUtilities.getWindowAncestor(this),
        reporteActual.getTitulo(),
        doc.renderizar()).abrir();
  }

  private void exportarCsv() {
    if (reporteActual == null || ultimasFilas.isEmpty()) {
      Mensajes.aviso(this, "No hay datos para exportar.");
      return;
    }
    JFileChooser fc = new JFileChooser();
    fc.setSelectedFile(new File(reporteActual.getClave().toLowerCase() + ".csv"));
    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
      return;
    }
    try (PrintWriter pw = new PrintWriter(new FileWriter(fc.getSelectedFile(), StandardCharsets.UTF_8))) {
      pw.println(String.join(",", reporteActual.getEncabezados()));
      for (Vector<Object> fila : ultimasFilas) {
        List<String> celdas = new ArrayList<>(fila.size());
        for (Object o : fila) {
          String s = o == null ? "" : o.toString().replace("\"", "\"\"");
          celdas.add("\"" + s + "\"");
        }
        pw.println(String.join(",", celdas));
      }
      Mensajes.info(this, "Reporte exportado correctamente.");
    } catch (Exception ex) {
      Mensajes.error(this, "No se pudo exportar el CSV: " + ex.getMessage());
    }
  }

  private Vector<String> vector(String[] arr) {
    Vector<String> v = new Vector<>(arr.length);
    for (String s : arr) {
      v.add(s);
    }
    return v;
  }
}
