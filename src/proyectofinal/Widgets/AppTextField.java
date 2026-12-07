package proyectofinal.Widgets;

import java.awt.Color;
import java.awt.Insets;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Campo de texto genérico con estilo moderno simple y placeholder discreto.
 * El diseño se aplica dentro del componente para no repetirlo en las vistas.
 */
public class AppTextField extends JTextField {

  private static final Color TEXTO = Color.BLACK;
  private static final Color FONDO = Color.WHITE;
  private static final Color PLACEHOLDER = new Color(100, 116, 139);

  /** Texto del placeholder (vacío si no se configuró). */
  private String placeholder = "";
  /**
   * Evita que el DocumentListener reaccione a cambios hechos por el propio
   * componente.
   */
  private boolean ajustando;

  /** Constructor sin columnas. */
  public AppTextField() {
    super();
    aplicarEstilo();
  }

  /** Constructor con número de columnas. */
  public AppTextField(int columnas) {
    super(columnas);
    aplicarEstilo();
  }

  /** Constructor con texto inicial y columnas. */
  public AppTextField(String texto, int columnas) {
    super(texto, columnas);
    aplicarEstilo();
  }

  /** Establece el tooltip; por defecto queda vacío. */
  public AppTextField tooltip(String texto) {
    setToolTipText(texto == null ? "" : texto);
    return this;
  }

  /** Agrega una acción al pulsar Enter. */
  public AppTextField accion(ActionListener listener) {
    if (listener != null) {
      addActionListener(listener);
    }
    return this;
  }

  /**
   * Define el texto gris que se muestra cuando el campo está vacío y sin foco.
   */
  public AppTextField placeholder(String texto) {
    this.placeholder = texto == null ? "" : texto;
    actualizarVistaPlaceholder();
    return this;
  }

  /** Devuelve el componente ya configurado (patrón fluido). */
  public AppTextField build() {
    return this;
  }

  /** Devuelve el valor real del campo, sin el texto del placeholder. */
  @Override
  public String getText() {
    if (!ajustando && !placeholder.isEmpty() && super.getText().equals(placeholder)
        && !isFocusOwner()) {
      return "";
    }
    return super.getText();
  }

  /** Aplica fuente, colores, caret y margen. */
  private void aplicarEstilo() {
    setFont(proyectofinal.Utils.Tema.fuente());
    setForeground(TEXTO);
    setBackground(FONDO);
    setCaretColor(TEXTO);
    setMargin(new Insets(4, 8, 4, 8));
    setMinimumSize(new Dimension(80, 34));
    setPreferredSize(new Dimension(Math.max(120, super.getPreferredSize().width), 34));
    instalarPlaceholder();
  }

  public AppTextField soloLectura() {
    setEditable(false);
    setBackground(javax.swing.UIManager.getColor("TextField.inactiveBackground"));
    setForeground(proyectofinal.Utils.Palette.TEXTO_SUAVE);
    return this;
  }

  /**
   * Placeholder simple: al perder foco y estar vacío se muestra en gris;
   * al ganar foco se restaura el estado normal para escribir el valor real.
   */
  private void instalarPlaceholder() {
    addFocusListener(new FocusListener() {
      @Override
      public void focusGained(FocusEvent e) {
        actualizarVistaPlaceholder();
      }

      @Override
      public void focusLost(FocusEvent e) {
        actualizarVistaPlaceholder();
      }
    });
    getDocument().addDocumentListener(new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent e) {
        actualizarColor();
      }

      @Override
      public void removeUpdate(DocumentEvent e) {
        actualizarColor();
      }

      @Override
      public void changedUpdate(DocumentEvent e) {
        actualizarColor();
      }
    });
  }

  /** Sincroniza texto y color con el estado de foco. */
  private void actualizarVistaPlaceholder() {
    if (placeholder.isEmpty()) {
      setForeground(TEXTO);
      return;
    }
    ajustando = true;
    try {
      if (isFocusOwner()) {
        // Al entrar, si se mostraba el placeholder se limpia para escribir.
        if (super.getText().equals(placeholder)) {
          setText("");
        }
        setForeground(TEXTO);
      } else if (super.getText().isEmpty()) {
        setText(placeholder);
        setForeground(PLACEHOLDER);
      } else {
        setForeground(TEXTO);
      }
    } finally {
      ajustando = false;
    }
  }

  /** Mantiene el color del texto acorde a si hay valor real o placeholder. */
  private void actualizarColor() {
    if (placeholder.isEmpty() || ajustando) {
      setForeground(TEXTO);
      return;
    }
    boolean esPlaceholder = super.getText().equals(placeholder);
    setForeground(esPlaceholder && !isFocusOwner() ? PLACEHOLDER : TEXTO);
  }
}
