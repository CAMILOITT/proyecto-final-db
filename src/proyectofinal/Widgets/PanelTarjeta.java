package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;

import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;

public class PanelTarjeta extends JPanel {

  public PanelTarjeta(LayoutManager layout) {
    this(null, layout);
  }

  public PanelTarjeta(String titulo, LayoutManager layout) {
    super(layout);
    setBackground(Color.WHITE);
    if (titulo == null || titulo.trim().isEmpty()) {
      setBorder(BorderFactory.createCompoundBorder(
          new LineBorder(Palette.BORDE_SUAVE, 1),
          javax.swing.BorderFactory.createEmptyBorder(6, 8, 8, 8)));
    } else {
      TitledBorder borde = BorderFactory.createTitledBorder(
          new LineBorder(Palette.BORDE_SUAVE, 1), titulo);
      borde.setTitleJustification(TitledBorder.LEFT);
      borde.setTitleFont(Tema.fuente(java.awt.Font.BOLD, 12f));
      borde.setTitleColor(Palette.TITULO);
      setBorder(BorderFactory.createCompoundBorder(borde,
          javax.swing.BorderFactory.createEmptyBorder(6, 8, 8, 8)));
    }
  }
}
