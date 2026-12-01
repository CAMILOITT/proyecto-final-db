package proyectofinal.Widgets;

import java.awt.event.ActionListener;
import java.util.List;
import java.util.function.Function;

import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.text.JTextComponent;

/** Combo editable que consulta opciones mientras el usuario escribe. */
public class BuscadorComboBox extends AppComboBox {

  private Function<String, List<String>> proveedor;
  private final Timer temporizador;
  private boolean actualizando;
  private int solicitud;

  public BuscadorComboBox() {
    super(new String[0]);
    setEditable(true);
    temporizador = new Timer(250, e -> consultar());
    temporizador.setRepeats(false);
    JTextComponent editor = (JTextComponent) getEditor().getEditorComponent();
    editor.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
      public void insertUpdate(javax.swing.event.DocumentEvent e) { programarConsulta(); }
      public void removeUpdate(javax.swing.event.DocumentEvent e) { programarConsulta(); }
      public void changedUpdate(javax.swing.event.DocumentEvent e) { programarConsulta(); }
    });
  }

  public BuscadorComboBox buscarCon(Function<String, List<String>> proveedor) {
    this.proveedor = proveedor;
    return this;
  }

  public BuscadorComboBox alSeleccionar(ActionListener listener) {
    accion(e -> {
      if (!actualizando && listener != null) {
        listener.actionPerformed(e);
      }
    });
    return this;
  }

  public void consultarAhora() {
    temporizador.stop();
    consultar();
  }

  private void programarConsulta() {
    if (!actualizando && proveedor != null) {
      temporizador.restart();
    }
  }

  private void consultar() {
    if (proveedor == null) {
      return;
    }
    String texto = textoActual();
    int idSolicitud = ++solicitud;
    new SwingWorker<List<String>, Void>() {
      @Override
      protected List<String> doInBackground() {
        return proveedor.apply(texto);
      }

      @Override
      protected void done() {
        if (idSolicitud != solicitud) {
          return;
        }
        try {
          List<String> resultados = get();
          actualizando = true;
          removeAllItems();
          for (String resultado : resultados) {
            addItem(resultado);
          }
          setSelectedItem(texto);
          actualizando = false;
        } catch (Exception ignored) {
          actualizando = false;
        }
      }
    }.execute();
  }

  private String textoActual() {
    Object item = getEditor().getItem();
    return item == null ? "" : item.toString().trim();
  }
}
