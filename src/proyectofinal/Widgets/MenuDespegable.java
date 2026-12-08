package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import proyectofinal.Utils.Palette;

public class MenuDespegable extends JPanel {

  private final AppButton encabezado;
  private final JPanel opciones = new JPanel();
  private final Map<String, AppButton> botonesPorClave = new HashMap<>();

  public MenuDespegable(String titulo, String icono, Color color,
      String[] subTitulos, String[] subClaves, Consumer<String> alSeleccionar) {
    Objects.requireNonNull(titulo, "El título del menú es obligatorio");
    Objects.requireNonNull(color, "El color del menú es obligatorio");
    Objects.requireNonNull(subTitulos, "Los títulos de las opciones son obligatorios");
    Objects.requireNonNull(subClaves, "Las claves de las opciones son obligatorias");
    Objects.requireNonNull(alSeleccionar, "La acción de selección es obligatoria");

    if (subTitulos.length != subClaves.length) {
      throw new IllegalArgumentException("Cada opción debe tener un título y una clave");
    }

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    setOpaque(false);
    setAlignmentX(Component.LEFT_ALIGNMENT);

    encabezado = new AppButton(titulo, icono, 18);
    encabezado.setFont(encabezado.getFont().deriveFont(Font.BOLD, 13f));
    encabezado.setForeground(Color.BLACK);
    encabezado.setBackground(color);
    encabezado.setHorizontalAlignment(SwingConstants.LEFT);
    encabezado.setHorizontalTextPosition(SwingConstants.RIGHT);
    encabezado.setIconTextGap(10);
    encabezado.setFocusPainted(false);
    encabezado.setBorderPainted(false);
    encabezado.setContentAreaFilled(true);
    encabezado.setMargin(new java.awt.Insets(5, 12, 5, 12));
    encabezado.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
    encabezado.setToolTipText("Módulo de " + titulo);
    encabezado.setAlignmentX(Component.LEFT_ALIGNMENT);

    opciones.setLayout(new BoxLayout(opciones, BoxLayout.Y_AXIS));
    opciones.setVisible(true);
    opciones.setBorder(new EmptyBorder(2, 8, 2, 8));
    
    for (int i = 0; i < subTitulos.length; i++) {
      String subtitulo = Objects.requireNonNull(subTitulos[i], "El título de la opción es obligatorio");
      String clave = Objects.requireNonNull(subClaves[i], "La clave de la opción es obligatoria");
      if (clave.isBlank() || botonesPorClave.containsKey(clave)) {
        throw new IllegalArgumentException("Las claves del menú deben ser únicas y no estar vacías");
      }

      AppButton boton = new AppButton(subtitulo, icono, 14);
      boton.setFont(boton.getFont().deriveFont(Font.PLAIN, 11f));
      boton.setForeground(new Color(70, 70, 70));
      boton.setHorizontalAlignment(SwingConstants.LEFT);
      boton.setHorizontalTextPosition(SwingConstants.RIGHT);
      boton.setIconTextGap(8);
      boton.setBorderPainted(false);
      boton.setContentAreaFilled(false);
      boton.setFocusPainted(false);
      boton.setMargin(new java.awt.Insets(3, 20, 3, 10));
      boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
      boton.setToolTipText(subtitulo);
      boton.accion(e -> alSeleccionar.accept(clave));
      boton.setAlignmentX(Component.LEFT_ALIGNMENT);

      botonesPorClave.put(clave, boton);
      opciones.add(boton);
      opciones.add(Box.createVerticalStrut(1));
    }

    int altoOpciones = opciones.getPreferredSize().height;
    if (altoOpciones <= 0) {
      altoOpciones = subTitulos.length * 27;
    }
    opciones.setMaximumSize(new Dimension(Integer.MAX_VALUE, altoOpciones + 4));

    encabezado.accion(e -> setExpandido(!opciones.isVisible()));
    add(encabezado);
    add(opciones);
  }

  public void setExpandido(boolean expandido) {
    opciones.setVisible(expandido);
    revalidate();
    repaint();
  }

  public void limpiarActivo() {
    encabezado.setForeground(Color.BLACK);
    for (AppButton boton : botonesPorClave.values()) {
      boton.setFont(boton.getFont().deriveFont(Font.PLAIN, 11f));
      boton.setForeground(new Color(70, 70, 70));
    }
  }

  public boolean marcarActivo(String clave) {
    AppButton activo = botonesPorClave.get(clave);
    if (activo == null) {
      return false;
    }
    activo.setFont(activo.getFont().deriveFont(Font.BOLD, 11f));
    activo.setForeground(Palette.TITULO);
    encabezado.setForeground(Palette.TITULO);
    setExpandido(true);
    return true;
  }
}
