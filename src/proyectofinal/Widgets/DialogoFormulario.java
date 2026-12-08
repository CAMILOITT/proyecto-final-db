package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

public abstract class DialogoFormulario extends JDialog {

  private boolean guardado = false;

  public DialogoFormulario(Window owner, String titulo, JPanel contenido) {
    super(owner, titulo, ModalityType.APPLICATION_MODAL);
    getContentPane().setBackground(java.awt.Color.WHITE);
    getContentPane().setLayout(new BorderLayout());
    JPanel centro = new JPanel(new BorderLayout());
    centro.setOpaque(false);
    centro.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 12, 16));
    centro.add(contenido, BorderLayout.CENTER);
    getContentPane().add(centro, BorderLayout.CENTER);

    JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
    sur.setOpaque(false);
    AppButton cancelar = new AppButton("Cancelar", "equis");
    cancelar.accion(e -> cerrar());
    AppButton guardar = new AppButton("Guardar", "guardar").primario();
    guardar.accion(e -> {
      if (guardar()) {
        guardado = true;
        dispose();
      }
    });
    sur.add(cancelar);
    sur.add(guardar);
    getContentPane().add(sur, BorderLayout.SOUTH);

    getRootPane().setDefaultButton(guardar);
    InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
    getRootPane().getActionMap().put("cerrar", new javax.swing.AbstractAction() {
      @Override
      public void actionPerformed(java.awt.event.ActionEvent e) {
        cerrar();
      }
    });
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cerrar");

    setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        cerrar();
      }
    });
    setResizable(false);
    pack();
    setLocationRelativeTo(owner);
  }

  public boolean abrir() {
    setVisible(true);
    return guardado;
  }

  protected abstract boolean guardar();

  protected boolean confirmarCierre() {
    return true;
  }

  private void cerrar() {
    if (confirmarCierre()) {
      dispose();
    }
  }
}
