package proyectofinal.Views;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.JPanel;

import proyectofinal.Controladores.ProveedoresController;
import proyectofinal.Models.Proveedor;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.Actualizable;
import proyectofinal.Widgets.CeldaEnriquecida;
import proyectofinal.Widgets.ListadoPanel;
import proyectofinal.Widgets.TablaUtils;

public class ProveedoresFrame extends JPanel implements Actualizable {

  private final ListadoPanel panel;

  public ProveedoresFrame(MainFrame padre) {
    setLayout(new BorderLayout());
    setBackground(Palette.FONDO);

    ProveedoresController ctrl = new ProveedoresController();

    String[] columnas = { "Editar", "Eliminar", "Código", "Nombre", "RUC/Cédula", "Ciudad",
        "Teléfono", "Celular", "Email", "Dirección", "Estado" };
    int[] anchos = { 80, 90, 100, 230, 130, 170, 120, 120, 220, 230, 90 };
    int colId = 2;
    int colEstado = 10;
    int[] derecha = {};

    panel = new ListadoPanel(padre, "Proveedores", Palette.COMPRAS, columnas, anchos,
        colId, colEstado, derecha,
        () -> {
          Map<String, String> ciudadNombre = new HashMap<>();

          for (String[] c : ctrl.ciudades()) {
            ciudadNombre.put(c[0], c[1]);
          }

          List<Vector<Object>> filas = new ArrayList<>();

          for (Proveedor p : ctrl.listar()) {
            Vector<Object> f = new Vector<>();
            f.add("");
            f.add("");
            f.add(p.id());
            f.add(new CeldaEnriquecida(p.nombre(), p.mail()));
            f.add(p.ruc());
            f.add(ciudadNombre.getOrDefault(p.ciudad(), p.ciudad()));
            f.add(p.telefono());
            f.add(p.celular());
            f.add(p.mail());
            f.add(p.direccion());
            f.add(p.estado().getEtiqueta());
            filas.add(f);
          }

          return filas;
        },
        (id) -> {
          ctrl.eliminar(id);
          return true;
        },
        (id) -> {
          ProveedorDialog d = new ProveedorDialog(padre, ctrl, id);
          return d.abrir();
        },
        () -> {
          ProveedorDialog d = new ProveedorDialog(padre, ctrl, null);
          return d.abrir();
        });

    panel.agregarFiltroColumna("Ciudad", 5);
    panel.agregarFiltroColumna("Estado", colEstado);
    TablaUtils.instalarCeldaEnriquecida(panel.getTabla(), 3);
    panel.recargar();
    add(panel, BorderLayout.CENTER);
  }

  @Override
  public void alMostrar() {
    panel.recargar();
  }
}
