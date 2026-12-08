package proyectofinal.Views;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.JPanel;

import proyectofinal.Controladores.CuentasController;
import proyectofinal.Models.Cuenta;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.Actualizable;
import proyectofinal.Widgets.ListadoPanel;

public class CuentasFrame extends JPanel implements Actualizable {

  private final ListadoPanel panel;

  public CuentasFrame(MainFrame padre) {
    setLayout(new BorderLayout());
    setBackground(Palette.FONDO);

    CuentasController ctrl = new CuentasController();

    String[] columnas = { "Editar", "Eliminar", "Código", "Cuenta Padre", "Tipo", "Nivel",
        "Descripción", "Banco", "Número de cuenta", "Tipo de cuenta", "Estado" };
    int[] anchos = { 80, 90, 110, 140, 140, 80, 260, 170, 160, 140, 90 };
    int colId = 2;
    int colEstado = 10;
    int[] derecha = { 5 };

    panel = new ListadoPanel(padre, "Cuentas", Palette.CONTABILIDAD, columnas, anchos,
        colId, colEstado, derecha,
        () -> {
          Map<String, String> tipoDesc = new HashMap<>();
          for (String[] t : ctrl.tiposCuenta()) {
            tipoDesc.put(t[0], t[1]);
          }
          List<Vector<Object>> filas = new ArrayList<>();
          for (Cuenta c : ctrl.listar()) {
            Vector<Object> f = new Vector<>();
            f.add("");
            f.add("");
            f.add(c.id());
            f.add(c.idPadre() == null ? "Sin cuenta padre" : c.idPadre());
            f.add(tipoDesc.getOrDefault(c.tipo(), c.tipo()));
            f.add(c.nivel());
            f.add(c.descripcion());
            f.add(c.banco() == null ? "" : c.banco());
            f.add(c.numeroCuenta() == null ? "" : c.numeroCuenta());
            f.add("COR".equals(c.tipoCuentaBancaria()) ? "Corriente"
                : "AHO".equals(c.tipoCuentaBancaria()) ? "Ahorros" : "");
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
          CuentaDialog d = new CuentaDialog(padre, ctrl, id);
          return d.abrir();
        },
        () -> {
          CuentaDialog d = new CuentaDialog(padre, ctrl, null);
          return d.abrir();
        });

    panel.agregarFiltroColumna("Tipo", 4);
    panel.agregarFiltroColumna("Nivel", 5);
    panel.agregarFiltroColumna("Banco", 7);
    panel.agregarFiltroColumna("Estado", colEstado);
    panel.recargar();
    add(panel, BorderLayout.CENTER);
  }

  @Override
  public void alMostrar() {
    panel.recargar();
  }
}
