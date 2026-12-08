package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Vector;

import javax.swing.JLabel;
import javax.swing.JPanel;

public final class FiltrosEstadoFechaPanel extends JPanel {

  private static final String TODOS = "Todos los estados";

  private final AppComboBox estado = new AppComboBox();
  private final AppTextField fechaDesde = new AppTextField(10);
  private final AppTextField fechaHasta = new AppTextField(10);
  private final int columnaEstado;
  private final int columnaFechaDesde;
  private final int columnaFechaHasta;
  private final Runnable alCambiar;

  private LocalDate desde;
  private LocalDate hasta;

  public FiltrosEstadoFechaPanel(String[] estados, int columnaEstado,
      int columnaFechaDesde, int columnaFechaHasta, Runnable alCambiar) {
    super(new FlowLayout(FlowLayout.LEFT, 4, 0));
    this.columnaEstado = columnaEstado;
    this.columnaFechaDesde = columnaFechaDesde;
    this.columnaFechaHasta = columnaFechaHasta;
    this.alCambiar = alCambiar;
    setOpaque(false);

    estado.addItem(TODOS);
    if (estados != null) {
      for (String opcion : estados) {
        estado.addItem(opcion);
      }
    }
    estado.setPreferredSize(new Dimension(130, 30));
    estado.setToolTipText("Filtrar por estado");
    estado.accion(e -> aplicarCambio());

    prepararCampoFecha(fechaDesde, "Fecha inicial del rango");
    prepararCampoFecha(fechaHasta, "Fecha final del rango");

    add(new JLabel("Estado:"));
    add(estado);
    add(new JLabel("Desde:"));
    add(crearSelectorFecha(fechaDesde, true));
    add(new JLabel("Hasta:"));
    add(crearSelectorFecha(fechaHasta, false));

    AppButton limpiar = new AppButton("", "equis", 18);
    limpiar.setPreferredSize(new Dimension(30, 30));
    limpiar.setToolTipText("Limpiar filtros de estado y fechas");
    limpiar.accion(e -> limpiar());
    add(limpiar);
  }

  public boolean coincide(Vector<Object> fila) {
    if (fila == null) {
      return false;
    }
    String seleccionado = String.valueOf(estado.getSelectedItem());
    if (!TODOS.equals(seleccionado)) {
      int separador = seleccionado.indexOf(" - ");
      String codigo = separador > 0 ? seleccionado.substring(0, separador) : seleccionado;
      if (columnaEstado < 0 || columnaEstado >= fila.size()
          || !codigo.equals(String.valueOf(fila.get(columnaEstado)))) {
        return false;
      }
    }

    if (desde == null && hasta == null) {
      return true;
    }
    if (columnaFechaDesde < 0 || columnaFechaDesde >= fila.size()) {
      return false;
    }
    LocalDate fechaRegistroDesde = convertirFecha(fila.get(columnaFechaDesde));
    if (fechaRegistroDesde == null) {
      return false;
    }
    LocalDate fechaRegistroHasta = fechaRegistroDesde;
    if (columnaFechaHasta >= 0 && columnaFechaHasta < fila.size()) {
      LocalDate fechaFinal = convertirFecha(fila.get(columnaFechaHasta));
      if (fechaFinal != null) {
        fechaRegistroHasta = fechaFinal;
      }
    }
    LocalDate limiteHasta = hasta;
    if (limiteHasta == null && desde != null) {
      limiteHasta = LocalDate.now();
    }
    return (desde == null || !fechaRegistroHasta.isBefore(desde))
        && (limiteHasta == null || !fechaRegistroDesde.isAfter(limiteHasta));
  }

  private void prepararCampoFecha(AppTextField campo, String tooltip) {
    campo.setEditable(false);
    campo.setPreferredSize(new Dimension(95, 30));
    campo.setToolTipText(tooltip);
  }

  private JPanel crearSelectorFecha(AppTextField campo, boolean esDesde) {
    JPanel selector = new JPanel(new BorderLayout(4, 0));
    selector.setOpaque(false);
    selector.add(campo, BorderLayout.CENTER);

    AppButton calendario = new AppButton("", "calendario", 18);
    calendario.setPreferredSize(new Dimension(30, 30));
    calendario.setToolTipText(esDesde ? "Seleccionar fecha inicial" : "Seleccionar fecha final");
    calendario.accion(e -> seleccionarFecha(esDesde));
    selector.add(calendario, BorderLayout.EAST);
    return selector;
  }

  private void seleccionarFecha(boolean esDesde) {
    LocalDate actual = esDesde ? desde : hasta;
    LocalDate seleccionada = DatePickerDialog.seleccionar(this, actual == null ? LocalDate.now() : actual);
    if (seleccionada == null) {
      return;
    }
    if (esDesde) {
      desde = seleccionada;
      fechaDesde.setText(seleccionada.toString());
    } else {
      hasta = seleccionada;
      fechaHasta.setText(seleccionada.toString());
    }
    aplicarCambio();
  }

  private void limpiar() {
    estado.setSelectedIndex(0);
    desde = null;
    hasta = null;
    fechaDesde.setText("");
    fechaHasta.setText("");
    aplicarCambio();
  }

  private void aplicarCambio() {
    if (alCambiar != null) {
      alCambiar.run();
    }
  }

  private LocalDate convertirFecha(Object valor) {
    if (valor instanceof java.sql.Timestamp) {
      return ((java.sql.Timestamp) valor).toLocalDateTime().toLocalDate();
    }
    if (valor instanceof java.sql.Date) {
      return ((java.sql.Date) valor).toLocalDate();
    }
    if (valor instanceof LocalDate) {
      return (LocalDate) valor;
    }
    if (valor == null) {
      return null;
    }
    String texto = valor.toString();
    if (texto.length() < 10) {
      return null;
    }
    try {
      return LocalDate.parse(texto.substring(0, 10));
    } catch (DateTimeParseException e) {
      return null;
    }
  }
}
