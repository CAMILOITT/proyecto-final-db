package proyectofinal.Utils;

import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.UIManager;

public final class Tema {

  private static Font base;

  private static final Map<String, Font> cacheFuentes = new HashMap<>();

  private Tema() {
  }

  public static void aplicar() {
    try {
      UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
    } catch (Exception e) {
      // Si Nimbus no está disponible se conserva el look and feel por defecto.
    }

    UIManager.put("nimbusBase", new Color(31, 78, 121));
    UIManager.put("nimbusBlueGrey", new Color(214, 217, 223));
    UIManager.put("control", new Color(245, 246, 248));
    UIManager.put("info", new Color(250, 250, 250));
    UIManager.put("nimbusSelectionBackground", new Color(51, 122, 183));
    UIManager.put("nimbusLightBackground", Color.WHITE);
    UIManager.put("nimbusFocus", new Color(51, 122, 183));

    Font fuenteBase = UIManager.getFont("Label.font");
    if (fuenteBase == null) {
      fuenteBase = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    }
    base = fuenteBase.deriveFont(13f);

    List<Object> claves = new ArrayList<>(java.util.Collections.list(UIManager.getDefaults().keys()));
    for (Object clave : claves) {
      Object valor = UIManager.get(clave);
      if (valor instanceof Font) {
        UIManager.put(clave, base.deriveFont(((Font) valor).getStyle()));
      }
    }

    UIManager.put("Table.rowHeight", 28);
    UIManager.put("Table.showGrid", false);
    UIManager.put("OptionPane.messageFont", base);
    UIManager.put("OptionPane.buttonFont", base);
  }

  public static Font fuente() {
    if (base == null) {
      Font fuenteBase = UIManager.getFont("Label.font");
      if (fuenteBase == null) {
        fuenteBase = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
      }
      base = fuenteBase.deriveFont(13f);
    }
    return base;
  }

  public static Font fuente(int estilo) {
    return fuente().deriveFont(estilo);
  }

  public static Font fuente(int estilo, float tam) {
    String clave = estilo + "-" + tam;
    if (cacheFuentes.containsKey(clave)) {
      return cacheFuentes.get(clave);
    }

    String[] preferidas = { "Plus Jakarta Sans", "Inter", "Segoe UI", "SansSerif" };
    Font resultado = null;

    for (String nombre : preferidas) {
      Font f = new Font(nombre, estilo, Math.round(tam));
      if (!"Dialog".equalsIgnoreCase(f.getFamily()) || "SansSerif".equalsIgnoreCase(nombre)) {
        resultado = f.deriveFont(estilo, tam);
        break;
      }
    }

    if (resultado == null) {
      resultado = fuente().deriveFont(estilo, tam);
    }

    cacheFuentes.put(clave, resultado);
    return resultado;
  }
}