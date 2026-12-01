package proyectofinal.Widgets;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

import proyectofinal.Utils.Palette;

public class CabeceraPanel extends JPanel {

  private final GridBagLayout layout = new GridBagLayout();
  private final GridBagConstraints gbc = new GridBagConstraints();

  public CabeceraPanel(String titulo) {
    setLayout(layout);
    setBackground(Palette.FONDO_BLANCO);
    setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Palette.BORDE_SUAVE),
        titulo, TitledBorder.LEFT, TitledBorder.TOP,
        new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12), Palette.TITULO));
    gbc.insets = new Insets(4, 6, 4, 6);
    gbc.anchor = GridBagConstraints.WEST;
  }

  public CabeceraPanel addEtiqueta(String texto, int x, int y) {
    gbc.gridx = x;
    gbc.gridy = y;
    gbc.fill = GridBagConstraints.NONE;
    gbc.weightx = 0;
    gbc.gridwidth = 1;
    add(new JLabel(texto), gbc);
    return this;
  }

  public CabeceraPanel addCampo(java.awt.Component c, int x, int y, int ancho, double peso) {
    gbc.gridx = x;
    gbc.gridy = y;
    gbc.gridwidth = ancho;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = peso;
    add(c, gbc);
    gbc.gridwidth = 1;
    return this;
  }
}