package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.Window;
import java.sql.SQLException;

import javax.swing.JPanel;

import proyectofinal.Controladores.CiudadController;
import proyectofinal.Models.Ciudad;
import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Validaciones;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.DialogoFormulario;
import proyectofinal.Widgets.FormularioPanel;

public class CiudadDialog extends DialogoFormulario {

  private final CiudadController ctrl;
  private final String id;
  private final FormularioPanel form = new FormularioPanel();

  private AppTextField txtCodigo;
  private AppTextField txtDescripcion;

  public CiudadDialog(Window owner, CiudadController ctrl, String id) throws SQLException {
    super(owner, id == null ? "Nueva Ciudad" : "Editar Ciudad", new JPanel());
    this.ctrl = ctrl;
    this.id = id;

    JPanel centro = (JPanel) ((BorderLayout) getContentPane().getLayout())
        .getLayoutComponent(BorderLayout.CENTER);
    centro.removeAll();
    centro.add(form, BorderLayout.CENTER);

    txtCodigo = new AppTextField(8);
    txtDescripcion = new AppTextField(30);

    if (id != null) {
      txtCodigo.soloLectura();
    }

    form.agregar("Código", txtCodigo);
    form.agregar("Descripción", txtDescripcion);

    if (id != null) {
      Ciudad existente = ctrl.buscarPorId(id);
      if (existente != null) {
        txtCodigo.setText(existente.getId());
        txtDescripcion.setText(existente.getDescripcion());
      }
    }

    pack();
    setLocationRelativeTo(owner);
  }

  @Override
  protected boolean guardar() {
    String codigo = txtCodigo.getText().trim().toUpperCase();
    String descripcion = txtDescripcion.getText().trim();

    String msg = Validaciones.requerido(codigo, "Código");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    msg = Validaciones.maximo(codigo, 5, "Código");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    if (!codigo.matches("[A-Z]{2,5}")) {
      Mensajes.error(this, "El código debe contener solo letras (2 a 5), como las siglas de la ciudad.");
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
      Ciudad ciudad = new Ciudad(codigo, descripcion);
      if (id == null) {
        ctrl.insertar(ciudad);
      } else {
        ctrl.actualizar(ciudad);
      }
      return true;
    } catch (SQLException e) {
      Mensajes.errorSql(this, "guardar la ciudad", e);
      return false;
    }
  }
}
