package proyectofinal.Views;

import java.awt.Window;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.sql.SQLException;

import javax.swing.JCheckBox;
import javax.swing.JPanel;

import proyectofinal.Controladores.CatalogosController;
import proyectofinal.Controladores.ProductosController;
import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Producto;
import proyectofinal.Widgets.ComboUtils;
import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Validaciones;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.DialogoFormulario;
import proyectofinal.Widgets.FormularioPanel;

public class ProductoDialog extends DialogoFormulario {

  private final ProductosController ctrl;
  private final String id;
  private final FormularioPanel form = new FormularioPanel();

  private AppTextField txtCodigo;
  private AppTextField txtDescripcion;
  private AppComboBox cmbUmCompra;
  private AppComboBox cmbUmVenta;
  private AppTextField txtValorCompra;
  private AppTextField txtPrecioVenta;
  private JCheckBox chkGravaIva;
  private AppTextField txtSaldoInicial;
  private AppComboBox cmbEstado;

  private Producto existente;

  public ProductoDialog(Window owner, ProductosController ctrl, String id) throws SQLException {
    super(owner, id == null ? "Nuevo Producto" : "Editar Producto", new JPanel());
    this.ctrl = ctrl;
    this.id = id;

    JPanel centro = (JPanel) ((BorderLayout) getContentPane().getLayout())
        .getLayoutComponent(BorderLayout.CENTER);
    centro.removeAll();
    centro.add(form, BorderLayout.CENTER);

    txtCodigo = new AppTextField(12).soloLectura();
    txtDescripcion = new AppTextField(30);
    cmbUmCompra = new AppComboBox();
    cmbUmVenta = new AppComboBox();
    txtValorCompra = new AppTextField(12);
    txtPrecioVenta = new AppTextField(12);
    chkGravaIva = new JCheckBox("Grava IVA");
    txtSaldoInicial = new AppTextField(12);
    cmbEstado = new AppComboBox("Activo", "Inactivo");

    form.agregar("Código", txtCodigo);
    form.agregar("Descripción", txtDescripcion);
    form.agregar("UM Compra", cmbUmCompra);
    form.agregar("UM Venta", cmbUmVenta);
    form.agregar("Valor Compra", txtValorCompra);
    form.agregar("Precio Venta", txtPrecioVenta);
    form.agregar("Grava IVA", chkGravaIva);
    form.agregar("Saldo Inicial", txtSaldoInicial);
    form.agregar("Estado", cmbEstado);

    CatalogosController cat = new CatalogosController();
    for (String[] u : cat.unidades()) {
      String item = u[0] + " - " + u[1];
      cmbUmCompra.addItem(item);
      cmbUmVenta.addItem(item);
    }

    if (id != null) {
      existente = ctrl.buscarPorId(id);
      if (existente != null) {
        txtCodigo.setText(existente.id());
        txtDescripcion.setText(existente.descripcion());
        ComboUtils.seleccionar(cmbUmCompra, existente.umCompra());
        ComboUtils.seleccionar(cmbUmVenta, existente.umVenta());
        txtValorCompra.setText(existente.valorCompra() == null ? "" : existente.valorCompra().toPlainString());
        txtPrecioVenta.setText(existente.precioVenta() == null ? "" : existente.precioVenta().toPlainString());
        chkGravaIva.setSelected(existente.gravaIva());
        txtSaldoInicial.setText(String.valueOf(existente.saldoInicial()));
        txtSaldoInicial.soloLectura();
        cmbEstado.setSelectedItem(existente.estado().getEtiqueta());
      }
    } else {
      txtCodigo.setText(ctrl.generarCodigo());
      txtSaldoInicial.setText("0");
    }

    pack();
    setLocationRelativeTo(owner);
  }

  @Override
  protected boolean guardar() {
    String descripcion = txtDescripcion.getText().trim();
    String msg = Validaciones.requerido(descripcion, "Descripción");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    msg = Validaciones.maximo(descripcion, 100, "Descripción");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    String umC = ComboUtils.codigo(cmbUmCompra);
    String umV = ComboUtils.codigo(cmbUmVenta);
    if (umC.isEmpty()) {
      Mensajes.error(this, "Seleccione la unidad de medida de compra.");
      return false;
    }
    if (umV.isEmpty()) {
      Mensajes.error(this, "Seleccione la unidad de medida de venta.");
      return false;
    }
    String vc = txtValorCompra.getText().trim();
    msg = Validaciones.decimal(vc, "Valor de compra", false);
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    String pv = txtPrecioVenta.getText().trim();
    msg = Validaciones.decimal(pv, "Precio de venta", false);
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    int saldoIni = 0;
    if (id == null) {
      msg = Validaciones.entero(txtSaldoInicial.getText().trim(), "Saldo inicial", 0, Integer.MAX_VALUE);
      if (msg != null) {
        Mensajes.error(this, msg);
        return false;
      }
      saldoIni = Integer.parseInt(txtSaldoInicial.getText().trim());
    } else if (existente != null) {
      saldoIni = existente.saldoInicial();
    }

    try {
      Producto p = new Producto(
          txtCodigo.getText().trim(),
          descripcion,
          umC,
          umV,
          new BigDecimal(vc.replace(",", ".")),
          new BigDecimal(pv.replace(",", ".")),
          chkGravaIva.isSelected(),
          saldoIni,
          id == null ? 0 : existente.qtyIngresos(),
          id == null ? 0 : existente.qtyEgresos(),
          id == null ? 0 : existente.qtyAjustes(),
          id == null ? saldoIni : existente.saldoFinal(),
          EstadoGeneral.fromEtiqueta(String.valueOf(cmbEstado.getSelectedItem())));
      if (id == null) {
        ctrl.insertar(p);
      } else {
        ctrl.actualizar(p);
      }
      return true;
    } catch (SQLException e) {
      Mensajes.errorSql(this, "guardar el producto", e);
      return false;
    }
  }
}
