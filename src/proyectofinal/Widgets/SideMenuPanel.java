package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Palette;
import proyectofinal.Views.MainFrame;

public class SideMenuPanel extends JPanel {

  private final MainFrame padre;
  private final Map<String, AppButton> subBotones = new HashMap<>();
  private final Map<String, JPanel> submenuPorClave = new HashMap<>();
  private final Map<String, AppButton> headers = new HashMap<>();
  private AppButton inicioBtn;

  public SideMenuPanel(MainFrame padre) {
    this.padre = padre;
    setLayout(new BorderLayout());
    setPreferredSize(new Dimension(230, 0));
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(210, 210, 210)));

    JPanel north = new JPanel(new BorderLayout());
    north.setOpaque(false);
    north.setBorder(new EmptyBorder(18, 16, 18, 16));
    JLabel logo = new JLabel("MiTienda");
    logo.setFont(logo.getFont().deriveFont(Font.BOLD, 20f));
    logo.setForeground(Palette.TITULO);
    north.add(logo, BorderLayout.CENTER);
    JLabel sub = new JLabel("Sistema Comercial");
    sub.setFont(sub.getFont().deriveFont(Font.PLAIN, 12f));
    sub.setForeground(Palette.TEXTO_SUAVE);
    north.add(sub, BorderLayout.SOUTH);
    add(north, BorderLayout.NORTH);

    JPanel lista = new JPanel();
    lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
    lista.setOpaque(false);
    lista.setBackground(Color.WHITE);
    lista.setBorder(new EmptyBorder(4, 10, 10, 10));

    // Inicio
    inicioBtn = new AppButton("Inicio", "compras", 20);
    inicioBtn.setFont(inicioBtn.getFont().deriveFont(Font.BOLD, 12f));
    inicioBtn.setForeground(new Color(50, 50, 50));
    inicioBtn.setHorizontalAlignment(SwingConstants.LEFT);
    inicioBtn.setHorizontalTextPosition(SwingConstants.RIGHT);
    inicioBtn.setIconTextGap(10);
    inicioBtn.setFocusPainted(false);
    inicioBtn.setBorderPainted(false);
    inicioBtn.setContentAreaFilled(false);
    inicioBtn.setOpaque(false);
    inicioBtn.setMargin(new java.awt.Insets(4, 10, 4, 10));
    inicioBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
    inicioBtn.setToolTipText("Inicio");
    inicioBtn.accion(e -> padre.mostrar("reportes"));
    inicioBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
    lista.add(inicioBtn);
    lista.add(Box.createVerticalStrut(6));
    subBotones.put("reportes", inicioBtn);

    agregarModulo(lista, "Compras", "compras", Palette.COMPRAS, padre,
        new String[] { "Compras", "Proveedores" },
        new String[] { "compras", "proveedores" });
    agregarModulo(lista, "Inventarios", "inventarios", Palette.INVENTARIOS, padre,
        new String[] { "Productos", "Ajustes" },
        new String[] { "productos", "ajustes" });
    agregarModulo(lista, "Ventas", "ventas", Palette.VENTAS, padre,
        new String[] { "Clientes", "Facturas" },
        new String[] { "clientes", "facturas" });
    agregarModulo(lista, "Talento Humano", "talento", Palette.TALENTO, padre,
        new String[] { "Empleados", "Rol de pago" },
        new String[] { "empleados", "rolpago" });
    agregarModulo(lista, "Contabilidad", "contabilidad", Palette.CONTABILIDAD, padre,
        new String[] { "Cuentas", "Asientos contables" },
        new String[] { "cuentas", "asientos" });
    agregarModulo(lista, "Base de datos", "database", Palette.DATABASE, padre,
        new String[] { "Logs" }, new String[] { "logs" });

    JScrollPane scroll = new JScrollPane(lista);
    scroll.setBorder(null);
    scroll.setOpaque(false);
    scroll.getViewport().setOpaque(false);
    scroll.getViewport().setBackground(Color.WHITE);
    scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.getVerticalScrollBar().setUnitIncrement(16);
    add(scroll, BorderLayout.CENTER);

    JPanel south = new JPanel(new BorderLayout());
    south.setOpaque(false);
    south.setBorder(new EmptyBorder(8, 10, 8, 10));
    AppButton salir = new AppButton("Salir", "regresar", 20);
    salir.setFont(salir.getFont().deriveFont(Font.BOLD, 13f));
    salir.setForeground(Palette.PELIGRO);
    salir.setHorizontalAlignment(SwingConstants.LEFT);
    salir.setHorizontalTextPosition(SwingConstants.RIGHT);
    salir.setIconTextGap(10);
    salir.setFocusPainted(false);
    salir.setBorderPainted(false);
    salir.setContentAreaFilled(false);
    salir.setOpaque(false);
    salir.setMargin(new java.awt.Insets(6, 10, 6, 10));
    salir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    salir.setToolTipText("Salir del sistema");
    salir.accion(e -> {
      if (Mensajes.confirmar(this, "¿Desea salir del sistema?")) {
        System.exit(0);
      }
    });
    salir.setAlignmentX(Component.LEFT_ALIGNMENT);
    south.add(salir, BorderLayout.CENTER);
    add(south, BorderLayout.SOUTH);
  }

  private void agregarModulo(JPanel lista, String titulo, String icono, Color color,
      MainFrame padre, String[] subTitulos, String[] subClaves) {
    AppButton header = new AppButton(titulo, icono, 20);
    header.setFont(header.getFont().deriveFont(Font.BOLD, 13f));
    header.setForeground(Color.BLACK);
    header.setHorizontalAlignment(SwingConstants.LEFT);
    header.setHorizontalTextPosition(SwingConstants.RIGHT);
    header.setIconTextGap(10);
    header.setFocusPainted(false);
    header.setBorderPainted(false);
    header.setContentAreaFilled(false);
    header.setOpaque(false);
    header.setMargin(new java.awt.Insets(6, 10, 6, 10));
    header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    header.setToolTipText("Módulo de " + titulo);
    header.setAlignmentX(Component.LEFT_ALIGNMENT);

    JPanel sub = new JPanel();
    sub.setLayout(new BoxLayout(sub, BoxLayout.Y_AXIS));
    sub.setOpaque(false);
    sub.setVisible(true);
    sub.setBorder(new EmptyBorder(2, 4, 4, 4));

    for (int i = 0; i < subTitulos.length; i++) {
      final String clave = subClaves[i];
      AppButton sb = new AppButton(subTitulos[i], icono, 14);
      sb.setFont(sb.getFont().deriveFont(Font.PLAIN, 12f));
      sb.setForeground(new Color(50, 50, 50));
      sb.setHorizontalAlignment(SwingConstants.LEFT);
      sb.setHorizontalTextPosition(SwingConstants.RIGHT);
      sb.setIconTextGap(8);
      sb.setBorderPainted(false);
      sb.setContentAreaFilled(false);
      sb.setFocusPainted(false);
      sb.setOpaque(false);
      sb.setMargin(new java.awt.Insets(4, 10, 4, 10));
      sb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
      sb.setToolTipText(subTitulos[i]);
      sb.accion(e -> padre.mostrar(clave));
      sb.setAlignmentX(Component.LEFT_ALIGNMENT);
      sub.add(sb);
      sub.add(Box.createVerticalStrut(2));
      subBotones.put(clave, sb);
      submenuPorClave.put(clave, sub);
    }
    int alto = sub.getPreferredSize().height;
    if (alto <= 0) {
      alto = subTitulos.length * 30;
    }
    sub.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto + 8));

    header.accion(e -> {
      sub.setVisible(!sub.isVisible());
      revalidate();
      repaint();
    });

    headers.put(titulo, header);
    lista.add(header);
    lista.add(sub);
    lista.add(Box.createVerticalStrut(4));
  }

  public void marcarActivo(String clave) {
    // reset subbotones
    for (Map.Entry<String, AppButton> e : subBotones.entrySet()) {
      AppButton b = e.getValue();
      b.setFont(b.getFont().deriveFont(Font.PLAIN, 12f));
      if (b == inicioBtn) {
        b.setForeground(new Color(50, 50, 50));
      } else {
        b.setForeground(new Color(50, 50, 50));
      }
    }
    // reset headers
    for (AppButton h : headers.values()) {
      h.setForeground(Color.BLACK);
    }

    if ("reportes".equals(clave)) {
      inicioBtn.setFont(inicioBtn.getFont().deriveFont(Font.BOLD, 12f));
      inicioBtn.setForeground(Palette.TITULO);
      return;
    }

    AppButton activo = subBotones.get(clave);
    if (activo != null) {
      activo.setFont(activo.getFont().deriveFont(Font.BOLD, 12f));
      activo.setForeground(Palette.TITULO);
      JPanel sub = submenuPorClave.get(clave);
      if (sub != null) {
        sub.setVisible(true);
      }
      // find header containing this submenu: search by identity
      for (Map.Entry<String, AppButton> he : headers.entrySet()) {
        // cannot directly map; check if any subBotones of this module? We'll bold header whose submenu contains activo
      }
      // bold header whose submenu contains activo component
      for (Map.Entry<String, AppButton> he : headers.entrySet()) {
        AppButton h = he.getValue();
        // heuristic: header text module contains clave? Instead find parent container
      }
      // Determine header by scanning lista? Use submenu parent
      if (sub != null && sub.getParent() != null) {
        // find preceding header among components
        java.awt.Container parent = sub.getParent();
        int idx = -1;
        for (int i = 0; i < parent.getComponentCount(); i++) {
          if (parent.getComponent(i) == sub) {
            idx = i;
            break;
          }
        }
        if (idx > 0 && parent.getComponent(idx - 1) instanceof AppButton) {
          AppButton h = (AppButton) parent.getComponent(idx - 1);
          h.setForeground(Palette.TITULO);
        }
      }
    }
  }
}