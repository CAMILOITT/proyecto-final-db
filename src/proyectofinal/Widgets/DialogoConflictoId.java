package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;

public class DialogoConflictoId extends JDialog {

  public enum Accion {
    AUTOGENERAR, EDITAR, CANCELAR
  }

  private Accion accion = Accion.CANCELAR;
  private final AppTextField txtId = new AppTextField(16);

  public DialogoConflictoId(Window owner, int numeroFila, String tabla, String idConflicto) {
    super(owner, "Conflicto de ID", ModalityType.APPLICATION_MODAL);
    getContentPane().setBackground(java.awt.Color.WHITE);
    getContentPane().setLayout(new BorderLayout(8, 8));

    JPanel contenido = new JPanel(new GridBagLayout());
    contenido.setOpaque(false);
    contenido.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 2;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1;
    gbc.insets = new Insets(0, 0, 8, 0);

    JLabel titulo = new JLabel("Se encontró un ID en conflicto");
    titulo.setFont(Tema.fuente(java.awt.Font.BOLD, 14f));
    titulo.setForeground(Palette.TITULO);
    contenido.add(titulo, gbc);

    gbc.gridy++;
    gbc.insets = new Insets(0, 0, 4, 0);
    JLabel detalle = new JLabel("<html>La fila <b>" + numeroFila + "</b> de la tabla <b>"
        + escapar(tabla) + "</b> usa el ID <b>" + escapar(idConflicto)
        + "</b>, que ya existe o está repetido.</html>");
    detalle.setFont(Tema.fuente(java.awt.Font.PLAIN, 12f));
    detalle.setForeground(Palette.HOME_TITULO);
    contenido.add(detalle, gbc);

    gbc.gridy++;
    gbc.insets = new Insets(0, 0, 10, 0);
    JLabel ayuda = new JLabel("Puede autogenerar un ID nuevo, editarlo manualmente o cancelar toda la importación.");
    ayuda.setFont(Tema.fuente(java.awt.Font.PLAIN, 11f));
    ayuda.setForeground(Palette.TEXTO_SUAVE);
    contenido.add(ayuda, gbc);

    gbc.gridy++;
    gbc.gridwidth = 1;
    gbc.weightx = 0;
    gbc.fill = GridBagConstraints.NONE;
    gbc.insets = new Insets(4, 0, 4, 8);
    JLabel lblId = new JLabel("ID:");
    lblId.setFont(Tema.fuente(java.awt.Font.BOLD, 12f));
    contenido.add(lblId, gbc);

    gbc.gridx = 1;
    gbc.weightx = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(4, 0, 4, 0);
    txtId.setText(idConflicto == null ? "" : idConflicto);
    txtId.setToolTipText("Edite el ID para resolver el conflicto manualmente");
    contenido.add(txtId, gbc);

    getContentPane().add(contenido, BorderLayout.CENTER);

    JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
    sur.setOpaque(false);
    sur.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Palette.BORDE_SUAVE));

    AppButton btnAutogenerar = new AppButton("Autogenerar", "mas");
    btnAutogenerar.setToolTipText("Generar automáticamente un ID disponible");
    btnAutogenerar.accion(e -> {
      accion = Accion.AUTOGENERAR;
      dispose();
    });

    AppButton btnEditar = new AppButton("Usar ID editado", "guardar").primario();
    btnEditar.setToolTipText("Usar el ID escrito en el campo");
    btnEditar.accion(e -> {
      accion = Accion.EDITAR;
      dispose();
    });

    AppButton btnCancelar = new AppButton("Cancelar importación", "equis");
    btnCancelar.setToolTipText("Cancelar toda la importación (no se importará nada)");
    btnCancelar.accion(e -> {
      accion = Accion.CANCELAR;
      dispose();
    });

    sur.add(btnAutogenerar);
    sur.add(btnEditar);
    sur.add(btnCancelar);
    getContentPane().add(sur, BorderLayout.SOUTH);

    getRootPane().setDefaultButton(btnEditar);
    getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
        .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelar");
    getRootPane().getActionMap().put("cancelar", new javax.swing.AbstractAction() {
      @Override
      public void actionPerformed(java.awt.event.ActionEvent e) {
        accion = Accion.CANCELAR;
        dispose();
      }
    });

    setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        accion = Accion.CANCELAR;
        dispose();
      }
    });

    setResizable(false);
    pack();
    setLocationRelativeTo(owner);
  }

  public Accion getAccion() {
    return accion;
  }

  public String getIdEditado() {
    return txtId.getText().trim();
  }

  public Accion mostrar() {
    setVisible(true);
    return accion;
  }

  private static String escapar(String texto) {
    if (texto == null) {
      return "";
    }
    return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }
}
