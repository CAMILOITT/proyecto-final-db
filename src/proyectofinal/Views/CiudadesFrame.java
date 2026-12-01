package proyectofinal.Views;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.JPanel;

import proyectofinal.Controladores.CiudadesController;
import proyectofinal.Models.Ciudad;
import proyectofinal.Utils.Estados;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.ListadoPanel;

public class CiudadesFrame extends JPanel {

  public CiudadesFrame(MainFrame padre) {
    setLayout(new BorderLayout());
    setBackground(Palette.FONDO);

    CiudadesController ctrl = new CiudadesController();

    String[] columnas = { "Editar", "Eliminar", "Código", "Descripción", "Estado" };
    int[] anchos = { 70, 80, 100, 300, 100 };
    int colId = 2;
    int colEstado = 4;
    int[] derecha = {};

    ListadoPanel panel = new ListadoPanel(padre, "Ciudades", Palette.DATABASE, columnas, anchos,
        colId, colEstado, derecha,
        () -> {
          List<Vector<Object>> filas = new ArrayList<>();
          for (Ciudad c : ctrl.listar()) {
            Vector<Object> f = new Vector<>();
            f.add("");
            f.add("");
            f.add(c.id());
            f.add(c.descripcion());
            f.add(Estados.general(c.estado()));
            filas.add(f);
          }
          return filas;
        },
        (id) -> {
          ctrl.eliminar(id);
          return true;
        },
        (id) -> new CiudadDialog(padre, ctrl, id).abrir(),
        () -> new CiudadDialog(padre, ctrl, null).abrir());

    add(panel, BorderLayout.CENTER);
  }
}
