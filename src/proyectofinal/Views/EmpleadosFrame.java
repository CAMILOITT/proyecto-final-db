package proyectofinal.Views;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.JPanel;

import proyectofinal.Controladores.EmpleadosController;
import proyectofinal.Models.Empleado;
import proyectofinal.Utils.Estados;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.ListadoPanel;

public class EmpleadosFrame extends JPanel {

  public EmpleadosFrame(MainFrame padre) {
    setLayout(new BorderLayout());
    setBackground(Palette.FONDO);

    EmpleadosController ctrl = new EmpleadosController();

    String[] columnas = { "Editar", "Eliminar", "Código", "Cédula", "Apellido 1", "Apellido 2",
        "Nombre 1", "Nombre 2", "Sexo", "Fecha Nac.", "Departamento", "Rol", "Sueldo", "Correo institucional",
        "Correo personal",
        "Estado" };
    int[] anchos = { 70, 80, 90, 110, 120, 120, 120, 120, 100, 110, 150, 150, 90, 180, 150, 80 };
    int colId = 2;
    int colEstado = 15;
    int[] derecha = { 12 };

    ListadoPanel panel = new ListadoPanel(padre, "Empleados", Palette.TALENTO, columnas, anchos,
        colId, colEstado, derecha,
        () -> {
          Map<String, String> depNombre = new HashMap<>();
          for (String[] d : ctrl.departamentos()) {
            depNombre.put(d[0], d[1]);
          }
          Map<String, String> rolNombre = new HashMap<>();
          for (String[] r : ctrl.roles()) {
            rolNombre.put(r[0], r[1]);
          }
          List<Vector<Object>> filas = new ArrayList<>();
          for (Empleado e : ctrl.listar()) {
            Vector<Object> f = new Vector<>();
            f.add("");
            f.add("");
            f.add(e.id());
            f.add(e.cedula());
            f.add(e.apellido1());
            f.add(e.apellido2());
            f.add(e.nombre1());
            f.add(e.nombre2());
            f.add(e.sexo());
            f.add(e.fechaNacimiento() == null ? "" : e.fechaNacimiento().toString());
            f.add(depNombre.getOrDefault(e.idDepartamento(), e.idDepartamento()));
            f.add(rolNombre.getOrDefault(e.idRol(), e.idRol()));
            f.add(e.sueldo() == null ? "" : String.format("%.2f", e.sueldo()));
            f.add(e.mail());
            f.add(e.mailPersonal());
            f.add(Estados.general(e.estado()));
            filas.add(f);
          }
          return filas;
        },
        (id) -> {
          ctrl.eliminar(id);
          return true;
        },
        (id) -> {
          EmpleadoDialog d = new EmpleadoDialog(padre, ctrl, id);
          return d.abrir();
        },
        () -> {
          EmpleadoDialog d = new EmpleadoDialog(padre, ctrl, null);
          return d.abrir();
        });

    panel.agregarFiltroColumna("Departamento", 10);
    panel.agregarFiltroColumna("Rol", 11);
    panel.agregarFiltroColumna("Estado", colEstado);
    add(panel, BorderLayout.CENTER);
  }
}
