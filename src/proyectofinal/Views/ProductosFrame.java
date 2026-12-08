package proyectofinal.Views;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.JPanel;

import proyectofinal.Controladores.ProductosController;
import proyectofinal.Models.Producto;
import proyectofinal.Utils.Palette;
import proyectofinal.Widgets.Actualizable;
import proyectofinal.Widgets.ListadoPanel;

public class ProductosFrame extends JPanel implements Actualizable {

  private final ListadoPanel panel;

  public ProductosFrame(MainFrame padre) {
    setLayout(new BorderLayout());
    setBackground(Palette.FONDO);

    ProductosController ctrl = new ProductosController();

    String[] columnas = { "Editar", "Eliminar", "Código", "Nombre", "Descripción", "UM Compra", "UM Venta",
        "Valor Compra", "Precio Venta", "Aplica IVA", "Stock inicial", "Ingresos", "Egresos",
        "Ajustes", "Saldo Final", "Estado" };
    int[] anchos = { 70, 80, 90, 150, 200, 90, 90, 100, 100, 80, 90, 80, 80, 80, 90, 80 };
    int colId = 2;
    int colEstado = 15;
    int[] derecha = { 7, 8, 10, 11, 12, 13, 14 };

    panel = new ListadoPanel(padre, "Productos", Palette.INVENTARIOS, columnas, anchos,
        colId, colEstado, derecha,
        () -> {
          List<Vector<Object>> filas = new ArrayList<>();
          for (Producto p : ctrl.listar()) {
            Vector<Object> f = new Vector<>();
            f.add("");
            f.add("");
            f.add(p.id());
            f.add(p.nombre());
            f.add(p.descripcion());
            f.add(p.umCompra());
            f.add(p.umVenta());
            f.add(String.format("%.2f", p.valorCompra()));
            f.add(String.format("%.2f", p.precioVenta()));
            f.add(p.gravaIva() ? "Sí" : "No");
            f.add(p.saldoInicial());
            f.add(p.qtyIngresos());
            f.add(p.qtyEgresos());
            f.add(p.qtyAjustes());
            f.add(p.saldoFinal());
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
          ProductoDialog d = new ProductoDialog(padre, ctrl, id);
          return d.abrir();
        },
        () -> {
          ProductoDialog d = new ProductoDialog(padre, ctrl, null);
          return d.abrir();
        });

    panel.agregarFiltroColumna("Estado", colEstado);
    panel.agregarFiltroColumna("Aplica IVA", 9);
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
