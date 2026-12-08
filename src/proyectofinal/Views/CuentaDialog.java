package proyectofinal.Views;

import java.awt.Window;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JPanel;
import javax.swing.JCheckBox;

import proyectofinal.Controladores.CuentasController;
import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Cuenta;
import proyectofinal.Widgets.ComboUtils;
import proyectofinal.Utils.Mensajes;
import proyectofinal.Utils.Validaciones;
import proyectofinal.Widgets.AppComboBox;
import proyectofinal.Widgets.AppTextField;
import proyectofinal.Widgets.DialogoFormulario;
import proyectofinal.Widgets.FormularioPanel;

public class CuentaDialog extends DialogoFormulario {

  private final CuentasController ctrl;
  private final String id;
  private final FormularioPanel form = new FormularioPanel();

  private AppTextField txtCodigo;
  private AppComboBox cmbPadre;
  private AppComboBox cmbTipo;
  private AppTextField txtNivel;
  private AppTextField txtDescripcion;
  private AppComboBox cmbEstado;
  private JCheckBox chkDatosBancarios;
  private AppComboBox cmbBanco;
  private AppTextField txtNumeroCuenta;
  private AppComboBox cmbTipoCuentaBancaria;

  private Cuenta existente;
  private final Map<String, Integer> nivelPorCuenta = new HashMap<>();

  public CuentaDialog(Window owner, CuentasController ctrl, String id) throws SQLException {
    super(owner, id == null ? "Nueva Cuenta" : "Editar Cuenta", new JPanel());
    this.ctrl = ctrl;
    this.id = id;

    JPanel centro = (JPanel) ((BorderLayout) getContentPane().getLayout())
        .getLayoutComponent(BorderLayout.CENTER);
    centro.removeAll();
    centro.add(form, BorderLayout.CENTER);

    txtCodigo = new AppTextField(12).soloLectura();
    cmbPadre = new AppComboBox();
    cmbTipo = new AppComboBox();
    txtNivel = new AppTextField(6).soloLectura();
    txtDescripcion = new AppTextField(40);
    cmbEstado = new AppComboBox("Activo", "Inactivo");
    chkDatosBancarios = new JCheckBox();
    cmbBanco = new AppComboBox();
    txtNumeroCuenta = new AppTextField(24);
    cmbTipoCuentaBancaria = new AppComboBox("COR - Corriente", "AHO - Ahorros");

    form.agregar("Código", txtCodigo);
    form.agregar("Cuenta Padre", cmbPadre);
    form.agregar("Tipo", cmbTipo);
    form.agregar("Nivel", txtNivel);
    form.agregar("Descripción", txtDescripcion);
    form.agregar("Cuenta bancaria", chkDatosBancarios);
    form.agregar("Banco", cmbBanco);
    form.agregar("Número de cuenta", txtNumeroCuenta);
    form.agregar("Tipo de cuenta", cmbTipoCuentaBancaria);
    form.agregar("Estado", cmbEstado);

    cmbPadre.addItem("Sin cuenta padre");
    for (String[] c : ctrl.cuentasActivas()) {
      cmbPadre.addItem(c[0] + " - " + c[1]);
      try {
        nivelPorCuenta.put(c[0], Integer.parseInt(c[2]));
      } catch (NumberFormatException e) {
        nivelPorCuenta.put(c[0], 0);
      }
    }
    for (String[] t : ctrl.tiposCuenta()) {
      cmbTipo.addItem(t[0] + " - " + t[1]);
    }
    for (String[] banco : ctrl.bancos()) {
      cmbBanco.addItem(banco[0] + " - " + banco[1]);
    }

    chkDatosBancarios.addActionListener(e -> actualizarCamposBancarios());
    actualizarCamposBancarios();

    cmbPadre.accion(e -> actualizarNivelYCodigo());

    if (id != null) {
      existente = ctrl.buscarPorId(id);
      if (existente != null) {
        txtCodigo.setText(existente.id());
        if (existente.idPadre() == null || existente.idPadre().isBlank()) {
          cmbPadre.setSelectedIndex(0);
        } else {
          ComboUtils.seleccionar(cmbPadre, existente.idPadre());
        }
        ComboUtils.seleccionar(cmbTipo, existente.tipo());
        txtNivel.setText(String.valueOf(existente.nivel()));
        txtDescripcion.setText(existente.descripcion());
        cmbEstado.setSelectedItem(existente.estado().getEtiqueta());
        if (existente.idBanco() != null) {
          chkDatosBancarios.setSelected(true);
          ComboUtils.seleccionar(cmbBanco, existente.idBanco());
          txtNumeroCuenta.setText(existente.numeroCuenta());
          ComboUtils.seleccionar(cmbTipoCuentaBancaria, existente.tipoCuentaBancaria());
          actualizarCamposBancarios();
        }

        cmbPadre.setEnabled(false);
        cmbTipo.setEnabled(false);
        txtNivel.soloLectura();
      }
    } else {
      actualizarNivelYCodigo();
    }

    pack();
    setLocationRelativeTo(owner);
  }

  private void actualizarCamposBancarios() {
    boolean habilitado = chkDatosBancarios.isSelected();
    cmbBanco.setEnabled(habilitado);
    txtNumeroCuenta.setEnabled(habilitado);
    cmbTipoCuentaBancaria.setEnabled(habilitado);
  }

  private void actualizarNivelYCodigo() {
    if (id != null) {
      return;
    }
    String selPadre = String.valueOf(cmbPadre.getSelectedItem());
    String padreCode = "Sin cuenta padre".equals(selPadre) ? "" : ComboUtils.codigo(cmbPadre);
    int nivelPadre = 0;
    if (!padreCode.isEmpty()) {
      Integer n = nivelPorCuenta.get(padreCode);
      if (n != null) {
        nivelPadre = n;
      }
    }
    int nivel = nivelPadre + 1;
    txtNivel.setText(String.valueOf(nivel));
    try {
      String codigo = ctrl.generarCodigo(padreCode.isEmpty() ? null : padreCode);
      txtCodigo.setText(codigo);
    } catch (SQLException e) {
      Mensajes.errorSql(this, "generar código", e);
    }
    setGuardarHabilitado(nivel <= 6);
  }

  private void setGuardarHabilitado(boolean habilitado) {
    JPanel sur = (JPanel) ((BorderLayout) getContentPane().getLayout())
        .getLayoutComponent(BorderLayout.SOUTH);
    if (sur == null) {
      return;
    }
    for (java.awt.Component c : sur.getComponents()) {
      if (c instanceof javax.swing.JButton) {
        javax.swing.JButton b = (javax.swing.JButton) c;
        if ("Guardar".equals(b.getText())) {
          b.setEnabled(habilitado);
        }
      }
    }
  }

  @Override
  protected boolean guardar() {
    String descripcion = txtDescripcion.getText().trim();
    String msg = Validaciones.requerido(descripcion, "Descripción");
    if (msg != null) {
      Mensajes.error(this, msg);
      return false;
    }
    int nivel;
    try {
      nivel = Integer.parseInt(txtNivel.getText().trim());
    } catch (NumberFormatException e) {
      Mensajes.error(this, "Nivel inválido.");
      return false;
    }
    if (nivel > 6) {
      Mensajes.error(this, "El nivel no puede ser mayor que 6.");
      return false;
    }
    String tipo = ComboUtils.codigo(cmbTipo);
    if (tipo.isEmpty()) {
      Mensajes.error(this, "Seleccione el tipo de cuenta.");
      return false;
    }

    String selPadre = String.valueOf(cmbPadre.getSelectedItem());
    String padreCode = "Sin cuenta padre".equals(selPadre) ? "" : ComboUtils.codigo(cmbPadre);
    if (padreCode.isEmpty()) {
      padreCode = null;
    }

    String idBanco = null;
    String numeroCuenta = null;
    String tipoCuentaBancaria = null;
    if (chkDatosBancarios.isSelected()) {
      idBanco = ComboUtils.codigo(cmbBanco);
      if (idBanco.isEmpty()) {
        Mensajes.error(this, "Seleccione un banco.");
        return false;
      }
      numeroCuenta = txtNumeroCuenta.getText().trim();
      msg = Validaciones.requerido(numeroCuenta, "Número de cuenta");
      if (msg == null)
        msg = Validaciones.numeroCuentaBancaria(numeroCuenta, "Número de cuenta");
      if (msg != null) {
        Mensajes.error(this, msg);
        return false;
      }
      tipoCuentaBancaria = ComboUtils.codigo(cmbTipoCuentaBancaria);
      if (tipoCuentaBancaria.isEmpty()) {
        Mensajes.error(this, "Seleccione el tipo de cuenta bancaria.");
        return false;
      }
    } else if (existente != null && existente.idBanco() != null
        && !Mensajes.confirmar(this, "¿Quitar los datos bancarios asociados a esta cuenta?")) {
      chkDatosBancarios.setSelected(true);
      actualizarCamposBancarios();
      return false;
    }

    try {
      Cuenta c = new Cuenta(
          txtCodigo.getText().trim(),
          padreCode,
          tipo,
          nivel,
          descripcion,
          EstadoGeneral.fromEtiqueta(String.valueOf(cmbEstado.getSelectedItem())),
          idBanco,
          null,
          numeroCuenta,
          tipoCuentaBancaria);
      if (id == null) {
        ctrl.insertar(c);
      } else {
        ctrl.actualizar(c);
      }
      return true;
    } catch (SQLException e) {
      Mensajes.errorSql(this, "guardar la cuenta", e);
      return false;
    }
  }
}
