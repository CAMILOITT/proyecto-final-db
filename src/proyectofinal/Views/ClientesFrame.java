package proyectofinal.Views;

import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.JPanel;

import proyectofinal.Controladores.ClientesController;
import proyectofinal.Models.Cliente;
import proyectofinal.Utils.Estados;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.ListadoPanel;

public class ClientesFrame extends JPanel {

  public ClientesFrame(MainFrame padre) {
    setLayout(new BorderLayout());
    setBackground(Palette.FONDO);

    ClientesController ctrl = new ClientesController();

    String[] columnas = { "Editar", "Desactivar", "Código", "Nombre", "RUC/Cédula", "Ciudad",
        "Teléfono", "Celular", "Email", "Dirección", "Estado" };
    int[] anchos = { 70, 80, 90, 200, 120, 150, 110, 110, 180, 200, 80 };
    int colId = 2;
    int colEstado = 10;
    int[] derecha = {};

    ListadoPanel panel = new ListadoPanel(padre, "Clientes", Palette.VENTAS, columnas, anchos,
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
            f.add(c.nombre());
            f.add(c.ruc());
            f.add(ciudadNombre.getOrDefault(c.idCiudad(), c.idCiudad()));
            f.add(c.telefono());
            f.add(c.celular());
            f.add(c.mail());
            f.add(c.direccion());
            f.add(Estados.general(c.estado()));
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

    add(panel, BorderLayout.CENTER);
  }
}
