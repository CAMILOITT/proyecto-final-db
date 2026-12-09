package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Palette;
import proyectofinal.Views.MainFrame;

public class SideMenuPanel extends JPanel {

  private final MainFrame padre;
  private final List<MenuDespegable> modulos = new ArrayList<>();
  private final Map<String, MenuDespegable> moduloPorClave = new HashMap<>();
  private AppButton inicioBtn;

  public SideMenuPanel(MainFrame padre) {
    this.padre = padre;
    setLayout(new BorderLayout());
    setPreferredSize(new Dimension(230, 0));
    setBackground(Palette.FONDO);
    setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Palette.BORDE_SUAVE));

    add(crearCabecera(), BorderLayout.NORTH);
    add(crearLista(), BorderLayout.CENTER);
    add(crearPie(), BorderLayout.SOUTH);
  }

  private JPanel crearCabecera() {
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

    return north;
  }

  private JScrollPane crearLista() {
    JPanel lista = new JPanel();
    lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
    lista.setBackground(Palette.FONDO);
    lista.setBorder(new EmptyBorder(2, 8, 2, 8));

    inicioBtn = crearBotonInicio();
    lista.add(inicioBtn);
    lista.add(Box.createVerticalStrut(4));

    crearModulos(lista);

    JScrollPane scroll = new JScrollPane(lista);
    scroll.setBorder(null);
    scroll.getViewport().setBackground(Palette.FONDO);
    scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    scroll.getVerticalScrollBar().setUnitIncrement(16);
    return scroll;
  }

  private AppButton crearBotonInicio() {
    AppButton boton = new AppButton("Inicio", "compras", 20);
    boton.estiloMenu(new Color(50, 50, 50), false, new Insets(4, 10, 4, 10),
        28, 10, Font.BOLD, 12f);
    boton.setToolTipText("Inicio");
    boton.accion(e -> padre.mostrar("reportes"));
    boton.setAlignmentX(Component.LEFT_ALIGNMENT);
    return boton;
  }

  private void crearModulos(JPanel lista) {
    agregarModulo(lista, "Compras", "compras", Palette.COMPRAS,
        new String[] { "Compras", "Ingresos Bodega", "Proveedores" },
        new String[] { "compras", "recepciones", "proveedores" });
    agregarModuloConEspacio(lista, "Inventarios", "inventarios", Palette.INVENTARIOS,
        new String[] { "Productos", "Bodegas", "Ajustes", "Ingresos Bodega", "Salidas Bodega" },
        new String[] { "productos", "bodegas", "ajustes", "recepciones", "entregas" });
    agregarModuloConEspacio(lista, "Ventas", "ventas", Palette.VENTAS,
        new String[] { "Clientes", "Facturas", "Salidas Bodega" },
        new String[] { "clientes", "facturas", "entregas" });
    agregarModuloConEspacio(lista, "Talento Humano", "talento", Palette.TALENTO,
        new String[] { "Empleados", "Rol de pago" },
        new String[] { "empleados", "rolpago" });
    agregarModuloConEspacio(lista, "Contabilidad", "contabilidad", Palette.CONTABILIDAD,
        new String[] { "Cuentas", "Asientos contables" },
        new String[] { "cuentas", "asientos" });
    agregarModuloConEspacio(lista, "Reportes", "cuadricula", Palette.HOME_AZUL_SUAVE,
        new String[] { "Reporte de Facturas", "Centro de Reportes" },
        new String[] { "reporte_facturas", "modulo_reportes" });
    agregarModuloConEspacio(lista, "Base de datos", "database", Palette.DATABASE,
        new String[] { "Ciudades", "Importar datos", "Logs" },
        new String[] { "ciudades", "importar_csv", "logs" });
  }

  private JPanel crearPie() {
    JPanel south = new JPanel(new BorderLayout());
    south.setBorder(new EmptyBorder(6, 8, 6, 8));

    AppButton salir = new AppButton("Salir", "regresar", 20);
    salir.estiloMenu(Color.WHITE, true, new Insets(6, 12, 6, 12),
        34, 10, Font.BOLD, 12f);
    salir.setBackground(Palette.PELIGRO);
    salir.setToolTipText("Salir del sistema");
    salir.accion(e -> {
      if (Mensajes.confirmar(this, "¿Desea salir del sistema?")) {
        System.exit(0);
      }
    });

    salir.setAlignmentX(Component.LEFT_ALIGNMENT);
    south.add(salir, BorderLayout.CENTER);
    return south;
  }

  private void agregarModuloConEspacio(JPanel lista, String titulo, String icono, Color color,
      String[] subTitulos, String[] subClaves) {
    lista.add(Box.createVerticalStrut(2));
    agregarModulo(lista, titulo, icono, color, subTitulos, subClaves);
  }

  private void agregarModulo(JPanel lista, String titulo, String icono, Color color,
      String[] subTitulos, String[] subClaves) {
    MenuDespegable modulo = new MenuDespegable(titulo, icono, color, subTitulos, subClaves, padre::mostrar);
    modulos.add(modulo);

    for (String clave : subClaves)
      moduloPorClave.put(clave, modulo);

    lista.add(modulo);
  }

  public void marcarActivo(String clave) {
    for (MenuDespegable modulo : modulos) {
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