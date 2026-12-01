package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;

public class PanelTitulo extends JPanel {

  private final JLabel subtitulo = new JLabel();
  private final JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));

  public PanelTitulo(String titulo, Color acento) {
    setLayout(new BorderLayout());
    setOpaque(false);
    setBorder(BorderFactory.createCompoundBorder(
        new MatteBorder(0, 0, 1, 0, Palette.BORDE_SUAVE),
        new EmptyBorder(8, 12, 8, 12)));

    JPanel oeste = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    oeste.setOpaque(false);

    JPanel barra = new JPanel();
    barra.setOpaque(true);
    barra.setBackground(acento == null ? Palette.TITULO : acento);
    barra.setPreferredSize(new Dimension(4, 32));
    oeste.add(barra);

    JLabel lblTitulo = new JLabel(titulo == null ? "" : titulo);
    lblTitulo.setFont(Tema.fuente(java.awt.Font.BOLD, 20f));
    lblTitulo.setForeground(Palette.TITULO);
    oeste.add(lblTitulo);

    subtitulo.setFont(Tema.fuente(java.awt.Font.PLAIN, 12f));
    subtitulo.setForeground(Palette.TEXTO_SUAVE);
    subtitulo.setVisible(false);
    oeste.add(subtitulo);

    add(oeste, BorderLayout.WEST);

    acciones.setOpaque(false);
    add(acciones, BorderLayout.EAST);
  }

  public void addAccion(AppButton boton) {
    if (boton != null) {
      acciones.add(boton);
      revalidate();
      repaint();
    }
  }

  public void addAccion(java.awt.Component componente) {
    if (componente != null) {
      acciones.add(componente);
      revalidate();
      repaint();
    }
  }

  public void setSubtitulo(String texto) {
    if (texto == null || texto.trim().isEmpty()) {
      subtitulo.setText("");
      subtitulo.setVisible(false);
    } else {
      subtitulo.setText(texto);
      subtitulo.setVisible(true);
    }
  }
}
