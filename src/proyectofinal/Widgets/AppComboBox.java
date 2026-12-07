package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.event.ActionListener;
import java.awt.Dimension;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/**
 * ComboBox genérico con estilo moderno simple, reutilizable en toda la app.
 * El diseño se aplica dentro del componente para no repetirlo en las vistas.
 */
public class AppComboBox extends JComboBox<String> {

  /** Constructor con elementos iniciales. */
  public AppComboBox(String... items) {
    super(items);
    aplicarEstilo();
  }

  /** Constructor con un Vector de elementos (datos dinámicos). */
  public AppComboBox(Vector<String> items) {
    super(items);
    aplicarEstilo();
  }

  /** Constructor con un modelo propio (datos dinámicos). */
  public AppComboBox(DefaultComboBoxModel<String> modelo) {
    super(modelo);
    aplicarEstilo();
  }

  /** Establece el tooltip; por defecto queda vacío. */
  public AppComboBox tooltip(String texto) {
    setToolTipText(texto == null ? "" : texto);
    return this;
  }

  /** Agrega una acción al cambio de selección. */
  public AppComboBox accion(ActionListener listener) {
    if (listener != null) {
      addActionListener(listener);
    }
    return this;
  }

  /** Selecciona un elemento si existe en el modelo. */
  public AppComboBox seleccion(String item) {
    if (item != null) {
      setSelectedItem(item);
    }
    return this;
  }

  /** Devuelve el componente ya configurado (patrón fluido). */
  public AppComboBox build() {
    return this;
  }

  /** Aplica fuente y colores base. */
  private void aplicarEstilo() {
    setFont(proyectofinal.Utils.Tema.fuente());
    setBackground(Color.WHITE);
    setForeground(Color.BLACK);
    setFocusable(true);
    setMinimumSize(new Dimension(100, 34));
    setPreferredSize(new Dimension(Math.max(140, super.getPreferredSize().width), 34));
  }

  public AppComboBox soloLectura() {
    setEnabled(false);
    return this;
  }
}
