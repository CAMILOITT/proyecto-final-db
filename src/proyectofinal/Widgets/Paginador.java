package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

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

    barra = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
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
      contador.setText("Total: " + total + " registro(s) | Página " + (paginaActual + 1) + " de "
          + totalPaginas);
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

    AppButton ant = new AppButton("Anterior", "regresar");
    ant.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    ant.setBorderPainted(false);
    ant.setFocusPainted(false);
    prepararBotonPaginacion(ant);
    ant.setEnabled(paginaActual > 0);
    ant.accion(e -> {
      if (paginaActual > 0) {
        paginaActual--;
        render();
      }
    });
    barra.add(ant.build());

    if (totalPaginas <= 12) {
      for (int i = 0; i < totalPaginas; i++) {
        agregarBotonPagina(i);
      }
    } else {
      agregarBotonPagina(0);
      if (paginaActual > 3) {
        barra.add(new JLabel("..."));
      }
      int inicio = Math.max(1, paginaActual - 2);
      int fin = Math.min(totalPaginas - 2, paginaActual + 2);
      for (int i = inicio; i <= fin; i++) {
        agregarBotonPagina(i);
      }
      if (paginaActual < totalPaginas - 4) {
        barra.add(new JLabel("..."));
      }
      agregarBotonPagina(totalPaginas - 1);
    }

    AppButton sig = new AppButton("Siguiente", "flecha-derecha");
    sig.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    sig.setBorderPainted(false);
    sig.setFocusPainted(false);
    prepararBotonPaginacion(sig);
    sig.setEnabled(paginaActual < totalPaginas - 1);
    sig.accion(e -> {
      if (paginaActual < totalPaginas - 1) {
        paginaActual++;
        render();
      }
    });
    barra.add(sig.build());

    barra.revalidate();
    barra.repaint();
  }

  private void agregarBotonPagina(int indice) {
    AppButton btn = new AppButton(String.valueOf(indice + 1), "");
    btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    btn.setBorderPainted(false);
    btn.setFocusPainted(false);
    prepararBotonPaginacion(btn);
    if (indice == paginaActual) {
      btn.setBackground(acento);
      btn.setForeground(Color.WHITE);
    } else {
      btn.setBackground(new Color(230, 230, 230));
      btn.setForeground(new Color(31, 41, 55));
    }
    btn.accion(e -> {
      paginaActual = indice;
      render();
    });
    barra.add(btn.build());
  }

  private void prepararBotonPaginacion(AppButton btn) {
    btn.setContentAreaFilled(true);
    btn.setOpaque(true);
    btn.setMargin(new java.awt.Insets(4, 8, 4, 8));
    btn.setMinimumSize(new Dimension(38, 32));
    btn.setPreferredSize(new Dimension(38, 32));
    btn.setToolTipText(btn.getText());
  }
}
