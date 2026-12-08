package proyectofinal.Widgets;

import java.awt.event.ActionListener;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.DefaultComboBoxModel;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.text.JTextComponent;

/** Combo editable que consulta opciones mientras el usuario escribe. */
public class BuscadorComboBox extends AppComboBox {

  private static final Logger LOG = Logger.getLogger(BuscadorComboBox.class.getName());
  private static final int FILAS_VISIBLES = 10;

  private Function<String, List<String>> proveedor;
  private final Timer temporizador;
  private boolean actualizando;
  private int solicitud;
  private String ultimaConsulta;

  public BuscadorComboBox() {
    super(new String[0]);
    setEditable(true);
    setMaximumRowCount(FILAS_VISIBLES);
    temporizador = new Timer(250, e -> consultar());
    temporizador.setRepeats(false);
    JTextComponent editor = (JTextComponent) getEditor().getEditorComponent();
    editor.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
      public void insertUpdate(javax.swing.event.DocumentEvent e) { programarConsulta(); }
      public void removeUpdate(javax.swing.event.DocumentEvent e) { programarConsulta(); }
      public void changedUpdate(javax.swing.event.DocumentEvent e) { programarConsulta(); }
    });
    addPopupMenuListener(new PopupMenuListener() {
      @Override
      public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
        if (!actualizando) {
          String texto = textoActual();
          String seleccion = getSelectedItem() == null ? "" : getSelectedItem().toString();
          consultar(texto.equals(seleccion) && opcionSeleccionadaValida() ? "" : texto);
        }
      }

      @Override
      public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
      }

      @Override
      public void popupMenuCanceled(PopupMenuEvent e) {
      }
    });
  }

  public BuscadorComboBox buscarCon(Function<String, List<String>> proveedor) {
    this.proveedor = proveedor;
    ultimaConsulta = null;
    return this;
  }

  public BuscadorComboBox alSeleccionar(ActionListener listener) {
    accion(e -> {
      if (!actualizando && listener != null && opcionSeleccionadaValida()) {
        listener.actionPerformed(e);
      }
    });
    return this;
  }

  public BuscadorComboBox cargarOpcionesIniciales(List<String> opciones) {
    actualizando = true;
    try {
      DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
      if (opciones != null) {
        for (String opcion : opciones) {
          modelo.addElement(opcion);
        }
      }
      setModel(modelo);
      if (modelo.getSize() > 0) {
        setSelectedIndex(0);
      }
    } finally {
      actualizando = false;
    }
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
    consultar(textoActual());
  }

  private void consultar(String filtro) {
    if (proveedor == null) {
      return;
    }
    String texto = textoActual();
    String consulta = filtro == null ? "" : filtro.trim();
    if (consulta.equals(ultimaConsulta)) {
      return;
    }
    ultimaConsulta = consulta;
    int idSolicitud = ++solicitud;
    new SwingWorker<List<String>, Void>() {
      @Override
      protected List<String> doInBackground() {
        return proveedor.apply(consulta);
      }

      @Override
      protected void done() {
        if (idSolicitud != solicitud || !texto.equals(textoActual())) {
          return;
        }
        try {
          List<String> resultados = get();
          actualizando = true;
          DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
          if (resultados != null) {
            for (String resultado : resultados) {
              modelo.addElement(resultado);
            }
          }
          setModel(modelo);
          setSelectedItem(texto);
          actualizando = false;
          if (!texto.isEmpty() && (isFocusOwner() || getEditor().getEditorComponent().isFocusOwner())) {
            showPopup();
          }
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          LOG.log(Level.WARNING, "Se interrumpió la búsqueda de opciones.", e);
        } catch (ExecutionException e) {
          actualizando = false;
          LOG.log(Level.WARNING, "No se pudieron cargar las opciones del buscador.", e.getCause());
        } catch (RuntimeException e) {
          actualizando = false;
          LOG.log(Level.WARNING, "No se pudieron mostrar las opciones del buscador.", e);
        }
      }
    }.execute();
  }

  private boolean opcionSeleccionadaValida() {
    Object seleccion = getSelectedItem();
    if (seleccion == null) {
      return false;
    }
    for (int i = 0; i < getItemCount(); i++) {
      if (seleccion.equals(getItemAt(i))) {
        return true;
      }
    }
    return false;
  }

  private String textoActual() {
    Object item = getEditor().getItem();
    return item == null ? "" : item.toString().trim();
  }
}
