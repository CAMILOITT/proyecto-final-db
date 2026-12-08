package proyectofinal.Views;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.JPanel;

import proyectofinal.Controladores.ClientesController;
import proyectofinal.Models.Cliente;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.Actualizable;
import proyectofinal.Widgets.CeldaEnriquecida;
import proyectofinal.Widgets.ListadoPanel;
import proyectofinal.Widgets.TablaUtils;

public class ClientesFrame extends JPanel implements Actualizable {

  private final ListadoPanel panel;

  public ClientesFrame(MainFrame padre) {
    setLayout(new BorderLayout());
    setBackground(Palette.FONDO);

    ClientesController ctrl = new ClientesController();

    String[] columnas = { "Editar", "Eliminar", "Código", "Nombre", "RUC/Cédula", "Ciudad",
        "Teléfono", "Celular", "Email", "Dirección", "Estado" };
    int[] anchos = { 80, 90, 100, 230, 130, 170, 120, 120, 220, 230, 90 };
    int colId = 2;
    int colEstado = 10;
    int[] derecha = {};

    panel = new ListadoPanel(padre, "Clientes", Palette.VENTAS, columnas, anchos,
        colId, colEstado, derecha,
        () -> {
          Map<String, String> ciudadNombre = new HashMap<>();
          for (String[] c : ctrl.ciudades()) {
            ciudadNombre.put(c[0], c[1]);
          }
          List<Vector<Object>> filas = new ArrayList<>();
          for (Cliente c : ctrl.listar()) {
            Vector<Object> f = new Vector<>();
            f.add("");
            f.add("");
            f.add(c.id());
            f.add(new CeldaEnriquecida(c.nombre(), c.mail()));
            f.add(c.ruc());
            f.add(ciudadNombre.getOrDefault(c.idCiudad(), c.idCiudad()));
            f.add(c.telefono());
            f.add(c.celular());
            f.add(c.mail());
            f.add(c.direccion());
            f.add(c.estado().getEtiqueta());
            filas.add(f);
          }
          return filas;
        },
        (id) -> {
          ctrl.eliminar(id);
          return true;
        },
        (id) -> {
          ClienteDialog d = new ClienteDialog(padre, ctrl, id);
          return d.abrir();
        },
        () -> {
          ClienteDialog d = new ClienteDialog(padre, ctrl, null);
          return d.abrir();
        });

    panel.agregarFiltroColumna("Ciudad", 5);
    panel.agregarFiltroColumna("Estado", colEstado);
    TablaUtils.instalarCeldaEnriquecida(panel.getTabla(), 3);
    panel.recargar();
    add(panel, BorderLayout.CENTER);
  }

  public void abrirNuevo() {
    panel.abrirNuevo();
  }

  @Override
  public void alMostrar() {
    panel.recargar();
  }
}
