package proyectofinal.Widgets;

public final class ComboUtils {

  private ComboUtils() {
  }

  public static String codigo(AppComboBox combo) {
    if (combo == null || combo.getSelectedItem() == null) {
      return "";
    }
    String texto = String.valueOf(combo.getSelectedItem());
    int idx = texto.indexOf(" - ");
    if (idx >= 0) {
      return texto.substring(0, idx).trim();
    }
    return texto.trim();
  }

  public static boolean seleccionar(AppComboBox combo, String codigo) {
    if (combo == null || codigo == null) {
      return false;
    }
    for (int i = 0; i < combo.getItemCount(); i++) {
      String item = combo.getItemAt(i);
      if (item == null) {
        continue;
      }
      String prefijo = item;
      int idx = item.indexOf(" - ");
      if (idx >= 0) {
        prefijo = item.substring(0, idx).trim();
      } else {
        prefijo = item.trim();
      }
      if (prefijo.equals(codigo.trim())) {
        combo.setSelectedIndex(i);
        return true;
      }
    }
    return false;
  }
}
