package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.HashMap;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;

import proyectofinal.Utils.Iconos;
import proyectofinal.Widgets.Actualizable;
import proyectofinal.Widgets.ModuloPanel;
import proyectofinal.Widgets.PieAplicacion;
import proyectofinal.Widgets.SideMenuPanel;

public class MainFrame extends JFrame {

  private final CardLayout cards = new CardLayout();
  private final JPanel centro = new JPanel(cards);
  private final Map<String, JPanel> cargados = new HashMap<>();
  private SideMenuPanel menu;

  public MainFrame() {
    super("MiTienda");
    setDefaultCloseOperation(EXIT_ON_CLOSE);
    setMinimumSize(new Dimension(800, 560));
    setExtendedState(MAXIMIZED_BOTH);
    ImageIcon ic = Iconos.imagen("ventas", 64);

    if (ic != null) {
      setIconImage(ic.getImage());
    }

    getContentPane().setLayout(new BorderLayout());

    menu = new SideMenuPanel(this);

    getContentPane().add(menu, BorderLayout.WEST);

    HomePanel home = new HomePanel(this);
    centro.add(home, "reportes");
    cargados.put("reportes", home);

    getContentPane().add(centro, BorderLayout.CENTER);
    getContentPane().add(new PieAplicacion(), BorderLayout.SOUTH);
    mostrar("reportes");
  }

  public void mostrar(String clave) {
    if (!cargados.containsKey(clave)) {
      JPanel panel = crear(clave);
      centro.add(panel, clave);
      cargados.put(clave, panel);
    }
    cards.show(centro, clave);
    JPanel panel = cargados.get(clave);
    if (panel instanceof Actualizable) {
      ((Actualizable) panel).alMostrar();
    }
    if (menu != null) {
      menu.marcarActivo(clave);
    }
  }

  private JPanel crear(String clave) {
    switch (clave) {
      case "reportes":
        return new HomePanel(this);
      case "compras":
        return new ComprasFrame(this);
      case "proveedores":
        return new ProveedoresFrame(this);
      case "productos":
        return new ProductosFrame(this);
      case "bodegas":
        return new BodegasFrame(this);
      case "ajustes":
        return new AjustesFrame(this);
      case "clientes":
        return new ClientesFrame(this);
      case "facturas":
        return new FacturasFrame(this);
      case "recepciones":
        return new RecepcionesFrame(this);
      case "entregas":
        return new EntregasFrame(this);
      case "empleados":
        return new EmpleadosFrame(this);
      case "rolpago":
        return new RolPagoFrame(this);
      case "cuentas":
        return new CuentasFrame(this);
      case "asientos":
        return new AsientosFrame(this);
      case "inventarios":
        return new ModuloPanel("Inventarios");
      case "talento":
        return new ModuloPanel("Talento Humano");
      case "contabilidad":
        return new ModuloPanel("Contabilidad");
      // case "balance":
      // return new ModuloPanel("Balance General");
      case "ciudades":
        return new CiudadesFrame(this);
      case "database":
        return new ModuloPanel("Base de datos");
      case "importar_csv":
        return new ImportarCsvFrame(this);
      case "reporte_facturas":
        return new ReporteFacturasFrame(this);
      case "modulo_reportes":
        return new ReportesFrame(this);
      case "logs":
        return new LogsFrame(this);
      default:
        return new ModuloPanel(clave);
    }
  }

  public void abrirNuevoProducto() {
    JPanel p = cargados.get("productos");
    if (p instanceof ProductosFrame) {
      ((ProductosFrame) p).abrirNuevo();
    }
  }

  public void abrirNuevoCliente() {
    JPanel p = cargados.get("clientes");
    if (p instanceof ClientesFrame) {
      ((ClientesFrame) p).abrirNuevo();
    }
  }
}
