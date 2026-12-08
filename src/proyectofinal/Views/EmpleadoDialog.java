package proyectofinal.Views;

import java.awt.Window;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;

import javax.swing.JPanel;

import proyectofinal.Controladores.EmpleadosController;
import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Empleado;
import proyectofinal.Widgets.ComboUtils;
import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Validaciones;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.CampoFecha;
import proyectofinal.Widgets.DialogoFormulario;
import proyectofinal.Widgets.FormularioPanel;

public class EmpleadoDialog extends DialogoFormulario {

  private final EmpleadosController ctrl;
  private final String id;
  private final FormularioPanel form = new FormularioPanel();

  private AppTextField txtCodigo;
  private AppTextField txtCedula;
  private AppTextField txtApellido1;
  private AppTextField txtApellido2;
  private AppTextField txtNombre1;
  private AppTextField txtNombre2;
  private AppComboBox cmbSexo;
  private CampoFecha txtFechaNac;
  private AppComboBox cmbDepartamento;
  private AppComboBox cmbRol;
  private AppTextField txtSueldo;
  private AppTextField txtEmailInstitucional;
  private AppTextField txtEmailPersonal;
  private AppComboBox cmbEstado;

  private Empleado existente;

  public EmpleadoDialog(Window owner, EmpleadosController ctrl, String id) throws SQLException {
    super(owner, id == null ? "Nuevo Empleado" : "Editar Empleado", new JPanel());
    this.ctrl = ctrl;
    this.id = id;

    JPanel centro = (JPanel) ((BorderLayout) getContentPane().getLayout())
        .getLayoutComponent(BorderLayout.CENTER);
    centro.removeAll();
    centro.add(form, BorderLayout.CENTER);

    txtCodigo = new AppTextField(12).soloLectura();
    txtCedula = new AppTextField(12);
    txtApellido1 = new AppTextField(20);
    txtApellido2 = new AppTextField(20);
    txtNombre1 = new AppTextField(20);
    txtNombre2 = new AppTextField(20);
    cmbSexo = new AppComboBox("Masculino", "Femenino", "No especificado");
    txtFechaNac = new CampoFecha();
    cmbDepartamento = new AppComboBox();
    cmbRol = new AppComboBox();
    txtSueldo = new AppTextField(12);
    txtEmailInstitucional = new AppTextField(30);
    txtEmailPersonal = new AppTextField(30);
    cmbEstado = new AppComboBox("Activo", "Inactivo");

    form.agregar("Código", txtCodigo);
    form.agregar("Cédula", txtCedula);
    form.agregar("Apellido 1", txtApellido1);
    form.agregar("Apellido 2", txtApellido2);
    form.agregar("Nombre 1", txtNombre1);
    form.agregar("Nombre 2", txtNombre2);
    form.agregar("Sexo", cmbSexo);
    form.agregar("Fecha Nacimiento", txtFechaNac);
    form.agregar("Departamento", cmbDepartamento);
    form.agregar("Rol", cmbRol);
    form.agregar("Sueldo", txtSueldo);
    form.agregar("Correo institucional", txtEmailInstitucional);
    form.agregar("Correo personal", txtEmailPersonal);
    form.agregar("Estado", cmbEstado);

    for (String[] d : ctrl.departamentos()) {
      cmbDepartamento.addItem(d[0] + " - " + d[1]);
    }
    for (String[] r : ctrl.roles()) {
      cmbRol.addItem(r[0] + " - " + r[1]);
    }

    if (id != null) {
      existente = ctrl.buscarPorId(id);
      if (existente != null) {
        txtCodigo.setText(existente.id());
        txtCedula.setText(existente.cedula());
        txtApellido1.setText(existente.apellido1());
        txtApellido2.setText(existente.apellido2());
        txtNombre1.setText(existente.nombre1());
        txtNombre2.setText(existente.nombre2());
        cmbSexo.setSelectedItem(existente.sexo());
        txtFechaNac.setText(existente.fechaNacimiento() == null ? "" : existente.fechaNacimiento().toString());
        ComboUtils.seleccionar(cmbDepartamento, existente.idDepartamento());
        ComboUtils.seleccionar(cmbRol, existente.idRol());
        txtSueldo.setText(existente.sueldo() == null ? "" : existente.sueldo().toPlainString());
        txtEmailInstitucional.setText(existente.mail());
        txtEmailPersonal.setText(existente.mailPersonal());
        cmbEstado.setSelectedItem(existente.estado().getEtiqueta());
      }
    } else {
      txtCodigo.setText(ctrl.generarCodigo());
    }

    pack();
    setLocationRelativeTo(owner);
  }

  @Override
  protected boolean guardar() {
    String cedula = txtCedula.getText().trim();
    String msg = Validaciones.requerido(cedula, "Cédula");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    msg = Validaciones.cedulaRuc(cedula, "Cédula");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    String ap1 = txtApellido1.getText().trim();
    msg = Validaciones.requerido(ap1, "Apellido 1");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    String n1 = txtNombre1.getText().trim();
    msg = Validaciones.requerido(n1, "Nombre 1");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    String fecha = txtFechaNac.getText().trim();
    msg = Validaciones.requerido(fecha, "Fecha de nacimiento");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    msg = Validaciones.fechaNoFutura(fecha, "Fecha de nacimiento");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    String depto = ComboUtils.codigo(cmbDepartamento);
    if (depto.isEmpty()) {
      Mensajes.error(this, "Seleccione el departamento.");
      return false;
    }
    String rol = ComboUtils.codigo(cmbRol);
    if (rol.isEmpty()) {
      Mensajes.error(this, "Seleccione el rol.");
      return false;
    }
    String sueldo = txtSueldo.getText().trim();
    msg = Validaciones.decimal(sueldo, "Sueldo", false);
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    msg = Validaciones.email(txtEmailInstitucional.getText().trim(), "Correo institucional");
    msg = Validaciones.email(txtEmailPersonal.getText().trim(), "Correo personal");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }

    try {
      Empleado e = new Empleado(
          txtCodigo.getText().trim(),
          depto,
          rol,
          cedula,
          ap1,
          txtApellido2.getText().trim(),
          n1,
          txtNombre2.getText().trim(),
          String.valueOf(cmbSexo.getSelectedItem()),
          Date.valueOf(fecha),
          new BigDecimal(sueldo.replace(",", ".")),
          txtEmailInstitucional.getText().trim(),
          txtEmailPersonal.getText().trim(),
          EstadoGeneral.fromEtiqueta(String.valueOf(cmbEstado.getSelectedItem())));
      if (id == null) {
        ctrl.insertar(e);
      } else {
        ctrl.actualizar(e);
      }
      return true;
    } catch (SQLException ex) {
      Mensajes.errorSql(this, "guardar el empleado", ex);
      return false;
    }
  }
}
