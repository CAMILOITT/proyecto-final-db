package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.Window;
import java.sql.SQLException;

import javax.swing.JPanel;

import proyectofinal.Controladores.CiudadesController;
import proyectofinal.Models.Ciudad;
import proyectofinal.Utils.Estados;
import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Validaciones;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.DialogoFormulario;
import proyectofinal.Widgets.FormularioPanel;

public class CiudadDialog extends DialogoFormulario {

  private final CiudadesController ctrl;
  private final String id;
  private final FormularioPanel form = new FormularioPanel();

  private final AppTextField txtCodigo;
  private final AppTextField txtDescripcion;
  private final AppComboBox cmbEstado;

  public CiudadDialog(Window owner, CiudadesController ctrl, String id) throws SQLException {
    super(owner, id == null ? "Nueva Ciudad" : "Editar Ciudad", new JPanel());
    this.ctrl = ctrl;
    this.id = id;

    JPanel centro = (JPanel) ((BorderLayout) getContentPane().getLayout())
        .getLayoutComponent(BorderLayout.CENTER);
    centro.removeAll();
    centro.add(form, BorderLayout.CENTER);

    txtCodigo = new AppTextField(10);
    txtDescripcion = new AppTextField(30);
    cmbEstado = new AppComboBox("Activo", "Inactivo");

    form.agregar("Código", txtCodigo);
    form.agregar("Descripción", txtDescripcion);
    form.agregar("Estado", cmbEstado);

    if (id != null) {
      Ciudad existente = ctrl.buscarPorId(id);
      if (existente != null) {
        txtCodigo.setText(existente.id());
        txtCodigo.soloLectura();
        txtDescripcion.setText(existente.descripcion());
        cmbEstado.setSelectedItem(Estados.general(existente.estado()));
      }
    } else {
      cmbEstado.setSelectedItem("Activo");
    }

    pack();
    setLocationRelativeTo(owner);
  }

  @Override
  protected boolean guardar() {
    String codigo = txtCodigo.getText().trim().toUpperCase();
    String descripcion = txtDescripcion.getText().trim();

    String msg = Validaciones.codigoCiudad(codigo, "Código");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    msg = Validaciones.requerido(descripcion, "Descripción");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    msg = Validaciones.maximo(descripcion, 40, "Descripción");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }

    try {
      if (id == null && ctrl.existeId(codigo)) {
        Mensajes.error(this, "Ya existe una ciudad con ese código.");
        return false;
      }

      Ciudad c = new Ciudad(codigo, descripcion,
          Estados.codigoGeneral(String.valueOf(cmbEstado.getSelectedItem())));
      if (id == null) {
        ctrl.insertar(c);
      } else {
        ctrl.actualizar(c);
      }
      return true;
    } catch (SQLException e) {
      Mensajes.errorSql(this, "guardar la ciudad", e);
      return false;
    }
  }
}
