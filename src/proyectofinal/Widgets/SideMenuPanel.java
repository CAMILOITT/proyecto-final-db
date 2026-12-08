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
  private final Map<String, MenuDespegable> modulos = new HashMap<>();
  private final Map<String, MenuDespegable> moduloPorClave = new HashMap<>();
  private AppButton inicioBtn;

  public SideMenuPanel(MainFrame padre) {
    this.padre = padre;
    setLayout(new BorderLayout());
    setPreferredSize(new Dimension(230, 0));
    setBackground(Palette.FONDO);
    setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Palette.BORDE_SUAVE));

    JPanel north = new JPanel(new BorderLayout());
    north.setBorder(new EmptyBorder(16, 14, 16, 14));

    JLabel logo = new JLabel("MiTienda");
    logo.setFont(logo.getFont().deriveFont(Font.BOLD, 18f));
    logo.setForeground(Palette.TITULO);
    north.add(logo, BorderLayout.CENTER);

    JLabel sub = new JLabel("Sistema Comercial");
    sub.setFont(sub.getFont().deriveFont(Font.PLAIN, 11f));
    sub.setForeground(Palette.TEXTO_SUAVE);
    north.add(sub, BorderLayout.SOUTH);

    add(north, BorderLayout.NORTH);

    JPanel lista = new JPanel();
    lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
    lista.setBackground(Palette.FONDO);
    lista.setBorder(new EmptyBorder(2, 8, 2, 8));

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
    inicioBtn.setMargin(new java.awt.Insets(4, 10, 4, 10));
    inicioBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
    inicioBtn.setToolTipText("Inicio");
    inicioBtn.accion(e -> padre.mostrar("reportes"));
    inicioBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
    lista.add(inicioBtn);
    lista.add(Box.createVerticalStrut(4));

    agregarModulo(lista, "Compras", "compras", Palette.COMPRAS,
        new String[] { "Compras", "Proveedores" },
        new String[] { "compras", "proveedores" });
    lista.add(Box.createVerticalStrut(2));
    agregarModulo(lista, "Inventarios", "inventarios", Palette.INVENTARIOS,
        new String[] { "Productos", "Ajustes" },
        new String[] { "productos", "ajustes" });
    lista.add(Box.createVerticalStrut(2));
    agregarModulo(lista, "Ventas", "ventas", Palette.VENTAS,
        new String[] { "Clientes", "Facturas" },
        new String[] { "clientes", "facturas" });
    lista.add(Box.createVerticalStrut(2));
    agregarModulo(lista, "Talento Humano", "talento", Palette.TALENTO,
        new String[] { "Empleados", "Rol de pago" },
        new String[] { "empleados", "rolpago" });
    lista.add(Box.createVerticalStrut(2));
    agregarModulo(lista, "Contabilidad", "contabilidad", Palette.CONTABILIDAD,
        new String[] { "Cuentas", "Asientos contables" },
        new String[] { "cuentas", "asientos" });
    lista.add(Box.createVerticalStrut(2));
    agregarModulo(lista, "Reportes (P4.4)", "cuadricula", Palette.HOME_AZUL_SUAVE,
        new String[] { "Reporte de Facturas", "Centro de Reportes" },
        new String[] { "reporte_facturas", "modulo_reportes" });
    lista.add(Box.createVerticalStrut(2));
    agregarModulo(lista, "Base de datos", "database", Palette.DATABASE,
        new String[] { "Logs" }, new String[] { "logs" });

    JScrollPane scroll = new JScrollPane(lista);
    scroll.setBorder(null);
    scroll.getViewport();
    scroll.getViewport().setBackground(Palette.FONDO);
    scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    scroll.getVerticalScrollBar().setUnitIncrement(16);
    add(scroll, BorderLayout.CENTER);

    JPanel south = new JPanel(new BorderLayout());
    south.setBorder(new EmptyBorder(6, 8, 6, 8));

    AppButton salir = new AppButton("Salir", "regresar", 20);
    salir.setFont(salir.getFont().deriveFont(Font.BOLD, 12f));
    salir.setForeground(Color.WHITE);
    salir.setBackground(Palette.PELIGRO);
    salir.setHorizontalAlignment(SwingConstants.LEFT);
    salir.setHorizontalTextPosition(SwingConstants.RIGHT);
    salir.setIconTextGap(10);
    salir.setFocusPainted(false);
    salir.setBorderPainted(false);
    salir.setContentAreaFilled(true);
    salir.setMargin(new java.awt.Insets(6, 12, 6, 12));
    salir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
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
      String[] subTitulos, String[] subClaves) {
    MenuDespegable modulo = new MenuDespegable(titulo, icono, color, subTitulos, subClaves, padre::mostrar);
    modulos.put(titulo, modulo);

    for (String clave : subClaves)
      moduloPorClave.put(clave, modulo);

    lista.add(modulo);
  }

  public void marcarActivo(String clave) {
    for (MenuDespegable modulo : modulos.values()) {
      modulo.limpiarActivo();
    }
    inicioBtn.setFont(inicioBtn.getFont().deriveFont(Font.PLAIN, 12f));
    inicioBtn.setForeground(new Color(50, 50, 50));

    if ("reportes".equals(clave)) {
      inicioBtn.setFont(inicioBtn.getFont().deriveFont(Font.BOLD, 12f));
      inicioBtn.setForeground(Palette.TITULO);
      return;
    }

    MenuDespegable moduloActivo = moduloPorClave.get(clave);
    if (moduloActivo != null) {
      moduloActivo.marcarActivo(clave);
    }
  }
}