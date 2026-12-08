package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;

public class PillRenderer extends JLabel implements TableCellRenderer {

  private Color colorBase = Palette.GRIS_PILL;

  public PillRenderer() {
    setOpaque(false);
    setFont(Tema.fuente(Font.BOLD, 11f));
    setHorizontalAlignment(SwingConstants.CENTER);
  }

  @Override
  public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionado,
      boolean foco, int fila, int columna) {
    String texto = valor == null ? "" : String.valueOf(valor).trim();
    setText(texto);
    colorBase = colorDe(texto);
    if (seleccionado) {
      setForeground(Color.WHITE);
    } else {
      setForeground(colorBase);
    }
    return this;
  }

  @Override
  protected void paintComponent(Graphics g) {
    if (getText() == null || getText().trim().isEmpty()) {
      super.paintComponent(g);
      return;
    }
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    int w = getWidth();
    int h = getHeight();
    int padX = 8;
    int padY = 3;
    int radio = h - 2 * padY;
    if (radio < 4) {
      radio = 4;
    }
    int textoAncho = getFontMetrics(getFont()).stringWidth(getText());
    int pillAncho = textoAncho + padX * 2 + 10;
    int x = (w - pillAncho) / 2;
    int y = padY;
    if (x < 2) {
      x = 2;
    }
    Color fondo;
    if (getForeground() == Color.WHITE) {
      fondo = colorBase;
    } else {
      fondo = new Color(colorBase.getRed(), colorBase.getGreen(), colorBase.getBlue(), 26);
    }
    g2.setColor(fondo);
    g2.fillRoundRect(x, y, pillAncho, h - 2 * padY, radio, radio);
    // punto indicador
    g2.setColor(colorBase);
    int dot = 6;
    g2.fillOval(x + 6, (h - dot) / 2, dot, dot);
    g2.dispose();
    super.paintComponent(g);
  }

  private static Color colorDe(String texto) {
    String t = texto == null ? "" : texto.toLowerCase();
    if (t.equals("can") || t.contains("cancel")) {
      return Palette.PELIGRO;
    }
    if (t.equals("rec") || t.contains("recibida") || t.equals("ent") || t.contains("entregada")) {
      return Palette.EXITO;
    }
    if (t.contains("inact") || t.contains("anul")) {
      if (t.contains("anul")) {
        return Palette.PELIGRO;
      }
      return Palette.GRIS_PILL;
    }
    if (t.contains("apr") || t.contains("aprob") || t.contains("act") || t.contains("cerr")) {
      if (t.contains("cerr")) {
        return Palette.GRIS_PILL;
      }
      return Palette.EXITO;
    }
    if (t.contains("abi") || t.contains("abiert")) {
      return Palette.AZUL_PILL;
    }
    if (t.contains("may") || t.contains("mayor")) {
      return Palette.MORADO_PILL;
    }
    if (t.equals("sí") || t.equals("si")) {
      return Palette.AZUL_PILL;
    }
    if (t.equals("no")) {
      return Palette.GRIS_PILL;
    }
    return Palette.AMBAR_PILL;
  }
}