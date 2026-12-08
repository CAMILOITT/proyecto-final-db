package proyectofinal.Widgets;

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
  private final CampoFecha fechaDesde = new CampoFecha();
  private final CampoFecha fechaHasta = new CampoFecha();
  private final int columnaEstado;
  private final int columnaFechaDesde;
  private final int columnaFechaHasta;
  private final Runnable alCambiar;
  private final String opcionTodos;

  private LocalDate desde;
  private LocalDate hasta;

  public FiltrosEstadoFechaPanel(String[] estados, int columnaEstado,
      int columnaFechaDesde, int columnaFechaHasta, Runnable alCambiar) {
    this(TODOS, estados, columnaEstado, columnaFechaDesde, columnaFechaHasta, alCambiar);
  }

  public FiltrosEstadoFechaPanel(String opcionTodos, String[] estados, int columnaEstado,
      int columnaFechaDesde, int columnaFechaHasta, Runnable alCambiar) {
    super(new FlowLayout(FlowLayout.LEFT, 4, 0));
    this.opcionTodos = opcionTodos == null || opcionTodos.isBlank() ? TODOS : opcionTodos;
    this.columnaEstado = columnaEstado;
    this.columnaFechaDesde = columnaFechaDesde;
    this.columnaFechaHasta = columnaFechaHasta;
    this.alCambiar = alCambiar;
    setOpaque(false);

    estado.addItem(this.opcionTodos);
    if (estados != null) {
      for (String opcion : estados) {
        estado.addItem(opcion);
      }
    }
    estado.setPreferredSize(new Dimension(130, 30));
    estado.setToolTipText("Filtrar por estado");
    estado.accion(e -> aplicarCambio());

    fechaDesde.setToolTipText("Fecha inicial del rango");
    fechaHasta.setToolTipText("Fecha final del rango");
    fechaDesde.alCambiar(() -> {
      desde = fechaDesde.getFecha();
      aplicarCambio();
    });
    fechaHasta.alCambiar(() -> {
      hasta = fechaHasta.getFecha();
      aplicarCambio();
    });

    add(new JLabel("Estado:"));
    add(estado);
    add(new JLabel("Desde:"));
    add(fechaDesde);
    add(new JLabel("Hasta:"));
    add(fechaHasta);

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
    if (!opcionTodos.equals(seleccionado)) {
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

  private void limpiar() {
    estado.setSelectedIndex(0);
    desde = null;
    hasta = null;
    fechaDesde.setFecha(null);
    fechaHasta.setFecha(null);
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
