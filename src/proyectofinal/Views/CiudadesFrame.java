package proyectofinal.Views;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.JPanel;

import proyectofinal.Controladores.CiudadController;
import proyectofinal.Models.Ciudad;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.Actualizable;
import proyectofinal.Widgets.ListadoPanel;

public class CiudadesFrame extends JPanel implements Actualizable {

  private final ListadoPanel panel;

  public CiudadesFrame(MainFrame padre) {
    setLayout(new BorderLayout());
    setBackground(Palette.FONDO);

    CiudadController ctrl = new CiudadController();

    String[] columnas = { "Editar", "Eliminar", "Código", "Nombre" };
    int[] anchos = { 80, 90, 120, 360 };
    int colId = 2;
    int colEstado = -1;
    int[] derecha = {};

    panel = new ListadoPanel(padre, "Ciudades", Palette.DATABASE, columnas, anchos,
        colId, colEstado, derecha,
        () -> {
          List<Vector<Object>> filas = new ArrayList<>();
          for (Ciudad c : ctrl.listar()) {
            Vector<Object> f = new Vector<>();
            f.add("");
            f.add("");
            f.add(c.getId());
            f.add(c.getDescripcion());
            filas.add(f);
          }
          return filas;
        },
        (id) -> {
          ctrl.eliminar(id);
          return true;
        },
        (id) -> {
          CiudadDialog d = new CiudadDialog(padre, ctrl, id);
          return d.abrir();
        },
        () -> {
          CiudadDialog d = new CiudadDialog(padre, ctrl, null);
          return d.abrir();
        });

    panel.recargar();
    add(panel, BorderLayout.CENTER);
  }

  @Override
  public void alMostrar() {
    panel.recargar();
  }
}
