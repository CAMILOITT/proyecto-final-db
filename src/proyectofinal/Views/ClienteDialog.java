package proyectofinal.Views;

import java.awt.Window;
import java.awt.BorderLayout;
import java.sql.SQLException;

import javax.swing.JPanel;

import proyectofinal.Controladores.ClientesController;
import proyectofinal.Models.Ciudad;
import proyectofinal.Models.Cliente;
import proyectofinal.Widgets.ComboUtils;
import proyectofinal.Utils.Estados;
import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Validaciones;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.DialogoFormulario;
import proyectofinal.Widgets.FormularioPanel;

public class ClienteDialog extends DialogoFormulario {

  private final ClientesController ctrl;
  private final String id;
  private final FormularioPanel form = new FormularioPanel();

  private AppTextField txtCodigo;
  private AppTextField txtNombre;
  private AppTextField txtRuc;
  private AppComboBox cmbCiudad;
  private AppTextField txtTelefono;
  private AppTextField txtCelular;
  private AppTextField txtEmail;
  private AppTextField txtDireccion;
  private AppComboBox cmbEstado;

  private Cliente existente;

  public ClienteDialog(Window owner, ClientesController ctrl, String id) throws SQLException {
    super(owner, id == null ? "Nuevo Cliente" : "Editar Cliente", new JPanel());
    this.ctrl = ctrl;
    this.id = id;

    JPanel centro = (JPanel) ((BorderLayout) getContentPane().getLayout())
        .getLayoutComponent(BorderLayout.CENTER);
    centro.removeAll();
    centro.add(form, BorderLayout.CENTER);

    txtCodigo = new AppTextField(12).soloLectura();
    txtNombre = new AppTextField(30);
    txtRuc = new AppTextField(15);
    cmbCiudad = new AppComboBox();
    txtTelefono = new AppTextField(15);
    txtCelular = new AppTextField(15);
    txtEmail = new AppTextField(30);
    txtDireccion = new AppTextField(40);
    cmbEstado = new AppComboBox("Activo", "Inactivo");

    form.agregar("Código", txtCodigo);
    form.agregar("Nombre", txtNombre);
    form.agregar("RUC/Cédula", txtRuc);
    form.agregar("Ciudad", cmbCiudad);
    form.agregar("Teléfono", txtTelefono);
    form.agregar("Celular", txtCelular);
    form.agregar("Email", txtEmail);
    form.agregar("Dirección", txtDireccion);
    form.agregar("Estado", cmbEstado);

    for (String[] c : ctrl.ciudades()) {
      cmbCiudad.addItem(c[0] + " - " + c[1]);
    }

    if (id != null) {
      existente = ctrl.buscarPorId(id);
      if (existente != null) {
        txtCodigo.setText(existente.id());
        txtNombre.setText(existente.nombre());
        txtRuc.setText(existente.ruc());
        if (ComboUtils.seleccionar(cmbCiudad, existente.idCiudad()) == false) {
          Ciudad ciudadExistente = ctrl.buscarCiudad(existente.idCiudad());
          if (ciudadExistente != null) {
            cmbCiudad.addItem(ciudadExistente.id() + " - " + ciudadExistente.descripcion() + " (Inactiva)");
            ComboUtils.seleccionar(cmbCiudad, existente.idCiudad());
          }
        }
        txtTelefono.setText(existente.telefono());
        txtCelular.setText(existente.celular());
        txtEmail.setText(existente.mail());
        txtDireccion.setText(existente.direccion());
        cmbEstado.setSelectedItem(Estados.general(existente.estado()));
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
    msg = Validaciones.maximo(nombre, 100, "Nombre");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    String ruc = txtRuc.getText().trim();
    msg = Validaciones.cedulaRuc(ruc, "RUC/Cédula");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    String ciudad = ComboUtils.codigo(cmbCiudad);
    if (ciudad.isEmpty()) {
      Mensajes.error(this, "Seleccione la ciudad.");
      return false;
    }
    msg = Validaciones.telefono(txtTelefono.getText().trim(), "Teléfono");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    msg = Validaciones.telefono(txtCelular.getText().trim(), "Celular");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    msg = Validaciones.email(txtEmail.getText().trim(), "Email");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }

    try {
      Cliente c = new Cliente(
          txtCodigo.getText().trim(),
          ciudad,
          nombre,
          ruc,
          txtTelefono.getText().trim(),
          txtCelular.getText().trim(),
          txtEmail.getText().trim(),
          txtDireccion.getText().trim(),
          Estados.codigoGeneral(String.valueOf(cmbEstado.getSelectedItem())));
      if (id == null) {
        ctrl.insertar(c);
      } else {
        ctrl.actualizar(c);
      }
      return true;
    } catch (SQLException e) {
      Mensajes.errorSql(this, "guardar el cliente", e);
      return false;
    }
  }
}
