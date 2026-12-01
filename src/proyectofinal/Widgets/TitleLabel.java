package proyectofinal.Widgets;

import javax.swing.JLabel;
import javax.swing.SwingConstants;

import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;

public class TitleLabel extends JLabel {

  public TitleLabel(String texto) {
    super(texto, SwingConstants.CENTER);
    setFont(Tema.fuente(java.awt.Font.BOLD, 22f));
    setForeground(Palette.TITULO);
    setHorizontalAlignment(SwingConstants.CENTER);
    setVerticalAlignment(SwingConstants.CENTER);
  }

  public static TitleLabel principal(String texto) {
    return new TitleLabel(texto);
  }
}
