package proyectofinal.impresion;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Parámetros de impresión. Incluye datos del comercio para tickets de texto (32 columnas) y
 * parámetros de renderizado/impresión usados por reportes y vista previa.
 */
public final class ConfiguracionImpresion {

  /** Ancho del cabezal en píxeles (usado por renderizado de reportes/vista previa). */
  public static final int ANCHO_PX = 384;

  /** Ancho aproximado del papel en centímetros (informativo, vista previa). */
  public static final double ANCHO_PAPEL_CM = 10.0;

  /** Margen lateral en píxeles dentro del ticket. */
  public static final int MARGEN_PX = 12;

  public static final String NOMBRE_COMERCIO = "MiTienda";
  public static final String SUBTITULO_COMERCIO = "Sistema Comercial";
  public static final String RUC_COMERCIO = "RUC: 0000000000000";
  public static final String DIRECCION_COMERCIO = "Direccion: --";
  public static final String MENSAJE_PIE = "GRACIAS POR SU COMPRA";

  public static final String DISPOSITIVO_BLE = "MXW01";
  public static final String ALGORITMO_DITHERING = "floyd-steinberg";
  public static final String INTENSIDAD = "0x5D";

  /** Tiempo máximo de espera del proceso de impresión, en segundos. */
  public static final int TIMEOUT_SEGUNDOS = 180;

  private static final String NOMBRE_CARPETA = "impresora";
  private static final String NOMBRE_SCRIPT = "print.py";
  private static final String RUTA_VENV = "venv/Scripts/python.exe";

  private ConfiguracionImpresion() {
  }

  /**
   * Busca hacia arriba desde el directorio de trabajo la carpeta que contiene
   * {@code impresora/print.py} y devuelve esa carpeta {@code impresora}.
   * Si no la encuentra devuelve {@code <user.dir>/impresora} (ruta inexistente).
   */
  public static Path carpetaImpresora() {
    Path actual = Path.of(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
    while (actual != null) {
      Path candidata = actual.resolve(NOMBRE_CARPETA);
      if (Files.isRegularFile(candidata.resolve(NOMBRE_SCRIPT))) {
        return candidata;
      }
      actual = actual.getParent();
    }
    return Path.of(System.getProperty("user.dir", ".")).toAbsolutePath().normalize()
        .resolve(NOMBRE_CARPETA);
  }

  /** Ruta del script {@code print.py}. */
  public static Path scriptImpresora() {
    return carpetaImpresora().resolve(NOMBRE_SCRIPT);
  }

  /** Intérprete Python del entorno virtual, o {@code null} si no existe. */
  public static Path pythonVenv() {
    Path python = carpetaImpresora().resolve(RUTA_VENV);
    return Files.isRegularFile(python) ? python : null;
  }
}
