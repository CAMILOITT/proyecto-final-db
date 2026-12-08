package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.Window;
import java.sql.SQLException;

import javax.swing.JPanel;

import proyectofinal.Controladores.BodegaController;
import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Bodega;
import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Validaciones;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.DialogoFormulario;
import proyectofinal.Widgets.FormularioPanel;

public class BodegaDialog extends DialogoFormulario {

  private final BodegaController ctrl;
  private final String id;
  private final FormularioPanel form = new FormularioPanel();

  private AppTextField txtCodigo;
  private AppTextField txtNombre;
  private AppTextField txtDireccion;
  private AppComboBox cmbEstado;

  public BodegaDialog(Window owner, BodegaController ctrl, String id) throws SQLException {
    super(owner, id == null ? "Nueva Bodega" : "Editar Bodega", new JPanel());
    this.ctrl = ctrl;
    this.id = id;

    JPanel centro = (JPanel) ((BorderLayout) getContentPane().getLayout())
        .getLayoutComponent(BorderLayout.CENTER);
    centro.removeAll();
    centro.add(form, BorderLayout.CENTER);

    txtCodigo = new AppTextField(12).soloLectura();
    txtNombre = new AppTextField(30);
    txtDireccion = new AppTextField(40);
    cmbEstado = new AppComboBox("Activo", "Inactivo");

    form.agregar("Código", txtCodigo);
    form.agregar("Nombre", txtNombre);
    form.agregar("Dirección", txtDireccion);
    form.agregar("Estado", cmbEstado);

    if (id != null) {
      Bodega existente = ctrl.buscarPorId(id);
      if (existente != null) {
        txtCodigo.setText(existente.getId());
        txtNombre.setText(existente.getNombre());
        txtDireccion.setText(existente.getDireccion());
        cmbEstado.setSelectedItem(existente.getEstado().getEtiqueta());
      }
    } else {
      txtCodigo.setText(ctrl.generarCodigo());
    }

    pack();
    setLocationRelativeTo(owner);
  }

  @Override
  protected boolean guardar() {
    String nombre = txtNombre.getText().trim();
    String msg = Validaciones.requerido(nombre, "Nombre");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    msg = Validaciones.maximo(nombre, 60, "Nombre");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    String direccion = txtDireccion.getText().trim();
    msg = Validaciones.maximo(direccion, 100, "Dirección");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }

    try {
      Bodega b = new Bodega(
          txtCodigo.getText().trim(),
          nombre,
          direccion,
          EstadoGeneral.fromEtiqueta(String.valueOf(cmbEstado.getSelectedItem())));
      if (id == null) {
        ctrl.insertar(b);
      } else {
        ctrl.actualizar(b);
      }
      return true;
    } catch (SQLException e) {
      Mensajes.errorSql(this, "guardar la bodega", e);
      return false;
    }
  }
}
