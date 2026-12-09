package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Controladores.ImportarCsvController;
import proyectofinal.Models.ImportacionFila;
import proyectofinal.Models.ImportacionTabla;
import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;
import proyectofinal.Widgets.Actualizable;
import proyectofinal.Widgets.AppButton;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.DialogoConflictoId;
import proyectofinal.Widgets.PanelTitulo;
import proyectofinal.Widgets.TablaUtils;

public class ImportarCsvFrame extends JPanel implements Actualizable {

  private final MainFrame padre;
  private final ImportarCsvController controller = new ImportarCsvController();

  private final AppComboBox cboTabla = new AppComboBox();
  private final AppComboBox cboSeparador = new AppComboBox("Coma (,)", "Punto y coma (;)", "Tabulación");
  private final JCheckBox chkEncabezado = new JCheckBox("Primera fila es encabezado", true);
  private final JLabel lblArchivo = new JLabel("Ningún archivo seleccionado");
  private final JLabel lblResumen = new JLabel("Total: 0 | Válidas: 0 | Conflictos: 0 | Errores: 0");

  private final DefaultTableModel modeloTabla = new DefaultTableModel() {
    @Override
    public boolean isCellEditable(int row, int column) {
      return false;
    }
  };
  private final JTable tablaPreview = new JTable(modeloTabla);

  private File archivoSeleccionado;
  private ImportacionTabla tablaActual;
  private List<ImportacionFila> filas = new ArrayList<>();

  public ImportarCsvFrame(MainFrame padre) {
    this.padre = padre;
    setLayout(new BorderLayout(8, 8));
    setBackground(Palette.FONDO);
    setBorder(new EmptyBorder(8, 8, 8, 8));

    add(crearNorte(), BorderLayout.NORTH);
    add(crearCentro(), BorderLayout.CENTER);
    add(crearSur(), BorderLayout.SOUTH);

    cargarTablas();
    configurarTablaPreview();
  }

  private JPanel crearNorte() {
    JPanel norte = new JPanel();
    norte.setOpaque(false);
    norte.setLayout(new BoxLayout(norte, BoxLayout.Y_AXIS));

    PanelTitulo titulo = new PanelTitulo("Importar datos", Palette.DATABASE);
    titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
    norte.add(titulo);
    norte.add(Box.createVerticalStrut(6));
    norte.add(crearControles());
    norte.add(Box.createVerticalStrut(6));
    norte.add(crearAviso());
    return norte;
  }

  private JPanel crearControles() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setOpaque(false);
    panel.setAlignmentX(Component.LEFT_ALIGNMENT);
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 1, 1, 1, Palette.BORDE_SUAVE),
        new EmptyBorder(8, 10, 8, 10)));
    panel.setBackground(Palette.FONDO_CLARO);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(4, 4, 4, 4);
    gbc.anchor = GridBagConstraints.WEST;
    gbc.gridy = 0;

    gbc.gridx = 0;
    panel.add(etiqueta("Tabla destino:"), gbc);

    gbc.gridx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 0.35;
    cboTabla.setToolTipText("Seleccione la tabla maestra a importar");
    cboTabla.accion(e -> alCambiarTabla());
    panel.add(cboTabla, gbc);

    gbc.gridx = 2;
    gbc.weightx = 0;
    gbc.fill = GridBagConstraints.NONE;
    AppButton btnArchivo = new AppButton("Seleccionar archivo", "buscar");
    btnArchivo.setToolTipText("Seleccionar un archivo CSV o Excel para importar");
    btnArchivo.accion(e -> seleccionarArchivo());
    panel.add(btnArchivo, gbc);

    gbc.gridx = 3;
    gbc.weightx = 0.65;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    lblArchivo.setFont(Tema.fuente(Font.PLAIN, 12f));
    lblArchivo.setForeground(Palette.TEXTO_SUAVE);
    lblArchivo.setToolTipText("Archivo seleccionado para la importación");
    panel.add(lblArchivo, gbc);

    gbc.gridy = 1;
    gbc.gridx = 0;
    gbc.weightx = 0;
    gbc.fill = GridBagConstraints.NONE;
    panel.add(etiqueta("Separador CSV:"), gbc);

    gbc.gridx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 0.35;
    cboSeparador.setToolTipText("Separador usado por el archivo CSV");
    cboSeparador.accion(e -> {
      if (archivoSeleccionado != null) {
        cargarYPrevisualizar();
      }
    });
    panel.add(cboSeparador, gbc);

    gbc.gridx = 2;
    gbc.gridwidth = 2;
    gbc.weightx = 0;
    gbc.fill = GridBagConstraints.NONE;
    chkEncabezado.setOpaque(false);
    chkEncabezado.setFont(Tema.fuente(Font.PLAIN, 12f));
    chkEncabezado.setToolTipText("Marque si la primera fila del archivo contiene nombres de columnas");
    chkEncabezado.addActionListener(e -> {
      if (archivoSeleccionado != null) {
        cargarYPrevisualizar();
      }
    });
    panel.add(chkEncabezado, gbc);

    return panel;
  }

  private JPanel crearAviso() {
    JPanel aviso = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
    aviso.setOpaque(false);
    aviso.setAlignmentX(Component.LEFT_ALIGNMENT);
    JLabel icono = new JLabel("Aviso:");
    icono.setFont(Tema.fuente(Font.BOLD, 12f));
    icono.setForeground(Palette.AMBAR_PILL);
    aviso.add(icono);

    JLabel texto = new JLabel("La importación es TODO O NADA: si ocurre un error o cancela, no se guardará ningún registro.");
    texto.setFont(Tema.fuente(Font.PLAIN, 12f));
    texto.setForeground(Palette.TEXTO_SUAVE);
    aviso.add(texto);
    return aviso;
  }

  private JPanel crearCentro() {
    JPanel centro = new JPanel(new BorderLayout(6, 6));
    centro.setOpaque(false);
    centro.setBorder(new EmptyBorder(4, 0, 4, 0));

    JLabel tituloPreview = new JLabel("Previsualización (así quedará la importación)");
    tituloPreview.setFont(Tema.fuente(Font.BOLD, 13f));
    tituloPreview.setForeground(Palette.TITULO);
    tituloPreview.setBorder(new EmptyBorder(2, 2, 2, 2));
    centro.add(tituloPreview, BorderLayout.NORTH);

    JScrollPane scroll = TablaUtils.envolverTabla(tablaPreview);
    scroll.setPreferredSize(new Dimension(800, 360));
    centro.add(scroll, BorderLayout.CENTER);
    return centro;
  }

  private JPanel crearSur() {
    JPanel sur = new JPanel(new BorderLayout(8, 8));
    sur.setOpaque(false);
    sur.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 0, 0, 0, Palette.BORDE_SUAVE),
        new EmptyBorder(8, 4, 4, 4)));

    lblResumen.setFont(Tema.fuente(Font.BOLD, 12f));
    lblResumen.setForeground(Palette.TITULO);
    sur.add(lblResumen, BorderLayout.WEST);

    JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    acciones.setOpaque(false);

    AppButton btnValidar = new AppButton("Validar", "aprobar");
    btnValidar.setToolTipText("Validar las filas y revisar conflictos antes de importar");
    btnValidar.accion(e -> validarYResolverConflictos(true));

    AppButton btnImportar = new AppButton("Importar", "guardar").primario();
    btnImportar.setToolTipText("Importar los datos validados a la base de datos");
    btnImportar.accion(e -> importar());

    acciones.add(btnValidar);
    acciones.add(btnImportar);
    sur.add(acciones, BorderLayout.EAST);
    return sur;
  }

  private void configurarTablaPreview() {
    TablaUtils.estilizar(tablaPreview, -1, false);
    tablaPreview.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    tablaPreview.setRowHeight(34);
    tablaPreview.getTableHeader().setReorderingAllowed(false);
  }

  private JLabel etiqueta(String texto) {
    JLabel lbl = new JLabel(texto);
    lbl.setFont(Tema.fuente(Font.BOLD, 12f));
    lbl.setForeground(Palette.TITULO);
    return lbl;
  }

  private void cargarTablas() {
    cboTabla.removeAllItems();
    try {
      List<ImportacionTabla> tablas = controller.tablasSoportadas();
      for (ImportacionTabla t : tablas) {
        String nombre = t.getNombreVisible() == null || t.getNombreVisible().isBlank()
            ? t.getNombreTabla() : t.getNombreVisible();
        cboTabla.addItem(nombre);
      }
      if (cboTabla.getItemCount() > 0) {
        cboTabla.setSelectedIndex(0);
        alCambiarTabla();
      }
    } catch (Exception e) {
      Mensajes.error(this, "No se pudo cargar la lista de tablas para importar: " + e.getMessage());
    }
  }

  private void alCambiarTabla() {
    tablaActual = obtenerTablaSeleccionada();
    filas = new ArrayList<>();
    if (archivoSeleccionado != null) {
      cargarYPrevisualizar();
    } else {
      actualizarPreview();
    }
  }

  private ImportacionTabla obtenerTablaSeleccionada() {
    int idx = cboTabla.getSelectedIndex();
    try {
      List<ImportacionTabla> tablas = controller.tablasSoportadas();
      if (idx >= 0 && idx < tablas.size()) {
        return tablas.get(idx);
      }
    } catch (Exception e) {
      // se reporta al cargar/usar
    }
    return null;
  }

  private void seleccionarArchivo() {
    JFileChooser chooser = new JFileChooser();
    chooser.setDialogTitle("Seleccionar archivo CSV o Excel");
    chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
    chooser.setAcceptAllFileFilterUsed(true);
    FileNameExtensionFilter filtro = new FileNameExtensionFilter(
        "Archivos CSV/Excel (*.csv, *.xlsx, *.xls)", "csv", "xlsx", "xls");
    chooser.addChoosableFileFilter(filtro);
    chooser.setFileFilter(filtro);

    int opcion = chooser.showOpenDialog(SwingUtilities.getWindowAncestor(this));
    if (opcion != JFileChooser.APPROVE_OPTION) {
      return;
    }

    archivoSeleccionado = chooser.getSelectedFile();
    lblArchivo.setText(archivoSeleccionado.getName());
    lblArchivo.setToolTipText(archivoSeleccionado.getAbsolutePath());
    cargarYPrevisualizar();
  }

  private char separadorSeleccionado() {
    int idx = cboSeparador.getSelectedIndex();
    if (idx == 1) {
      return ';';
    }
    if (idx == 2) {
      return '\t';
    }
    return ',';
  }

  private void cargarYPrevisualizar() {
    if (archivoSeleccionado == null) {
      Mensajes.aviso(this, "Seleccione un archivo antes de continuar.");
      return;
    }
    tablaActual = obtenerTablaSeleccionada();
    if (tablaActual == null) {
      Mensajes.aviso(this, "Seleccione una tabla destino.");
      return;
    }
    try {
      List<String[]> datos = controller.leerArchivo(archivoSeleccionado, separadorSeleccionado());
      filas = controller.prepararFilas(tablaActual, datos, chkEncabezado.isSelected());
      controller.validar(tablaActual, filas);
      actualizarPreview();
      if (tieneConflictos()) {
        Mensajes.aviso(this, "Se detectaron conflictos de ID. Use el botón \"Validar\" para resolverlos antes de importar.");
      }
    } catch (Exception e) {
      filas = new ArrayList<>();
      actualizarPreview();
      mostrarErrorLectura(e);
    }
  }

  private void validarYResolverConflictos(boolean mostrarOk) {
    if (!asegurarDatosCargados()) {
      return;
    }
    try {
      controller.validar(tablaActual, filas);
      boolean cancelado = resolverConflictos();
      actualizarPreview();
      if (cancelado) {
        Mensajes.aviso(this, "Importación cancelada. No se importó ningún registro.");
        return;
      }
      if (contarEstado(ImportacionFila.Estado.ERROR) > 0) {
        Mensajes.aviso(this, "La validación encontró errores. Corrija el archivo o los datos antes de importar.");
      } else if (mostrarOk) {
        Mensajes.info(this, "Validación completada. La previsualización está lista para importar.");
      }
    } catch (Exception e) {
      mostrarErrorOperacion("validar los datos", e);
    }
  }

  private boolean resolverConflictos() throws Exception {
    for (int i = 0; i < filas.size(); i++) {
      ImportacionFila fila = filas.get(i);
      if (fila.getEstado() != ImportacionFila.Estado.CONFLICTO_ID) {
        continue;
      }
      boolean resuelto = false;
      while (!resuelto) {
        DialogoConflictoId dialogo = new DialogoConflictoId(
            SwingUtilities.getWindowAncestor(this),
            fila.getNumeroFila(),
            nombreTablaActual(),
            valorSeguro(fila.getIdFinal()));
        DialogoConflictoId.Accion accion = dialogo.mostrar();

        if (accion == DialogoConflictoId.Accion.CANCELAR) {
          return true;
        }

        if (accion == DialogoConflictoId.Accion.AUTOGENERAR) {
          controller.regenerarId(tablaActual, fila, filas);
          controller.validar(tablaActual, filas);
          actualizarPreview();
          resuelto = fila.getEstado() != ImportacionFila.Estado.CONFLICTO_ID;
          if (!resuelto) {
            Mensajes.aviso(this, "El ID generado sigue en conflicto. Intente nuevamente o edítelo manualmente.");
          }
          continue;
        }

        if (accion == DialogoConflictoId.Accion.EDITAR) {
          String nuevoId = dialogo.getIdEditado();
          String error = controller.validarIdManual(tablaActual, fila, nuevoId, filas);
          if (error != null) {
            Mensajes.aviso(this, error);
            continue;
          }
          fila.setIdFinal(nuevoId);
          controller.validar(tablaActual, filas);
          actualizarPreview();
          resuelto = fila.getEstado() != ImportacionFila.Estado.CONFLICTO_ID;
          if (!resuelto) {
            Mensajes.aviso(this, "El ID indicado aún tiene conflicto. Ingrese otro ID.");
          }
        }
      }
      i = -1; // re-evaluar desde el inicio por si la validación cambió estados
    }
    return false;
  }

  private void importar() {
    if (!asegurarDatosCargados()) {
      return;
    }
    try {
      controller.validar(tablaActual, filas);
      boolean cancelado = resolverConflictos();
      actualizarPreview();
      if (cancelado) {
        Mensajes.aviso(this, "Importación cancelada. No se importó ningún registro.");
        return;
      }

      int errores = contarEstado(ImportacionFila.Estado.ERROR);
      int conflictos = contarEstado(ImportacionFila.Estado.CONFLICTO_ID);
      if (errores > 0 || conflictos > 0) {
        Mensajes.aviso(this, "No se puede importar: hay filas con errores o conflictos pendientes. Revise la previsualización.");
        return;
      }

      int total = filas.size();
      if (total == 0) {
        Mensajes.aviso(this, "No hay filas para importar.");
        return;
      }

      boolean confirmar = Mensajes.confirmar(this,
          "Se importarán " + total + " fila(s) en la tabla \"" + nombreTablaActual()
              + "\".\nLa operación es TODO O NADA.\n\n¿Desea continuar?");
      if (!confirmar) {
        return;
      }

      controller.importar(tablaActual, filas);
      controller.validar(tablaActual, filas);
      actualizarPreview();
      Mensajes.info(this, "Importación completada correctamente. Se importaron " + total + " fila(s).");
    } catch (Exception e) {
      mostrarErrorOperacion("importar los datos", e);
      try {
        if (tablaActual != null && filas != null && !filas.isEmpty()) {
          controller.validar(tablaActual, filas);
          actualizarPreview();
        }
      } catch (Exception ignored) {
        // mantener el mensaje original
      }
    }
  }

  private boolean asegurarDatosCargados() {
    if (archivoSeleccionado == null) {
      Mensajes.aviso(this, "Seleccione un archivo CSV o Excel para continuar.");
      return false;
    }
    if (tablaActual == null) {
      Mensajes.aviso(this, "Seleccione la tabla destino.");
      return false;
    }
    if (filas == null || filas.isEmpty()) {
      cargarYPrevisualizar();
    }
    if (filas == null || filas.isEmpty()) {
      Mensajes.aviso(this, "No hay filas para previsualizar/importar.");
      return false;
    }
    return true;
  }

  private void actualizarPreview() {
    construirColumnas();
    modeloTabla.setRowCount(0);

    if (tablaActual == null) {
      actualizarResumen();
      return;
    }

    List<String> columnas = columnasTabla();
    for (ImportacionFila fila : filas) {
      Vector<Object> row = new Vector<>();
      row.add(fila.getNumeroFila());
      row.add(nombreEstado(fila.getEstado()));
      row.add(valorSeguro(fila.getIdFinal()));
      row.add(valorSeguro(fila.getMensaje()));
      java.util.Map<String, String> valores = fila.getValoresFinales();
      for (String col : columnas) {
        String v = valores == null ? "" : valores.get(col);
        row.add(valorSeguro(v));
      }
      modeloTabla.addRow(row);
    }

    aplicarRenderers();
    ajustarAnchos();
    actualizarResumen();
  }

  private void construirColumnas() {
    Vector<String> columnas = new Vector<>();
    columnas.add("Fila");
    columnas.add("Estado");
    columnas.add("ID final");
    columnas.add("Observación");
    for (String c : columnasTabla()) {
      columnas.add(c);
    }
    modeloTabla.setColumnIdentifiers(columnas);
  }

  private List<String> columnasTabla() {
    List<String> nombres = new ArrayList<>();
    if (tablaActual == null || tablaActual.getColumnas() == null) {
      return nombres;
    }
    for (Object col : tablaActual.getColumnas()) {
      nombres.add(etiquetaColumna(col));
    }
    return nombres;
  }

  private String etiquetaColumna(Object col) {
    if (col == null) {
      return "";
    }
    try {
      Object etiqueta = col.getClass().getMethod("getEtiqueta").invoke(col);
      if (etiqueta != null && !etiqueta.toString().isBlank()) {
        return etiqueta.toString();
      }
    } catch (Exception ignored) {
      // fallback abajo
    }
    try {
      Object nombre = col.getClass().getMethod("getNombre").invoke(col);
      if (nombre != null) {
        return nombre.toString();
      }
    } catch (Exception ignored) {
      // fallback abajo
    }
    return String.valueOf(col);
  }

  private void aplicarRenderers() {
    DefaultTableCellRenderer estadoRenderer = new DefaultTableCellRenderer() {
      @Override
      public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
          boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        String estado = value == null ? "" : value.toString();
        if (!isSelected) {
          c.setBackground(colorEstado(estado));
          c.setForeground(Color.DARK_GRAY);
        }
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(getFont().deriveFont(Font.BOLD));
        return c;
      }
    };

    if (tablaPreview.getColumnCount() > 1) {
      tablaPreview.getColumnModel().getColumn(1).setCellRenderer(estadoRenderer);
    }
    if (tablaPreview.getColumnCount() > 0) {
      DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
      derecha.setHorizontalAlignment(SwingConstants.RIGHT);
      tablaPreview.getColumnModel().getColumn(0).setCellRenderer(derecha);
    }
  }

  private void ajustarAnchos() {
    if (tablaPreview.getColumnCount() == 0) {
      return;
    }
    setAncho(0, 55);
    setAncho(1, 110);
    setAncho(2, 120);
    setAncho(3, 280);
    for (int i = 4; i < tablaPreview.getColumnCount(); i++) {
      setAncho(i, 150);
    }
  }

  private void setAncho(int col, int ancho) {
    if (col >= 0 && col < tablaPreview.getColumnCount()) {
      tablaPreview.getColumnModel().getColumn(col).setPreferredWidth(ancho);
    }
  }

  private void actualizarResumen() {
    int total = filas == null ? 0 : filas.size();
    int validas = contarEstado(ImportacionFila.Estado.VALIDA) + contarEstado(ImportacionFila.Estado.IMPORTADA);
    int conflictos = contarEstado(ImportacionFila.Estado.CONFLICTO_ID);
    int errores = contarEstado(ImportacionFila.Estado.ERROR);
    int pendientes = contarEstado(ImportacionFila.Estado.PENDIENTE);
    lblResumen.setText("Total: " + total + " | Válidas: " + validas + " | Conflictos: " + conflictos
        + " | Errores: " + errores + " | Pendientes: " + pendientes);
  }

  private int contarEstado(ImportacionFila.Estado estado) {
    if (filas == null || estado == null) {
      return 0;
    }
    int total = 0;
    for (ImportacionFila fila : filas) {
      if (fila.getEstado() == estado) {
        total++;
      }
    }
    return total;
  }

  private boolean tieneConflictos() {
    return contarEstado(ImportacionFila.Estado.CONFLICTO_ID) > 0;
  }

  private Color colorEstado(String estado) {
    switch (estado) {
      case "Válida":
      case "Importada":
        return new Color(220, 245, 225);
      case "Conflicto ID":
        return new Color(255, 244, 204);
      case "Error":
        return new Color(255, 225, 225);
      default:
        return new Color(245, 245, 245);
    }
  }

  private String nombreEstado(ImportacionFila.Estado estado) {
    if (estado == null) {
      return "Pendiente";
    }
    switch (estado) {
      case VALIDA:
        return "Válida";
      case ERROR:
        return "Error";
      case CONFLICTO_ID:
        return "Conflicto ID";
      case IMPORTADA:
        return "Importada";
      case PENDIENTE:
      default:
        return "Pendiente";
    }
  }

  private String valorSeguro(String valor) {
    return valor == null ? "" : valor;
  }

  private String nombreTablaActual() {
    if (tablaActual == null) {
      return "";
    }
    String visible = tablaActual.getNombreVisible();
    if (visible != null && !visible.isBlank()) {
      return visible;
    }
    return valorSeguro(tablaActual.getNombreTabla());
  }

  private void mostrarErrorLectura(Exception e) {
    if (e instanceof SQLException) {
      Mensajes.errorSql(this, "leer el archivo para importación", (SQLException) e);
      return;
    }
    String msg = e.getMessage();
    if (msg == null || msg.isBlank()) {
      msg = "No se pudo leer el archivo seleccionado.";
    }
    Mensajes.error(this, msg);
  }

  private void mostrarErrorOperacion(String accion, Exception e) {
    if (e instanceof SQLException) {
      Mensajes.errorSql(this, accion, (SQLException) e);
      return;
    }
    String msg = e.getMessage();
    if (msg == null || msg.isBlank()) {
      msg = "Ocurrió un error al " + accion + ".";
    }
    Mensajes.error(this, msg);
  }

  @Override
  public void alMostrar() {
    if (tablaActual == null) {
      tablaActual = obtenerTablaSeleccionada();
    }
    if (tablaActual != null && modeloTabla.getColumnCount() == 0) {
      actualizarPreview();
    }
  }
}
