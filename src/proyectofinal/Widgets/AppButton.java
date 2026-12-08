package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionListener;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.SwingConstants;

import proyectofinal.Utils.Iconos;
import proyectofinal.Utils.Palette;

public class AppButton extends JButton {

  private static final int TAM_ACCION = 24;

  public AppButton(String texto, String icono) {
    this(texto, icono, TAM_ACCION);
  }

  public AppButton(String texto, String icono, int tam) {
    super(texto);
    Icon cargado = cargarIcono(icono, tam);
    if (cargado != null) {
      setIcon(cargado);
    }
    setToolTipText(texto);
  }

  public AppButton tooltip(String tooltip) {
    setToolTipText(tooltip);
    return this;
  }

  public AppButton accion(ActionListener listener) {
    addActionListener(listener);
    return this;
  }

  public AppButton estiloAccion(Color fondo) {
    setFont(getFont().deriveFont(Font.BOLD, 12f));
    setBackground(fondo);
    setMargin(new Insets(6, 10, 6, 10));
    return this;
  }

  public AppButton estiloMenu(Color colorTexto, boolean contenidoRelleno, Insets margen,
      int alto, int separacionIconoTexto, int estiloFuente, float tamanoFuente) {
    setFont(getFont().deriveFont(estiloFuente, tamanoFuente));
    setForeground(colorTexto);
    setHorizontalAlignment(SwingConstants.LEFT);
    setHorizontalTextPosition(SwingConstants.RIGHT);
    setIconTextGap(separacionIconoTexto);
    setFocusPainted(false);
    setBorderPainted(false);
    setContentAreaFilled(contenidoRelleno);
    setMargin(margen);
    setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
    return this;
  }

  public AppButton primario() {
    setFont(getFont().deriveFont(Font.BOLD));
    setMargin(new Insets(6, 10, 6, 10));
    return this;
  }

  public AppButton secundario() {
    setFont(getFont().deriveFont(Font.PLAIN));
    return this;
  }

  public AppButton peligro() {
    setFont(getFont().deriveFont(Font.BOLD));
    setForeground(Palette.PELIGRO);
    return this;
  }

  public AppButton build() {
    return this;
  }

  private Icon cargarIcono(String icono, int tam) {
    if (icono == null || icono.trim().isEmpty()) {
      return null;
    }
    return Iconos.imagen(icono, tam);
  }
}
