package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Utils.Iconos;
import proyectofinal.Utils.Palette;

public class Paginador {

  private final JTable tabla;
  private final DefaultTableModel modelo;
  private final JScrollPane scroll;
  private final JLabel contador;
  private final JPanel barra;
  private Color acento = Palette.COMPRAS;

  private List<Vector<Object>> datos = new ArrayList<>();
  private int paginaActual = 0;
  private int pageSize = 10;

  public Paginador(JTable tabla, DefaultTableModel modelo, JScrollPane scroll, JLabel contador) {
    this.tabla = tabla;
    this.modelo = modelo;
    this.scroll = scroll;
    this.contador = contador;

    barra = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
    barra.setOpaque(false);

    if (scroll != null) {
      scroll.addComponentListener(new ComponentAdapter() {
        @Override
        public void componentResized(ComponentEvent e) {
          render();
        }
      });
    }
  }

  public JPanel getBarra() {
    return barra;
  }

  public void setAcento(Color acento) {
    this.acento = acento == null ? Palette.COMPRAS : acento;
  }

  public void setDatos(List<Vector<Object>> datos) {
    this.datos = datos == null ? new ArrayList<>() : new ArrayList<>(datos);
    this.paginaActual = 0;
    render();
  }

  public void render() {
    pageSize = calcularPageSize();
    int total = datos.size();
    int totalPaginas = Math.max(1, (int) Math.ceil((double) total / (double) pageSize));
    if (paginaActual >= totalPaginas) {
      paginaActual = totalPaginas - 1;
    }
    if (paginaActual < 0) {
      paginaActual = 0;
    }

    modelo.setRowCount(0);
    int inicio = paginaActual * pageSize;
    int fin = Math.min(inicio + pageSize, total);
    for (int i = inicio; i < fin; i++) {
      modelo.addRow(new Vector<>(datos.get(i)));
    }

    if (contador != null) {
      contador.setText("Total: " + total + " registro(s)");
    }

    reconstruirBotones(totalPaginas);
  }

  private int calcularPageSize() {
    int h = 0;
    if (scroll != null && scroll.getViewport() != null) {
      h = scroll.getViewport().getHeight();
    }
    int rh = tabla.getRowHeight();
    if (rh <= 0) {
      rh = 40;
    }
    int n = (h > 0) ? (h / rh) : 0;
    if (n < 1) {
      n = 10;
    }
    if (h > 0 && (h % rh) > (rh / 2)) {
      n = n + 1;
    }
    return Math.max(1, n);
  }

  private void reconstruirBotones(int totalPaginas) {
    barra.removeAll();

    AppButton primera = crearBotonNavegacion("regresar", "Primera página", true);
    primera.setEnabled(paginaActual > 0);
    primera.accion(e -> {
      paginaActual = 0;
      render();
    });
    barra.add(primera);

    AppButton anterior = crearBotonNavegacion("regresar", "Página anterior", false);
    anterior.setEnabled(paginaActual > 0);
    anterior.accion(e -> {
      if (paginaActual > 0) {
        paginaActual--;
        render();
      }
    });
    barra.add(anterior);

    if (totalPaginas <= 7) {
      for (int i = 0; i < totalPaginas; i++) {
        agregarBotonPagina(i);
      }
    } else if (paginaActual <= 2) {
      for (int i = 0; i < 3; i++) {
        agregarBotonPagina(i);
      }
      agregarEllipsis();
      agregarBotonPagina(totalPaginas - 1);
    } else if (paginaActual >= totalPaginas - 3) {
      agregarBotonPagina(0);
      agregarEllipsis();
      for (int i = totalPaginas - 3; i < totalPaginas; i++) {
        agregarBotonPagina(i);
      }
    } else {
      agregarBotonPagina(0);
      agregarEllipsis();
      for (int i = paginaActual - 1; i <= paginaActual + 1; i++) {
        agregarBotonPagina(i);
      }
      agregarEllipsis();
      agregarBotonPagina(totalPaginas - 1);
    }

    AppButton siguiente = crearBotonNavegacion("flecha-derecha", "Página siguiente", false);
    siguiente.setEnabled(paginaActual < totalPaginas - 1);
    siguiente.accion(e -> {
      if (paginaActual < totalPaginas - 1) {
        paginaActual++;
        render();
      }
    });
    barra.add(siguiente);

    AppButton ultima = crearBotonNavegacion("flecha-derecha", "Última página", true);
    ultima.setEnabled(paginaActual < totalPaginas - 1);
    ultima.accion(e -> {
      paginaActual = totalPaginas - 1;
      render();
    });
    barra.add(ultima);

    barra.revalidate();
    barra.repaint();
  }

  private AppButton crearBotonNavegacion(String icono, String tooltip, boolean doble) {
    AppButton boton = new AppButton("", icono, 14);
    Icon iconoNavegacion = Iconos.imagenColor(icono, 14, new Color(100, 105, 110));
    if (doble) {
      iconoNavegacion = crearIconoDoble(icono);
    }
    boton.setIcon(iconoNavegacion);
    boton.setToolTipText(tooltip);
    prepararBotonPaginacion(boton);
    boton.setBackground(new Color(245, 245, 243));
    boton.setBorder(BorderFactory.createLineBorder(new Color(235, 235, 232)));
    return boton;
  }

  private Icon crearIconoDoble(String nombre) {
    Icon flecha = Iconos.imagenColor(nombre, 9, new Color(100, 105, 110));
    if (flecha == null) {
      return null;
    }
    return new Icon() {
      @Override
      public void paintIcon(Component componente, Graphics grafico, int x, int y) {
        flecha.paintIcon(componente, grafico, x, y);
        flecha.paintIcon(componente, grafico, x + 6, y);
      }

      @Override
      public int getIconWidth() {
        return flecha.getIconWidth() + 6;
      }

      @Override
      public int getIconHeight() {
        return flecha.getIconHeight();
      }
    };
  }

  private void agregarEllipsis() {
    JLabel ellipsis = new JLabel("...");
    ellipsis.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    ellipsis.setForeground(Palette.TEXTO_SUAVE);
    barra.add(ellipsis);
  }

  private void agregarBotonPagina(int indice) {
    AppButton btn = new AppButton(String.valueOf(indice + 1), "");
    btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    prepararBotonPaginacion(btn);
    if (indice == paginaActual) {
      btn.setBackground(acento);
      btn.setForeground(new Color(31, 41, 55));
      btn.setBorder(BorderFactory.createLineBorder(acento.darker()));
      btn.setFont(btn.getFont().deriveFont(Font.BOLD));
    } else {
      btn.setBackground(Color.WHITE);
      btn.setForeground(new Color(31, 41, 55));
      btn.setBorder(BorderFactory.createLineBorder(new Color(205, 207, 210)));
    }
    btn.setToolTipText("Ir a la página " + (indice + 1));
    btn.accion(e -> {
      paginaActual = indice;
      render();
    });
    barra.add(btn);
  }

  private void prepararBotonPaginacion(AppButton btn) {
    btn.setContentAreaFilled(true);
    btn.setOpaque(true);
    btn.setBorderPainted(true);
    btn.setFocusPainted(false);
    btn.setMargin(new java.awt.Insets(0, 0, 0, 0));
    btn.setMinimumSize(new Dimension(28, 28));
    btn.setPreferredSize(new Dimension(28, 28));
  }
}
