package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalDate;

import javax.swing.JPanel;

public final class CampoFecha extends JPanel {

  private final AppTextField campo = new AppTextField(10);
  private final AppButton calendario = new AppButton("", "calendario", 18);
  private final AppButton limpiar = new AppButton("", "equis", 18);
  private LocalDate fecha;
  private Runnable alCambiar;

  public CampoFecha() {
    super(new BorderLayout(4, 0));
    setOpaque(false);

    campo.setEditable(false);
    campo.setPreferredSize(new Dimension(112, 34));
    campo.setToolTipText("Fecha (yyyy-MM-dd)");
    calendario.setPreferredSize(new Dimension(30, 30));
    calendario.setToolTipText("Seleccionar fecha");
    calendario.accion(e -> seleccionar());
    limpiar.setPreferredSize(new Dimension(30, 30));
    limpiar.setToolTipText("Limpiar fecha");
    limpiar.accion(e -> {
      setFecha(null);
      notificarCambio();
    });

    add(limpiar, BorderLayout.WEST);
    add(campo, BorderLayout.CENTER);
    add(calendario, BorderLayout.EAST);
  }

  public String getText() {
    return campo.getText();
  }

  public void setText(String valor) {
    if (valor == null || valor.isBlank()) {
      setFecha(null);
      return;
    }
    String fechaTexto = valor.trim();
    if (fechaTexto.length() > 10) {
      fechaTexto = fechaTexto.substring(0, 10);
    }
    setFecha(LocalDate.parse(fechaTexto));
  }

  public LocalDate getFecha() {
    return fecha;
  }

  public void setFecha(LocalDate fecha) {
    this.fecha = fecha;
    campo.setText(fecha == null ? "" : fecha.toString());
  }

  public void setEditable(boolean editable) {
    calendario.setEnabled(editable);
    limpiar.setEnabled(editable);
  }

  @Override
  public void setToolTipText(String texto) {
    super.setToolTipText(texto);
    campo.setToolTipText(texto);
    calendario.setToolTipText(texto);
  }

  public void alCambiar(Runnable listener) {
    alCambiar = listener;
  }

  private void seleccionar() {
    LocalDate inicial = fecha == null ? LocalDate.now() : fecha;
    LocalDate seleccionada = DatePickerDialog.seleccionar(this, inicial);
    if (seleccionada != null) {
      setFecha(seleccionada);
      notificarCambio();
    }
  }

  private void notificarCambio() {
    if (alCambiar != null) {
      alCambiar.run();
    }
  }
}
