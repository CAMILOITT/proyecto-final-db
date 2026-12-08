package proyectofinal.Views;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.JPanel;

import proyectofinal.Controladores.BodegaController;
import proyectofinal.Models.Bodega;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.Actualizable;
import proyectofinal.Widgets.ListadoPanel;

public class BodegasFrame extends JPanel implements Actualizable {

  private final ListadoPanel panel;

  public BodegasFrame(MainFrame padre) {
    setLayout(new BorderLayout());
    setBackground(Palette.FONDO);

    BodegaController ctrl = new BodegaController();

    String[] columnas = { "Editar", "Eliminar", "Código", "Nombre", "Dirección", "Estado" };
    int[] anchos = { 80, 90, 100, 240, 320, 90 };
    int colId = 2;
    int colEstado = 5;
    int[] derecha = {};

    panel = new ListadoPanel(padre, "Bodegas", Palette.INVENTARIOS, columnas, anchos,
        colId, colEstado, derecha,
        () -> {
          List<Vector<Object>> filas = new ArrayList<>();
          for (Bodega b : ctrl.listar()) {
            Vector<Object> f = new Vector<>();
            f.add("");
            f.add("");
            f.add(b.getId());
            f.add(b.getNombre());
            f.add(b.getDireccion());
            f.add(b.getEstado().getEtiqueta());
            filas.add(f);
          }
          return filas;
        },
        (id) -> {
          ctrl.eliminar(id);
          return true;
        },
        (id) -> {
          BodegaDialog d = new BodegaDialog(padre, ctrl, id);
          return d.abrir();
        },
        () -> {
          BodegaDialog d = new BodegaDialog(padre, ctrl, null);
          return d.abrir();
        });

    panel.agregarFiltroColumna("Estado", colEstado);
    panel.recargar();
    add(panel, BorderLayout.CENTER);
  }

  @Override
  public void alMostrar() {
    panel.recargar();
  }
}
