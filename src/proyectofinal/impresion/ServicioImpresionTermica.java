package proyectofinal.impresion;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;

/** Ejecuta la impresión térmica mediante el script Python incluido en {@code impresora/}. */
public final class ServicioImpresionTermica {

  private static final int MAX_SALIDA_MENSAJE = 300;
  private static final String SUGERENCIA =
      "Verifique que la impresora esté encendida y ejecute impresora\\instalar_impresora.bat";

  /** Envía la imagen a la impresora. Bloquea hasta terminar; nunca lanza excepciones. */
  public ResultadoImpresion enviar(BufferedImage imagen) {
    if (imagen == null) {
      return new ResultadoImpresion(false, "No hay imagen para imprimir.");
    }
    Path script = ConfiguracionImpresion.scriptImpresora();
    if (!Files.isRegularFile(script)) {
      return new ResultadoImpresion(false,
          "No se encontró el script de impresión en " + script + ".");
    }

    Path png = null;
    try {
      png = Files.createTempFile("ticket-", ".png");
      if (!ImageIO.write(imagen, "png", png.toFile())) {
        return new ResultadoImpresion(false, "No se pudo generar la imagen del ticket.");
      }
      return ejecutarCandidatos(png);
    } catch (IOException e) {
      return new ResultadoImpresion(false,
          "No se pudo preparar la impresión: " + recortar(e.getMessage()));
    } finally {
      borrar(png);
    }
  }

  private ResultadoImpresion ejecutarCandidatos(Path png) {
    List<List<String>> candidatos = new ArrayList<>();
    Path venv = ConfiguracionImpresion.pythonVenv();
    if (venv != null) {
      candidatos.add(List.of(venv.toString()));
    }
    candidatos.add(List.of("python"));
    candidatos.add(List.of("py", "-3"));
    candidatos.add(List.of("mise", "exec", "--", "python"));

    for (List<String> python : candidatos) {
      List<String> comando = new ArrayList<>(python);
      comando.add("print.py");
      comando.add(png.toString());
      comando.add("-d");
      comando.add(ConfiguracionImpresion.DISPOSITIVO_BLE);
      comando.add("-b");
      comando.add(ConfiguracionImpresion.ALGORITMO_DITHERING);
      comando.add("-i");
      comando.add(ConfiguracionImpresion.INTENSIDAD);
      ResultadoImpresion resultado = ejecutar(comando);
      if (resultado != null) {
        return resultado;
      }
    }
    return new ResultadoImpresion(false,
        "No se encontró un intérprete de Python disponible. "
            + "Ejecute impresora\\instalar_impresora.bat.");
  }

  /** Devuelve el resultado del proceso, o {@code null} si no se pudo lanzar. */
  private ResultadoImpresion ejecutar(List<String> comando) {
    ProcessBuilder builder = new ProcessBuilder(comando);
    builder.directory(ConfiguracionImpresion.carpetaImpresora().toFile());
    builder.redirectErrorStream(true);
    builder.environment().put("PYTHONIOENCODING", "utf-8");

    Process proceso = null;
    try {
      proceso = builder.start();
      final Process activo = proceso;
      StringBuilder salida = new StringBuilder();
      Thread lector = new Thread(() -> leerSalida(activo, salida), "salida-impresora");
      lector.setDaemon(true);
      lector.start();

      if (!proceso.waitFor(ConfiguracionImpresion.TIMEOUT_SEGUNDOS, TimeUnit.SECONDS)) {
        proceso.destroyForcibly();
        return new ResultadoImpresion(false,
            "La impresora no respondió a tiempo. " + SUGERENCIA);
      }
      lector.join(2000);
      if (proceso.exitValue() == 0) {
        return new ResultadoImpresion(true, "Documento enviado a la impresora");
      }
      return new ResultadoImpresion(false, mensajeError(salida));
    } catch (IOException e) {
      if (proceso != null) {
        proceso.destroyForcibly();
      }
      return null;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      if (proceso != null) {
        proceso.destroyForcibly();
      }
      return new ResultadoImpresion(false, "La impresión se interrumpió.");
    } finally {
      if (proceso != null) {
        proceso.destroy();
      }
    }
  }

  private void leerSalida(Process proceso, StringBuilder salida) {
    try (BufferedReader lector = new BufferedReader(
        new InputStreamReader(proceso.getInputStream(), StandardCharsets.UTF_8))) {
      String linea;
      while ((linea = lector.readLine()) != null) {
        synchronized (salida) {
          salida.append(linea).append('\n');
        }
      }
    } catch (IOException e) {
      // El proceso se cerró: no hay nada más que leer.
    }
  }

  private String mensajeError(StringBuilder salida) {
    String detalle;
    synchronized (salida) {
      detalle = salida.toString().trim();
    }
    if (detalle.isEmpty()) {
      return "No se pudo imprimir. " + SUGERENCIA;
    }
    return "No se pudo imprimir: " + recortar(detalle) + ". " + SUGERENCIA;
  }

  private static String recortar(String texto) {
    if (texto == null) {
      return "";
    }
    String limpio = texto.trim();
    if (limpio.length() <= MAX_SALIDA_MENSAJE) {
      return limpio;
    }
    return limpio.substring(limpio.length() - MAX_SALIDA_MENSAJE);
  }

  private static void borrar(Path archivo) {
    if (archivo == null) {
      return;
    }
    try {
      Files.deleteIfExists(archivo);
    } catch (IOException e) {
      // Archivo temporal: si no se puede borrar, no afecta el resultado.
    }
  }
}

