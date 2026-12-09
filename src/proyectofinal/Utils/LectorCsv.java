package proyectofinal.Utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class LectorCsv {

  private LectorCsv() {
  }

  public static List<String[]> leer(File archivo, char separador) throws IOException {
    if (archivo == null) {
      throw new IOException("No se seleccionó ningún archivo.");
    }
    if (!archivo.exists() || !archivo.isFile()) {
      throw new IOException("El archivo no existe: " + archivo.getName());
    }

    List<String[]> filas = new ArrayList<>();
    try (BufferedReader br = new BufferedReader(
        new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
      consumirBom(br);

      List<String> filaActual = new ArrayList<>();
      StringBuilder campo = new StringBuilder();
      boolean enComillas = false;
      boolean huboDatos = false;

      int c;
      while ((c = br.read()) != -1) {
        char ch = (char) c;
        huboDatos = true;
        if (enComillas) {
          if (ch == '"') {
            br.mark(1);
            int siguiente = br.read();
            if (siguiente == '"') {
              campo.append('"');
            } else {
              enComillas = false;
              if (siguiente != -1) {
                char s = (char) siguiente;
                if (s == separador) {
                  filaActual.add(campo.toString());
                  campo.setLength(0);
                } else if (s == '\n') {
                  filaActual.add(campo.toString());
                  agregarFila(filas, filaActual);
                  filaActual = new ArrayList<>();
                  campo.setLength(0);
                } else if (s == '\r') {
                  filaActual.add(campo.toString());
                  agregarFila(filas, filaActual);
                  filaActual = new ArrayList<>();
                  campo.setLength(0);
                  br.mark(1);
                  int siguiente2 = br.read();
                  if (siguiente2 != '\n' && siguiente2 != -1) {
                    br.reset();
                  }
                } else {
                  // Texto después de la comilla de cierre: se conserva.
                  campo.append(s);
                }
              }
            }
          } else {
            campo.append(ch);
          }
        } else {
          if (ch == '"') {
            if (campo.length() == 0) {
              enComillas = true;
            } else {
              campo.append(ch);
            }
          } else if (ch == separador) {
            filaActual.add(campo.toString());
            campo.setLength(0);
          } else if (ch == '\n') {
            filaActual.add(campo.toString());
            agregarFila(filas, filaActual);
            filaActual = new ArrayList<>();
            campo.setLength(0);
          } else if (ch == '\r') {
            filaActual.add(campo.toString());
            agregarFila(filas, filaActual);
            filaActual = new ArrayList<>();
            campo.setLength(0);
            br.mark(1);
            int siguiente = br.read();
            if (siguiente != '\n' && siguiente != -1) {
              br.reset();
            }
          } else {
            campo.append(ch);
          }
        }
      }

      if (huboDatos && (campo.length() > 0 || !filaActual.isEmpty())) {
        filaActual.add(campo.toString());
        agregarFila(filas, filaActual);
      }
    }
    return filas;
  }

  private static void agregarFila(List<String[]> filas, List<String> filaActual) {
    boolean vacia = true;
    for (String v : filaActual) {
      if (v != null && !v.trim().isEmpty()) {
        vacia = false;
        break;
      }
    }
    if (!vacia) {
      filas.add(filaActual.toArray(new String[0]));
    }
  }

  private static void consumirBom(BufferedReader br) throws IOException {
    br.mark(1);
    int c = br.read();
    if (c != 0xFEFF && c != -1) {
      br.reset();
    }
  }
}
