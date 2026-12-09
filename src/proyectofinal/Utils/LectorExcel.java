package proyectofinal.Utils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

public final class LectorExcel {

  private LectorExcel() {
  }

  public static List<String[]> leer(File archivo) throws IOException {
    if (archivo == null) {
      throw new IOException("No se seleccionó ningún archivo.");
    }
    if (!archivo.exists() || !archivo.isFile()) {
      throw new IOException("El archivo no existe: " + archivo.getName());
    }

    String nombre = archivo.getName().toLowerCase();
    if (nombre.endsWith(".xls")) {
      throw new IOException("El formato .xls (Excel antiguo) no es compatible. Guarde el archivo como .xlsx o .csv.");
    }
    if (!nombre.endsWith(".xlsx")) {
      throw new IOException("Formato de archivo no soportado: " + archivo.getName() + ". Use .xlsx o .csv.");
    }

    try (ZipFile zip = new ZipFile(archivo)) {
      List<String> sharedStrings = leerSharedStrings(zip);
      String rutaHoja = resolverPrimeraHoja(zip);
      return leerHoja(zip, rutaHoja, sharedStrings);
    } catch (IOException e) {
      throw e;
    } catch (Exception e) {
      throw new IOException("No se pudo leer el archivo Excel: " + e.getMessage(), e);
    }
  }

  private static List<String> leerSharedStrings(ZipFile zip) throws IOException, XMLStreamException {
    ZipEntry entry = zip.getEntry("xl/sharedStrings.xml");
    List<String> lista = new ArrayList<>();
    if (entry == null) {
      return lista;
    }

    XMLInputFactory factory = crearFactory();
    try (InputStream is = zip.getInputStream(entry)) {
      XMLStreamReader reader = factory.createXMLStreamReader(is);
      try {
        boolean enSi = false;
        boolean enTexto = false;
        StringBuilder textoActual = new StringBuilder();

        while (reader.hasNext()) {
          int evento = reader.next();
          if (evento == XMLStreamConstants.START_ELEMENT) {
            String nombre = reader.getLocalName();
            if ("si".equals(nombre)) {
              enSi = true;
              textoActual.setLength(0);
            } else if (enSi && "t".equals(nombre)) {
              enTexto = true;
            }
          } else if (evento == XMLStreamConstants.CHARACTERS || evento == XMLStreamConstants.CDATA) {
            if (enTexto) {
              textoActual.append(reader.getText());
            }
          } else if (evento == XMLStreamConstants.END_ELEMENT) {
            String nombre = reader.getLocalName();
            if ("t".equals(nombre)) {
              enTexto = false;
            } else if ("si".equals(nombre)) {
              lista.add(textoActual.toString());
              enSi = false;
              textoActual.setLength(0);
            }
          }
        }
      } finally {
        reader.close();
      }
    }
    return lista;
  }

  private static String resolverPrimeraHoja(ZipFile zip) throws IOException, XMLStreamException {
    // Intentar workbook.xml para obtener el rId de la primera hoja
    String rIdPrimera = null;
    ZipEntry workbook = zip.getEntry("xl/workbook.xml");
    if (workbook != null) {
      XMLInputFactory factory = crearFactory();
      try (InputStream is = zip.getInputStream(workbook)) {
        XMLStreamReader reader = factory.createXMLStreamReader(is);
        try {
          while (reader.hasNext()) {
            int evento = reader.next();
            if (evento == XMLStreamConstants.START_ELEMENT && "sheet".equals(reader.getLocalName())) {
              // atributo r:id (namespace relationships)
              String rid = atributo(reader, "id");
              if (rid == null) {
                rid = atributoPorLocal(reader, "id");
              }
              if (rid != null && !rid.isBlank()) {
                rIdPrimera = rid;
                break;
              }
            }
          }
        } finally {
          reader.close();
        }
      }
    }

    // Resolver rId a ruta mediante rels
    if (rIdPrimera != null) {
      ZipEntry rels = zip.getEntry("xl/_rels/workbook.xml.rels");
      if (rels != null) {
        String destino = resolverRelacion(zip, rels, rIdPrimera);
        if (destino != null && !destino.isBlank()) {
          String ruta = normalizarRutaHoja(destino);
          if (zip.getEntry(ruta) != null) {
            return ruta;
          }
        }
      }
    }

    // Fallback: primera hoja por nombre común
    if (zip.getEntry("xl/worksheets/sheet1.xml") != null) {
      return "xl/worksheets/sheet1.xml";
    }

    // Último recurso: buscar cualquier worksheet
    java.util.Enumeration<? extends ZipEntry> entries = zip.entries();
    while (entries.hasMoreElements()) {
      ZipEntry e = entries.nextElement();
      String name = e.getName();
      if (name.startsWith("xl/worksheets/sheet") && name.endsWith(".xml")) {
        return name;
      }
    }

    throw new IOException("No se encontró una hoja de cálculo en el archivo .xlsx.");
  }

  private static String resolverRelacion(ZipFile zip, ZipEntry rels, String rId)
      throws IOException, XMLStreamException {
    XMLInputFactory factory = crearFactory();
    try (InputStream is = zip.getInputStream(rels)) {
      XMLStreamReader reader = factory.createXMLStreamReader(is);
      try {
        while (reader.hasNext()) {
          int evento = reader.next();
          if (evento == XMLStreamConstants.START_ELEMENT && "Relationship".equals(reader.getLocalName())) {
            String id = reader.getAttributeValue(null, "Id");
            if (rId.equals(id)) {
              return reader.getAttributeValue(null, "Target");
            }
          }
        }
      } finally {
        reader.close();
      }
    }
    return null;
  }

  private static String normalizarRutaHoja(String destino) {
    String ruta = destino.trim();
    if (ruta.startsWith("/")) {
      ruta = ruta.substring(1);
    }
    if (!ruta.startsWith("xl/")) {
      ruta = "xl/" + ruta;
    }
    return ruta;
  }

  private static List<String[]> leerHoja(ZipFile zip, String rutaHoja, List<String> sharedStrings)
      throws IOException, XMLStreamException {
    ZipEntry hoja = zip.getEntry(rutaHoja);
    if (hoja == null) {
      throw new IOException("No se pudo abrir la hoja del archivo .xlsx.");
    }

    List<String[]> filas = new ArrayList<>();
    int maxColumnas = 0;

    XMLInputFactory factory = crearFactory();
    try (InputStream is = zip.getInputStream(hoja)) {
      XMLStreamReader reader = factory.createXMLStreamReader(is);
      try {
        boolean enCelda = false;
        boolean enValor = false;
        boolean enInlineStr = false;
        boolean enTextoInline = false;
        String tipoCelda = null;
        String referencia = null;
        StringBuilder valorActual = new StringBuilder();
        StringBuilder textoInline = new StringBuilder();
        Map<Integer, String> filaActual = new HashMap<>();
        int indiceFilaActual = -1;

        while (reader.hasNext()) {
          int evento = reader.next();
          if (evento == XMLStreamConstants.START_ELEMENT) {
            String nombre = reader.getLocalName();
            if ("row".equals(nombre)) {
              filaActual = new HashMap<>();
              indiceFilaActual = parseEntero(reader.getAttributeValue(null, "r"), indiceFilaActual + 1);
            } else if ("c".equals(nombre)) {
              enCelda = true;
              tipoCelda = reader.getAttributeValue(null, "t");
              referencia = reader.getAttributeValue(null, "r");
              valorActual.setLength(0);
              textoInline.setLength(0);
            } else if (enCelda && "v".equals(nombre)) {
              enValor = true;
            } else if (enCelda && "inlineStr".equals(nombre)) {
              enInlineStr = true;
            } else if (enInlineStr && "t".equals(nombre)) {
              enTextoInline = true;
            } else if ("is".equals(nombre) && enCelda) {
              // contenedor inlineStr, se maneja por <t>
            }
          } else if (evento == XMLStreamConstants.CHARACTERS || evento == XMLStreamConstants.CDATA) {
            if (enValor) {
              valorActual.append(reader.getText());
            } else if (enTextoInline) {
              textoInline.append(reader.getText());
            }
          } else if (evento == XMLStreamConstants.END_ELEMENT) {
            String nombre = reader.getLocalName();
            if ("v".equals(nombre)) {
              enValor = false;
            } else if ("t".equals(nombre) && enTextoInline) {
              enTextoInline = false;
            } else if ("inlineStr".equals(nombre)) {
              enInlineStr = false;
            } else if ("c".equals(nombre) && enCelda) {
              String valor = resolverValorCelda(tipoCelda, valorActual.toString(), textoInline.toString(), sharedStrings);
              int indiceColumna = indiceColumna(referencia, filaActual.size());
              filaActual.put(indiceColumna, valor);
              if (indiceColumna + 1 > maxColumnas) {
                maxColumnas = indiceColumna + 1;
              }
              enCelda = false;
              tipoCelda = null;
              referencia = null;
              valorActual.setLength(0);
              textoInline.setLength(0);
            } else if ("row".equals(nombre)) {
              if (!filaActual.isEmpty()) {
                filas.add(expandirFila(filaActual, maxColumnas));
              }
            }
          }
        }
      } finally {
        reader.close();
      }
    }

    // Normalizar longitud de todas las filas al máximo y filtrar filas vacías
    List<String[]> resultado = new ArrayList<>();
    for (String[] fila : filas) {
      String[] normalizada = normalizarFila(fila, maxColumnas);
      if (!filaVacia(normalizada)) {
        resultado.add(normalizada);
      }
    }
    return resultado;
  }

  private static String resolverValorCelda(String tipo, String valor, String textoInline, List<String> sharedStrings) {
    String t = tipo == null ? "" : tipo.trim();
    if ("inlineStr".equals(t)) {
      return textoInline == null ? "" : textoInline;
    }
    if ("s".equals(t)) {
      Integer idx = parseEnteroObjeto(valor);
      if (idx == null) {
        return "";
      }
      if (idx >= 0 && idx < sharedStrings.size()) {
        String s = sharedStrings.get(idx);
        return s == null ? "" : s;
      }
      return "";
    }
    if ("b".equals(t)) {
      String v = valor == null ? "" : valor.trim();
      if ("1".equals(v) || "true".equalsIgnoreCase(v)) {
        return "TRUE";
      }
      if ("0".equals(v) || "false".equalsIgnoreCase(v)) {
        return "FALSE";
      }
      return v;
    }
    // n, str, null, etc.
    String v = valor == null ? "" : valor.trim();
    return v;
  }

  private static int indiceColumna(String referencia, int ordenActual) {
    if (referencia == null || referencia.isBlank()) {
      return ordenActual;
    }
    int indice = 0;
    boolean encontroLetra = false;
    for (int i = 0; i < referencia.length(); i++) {
      char c = referencia.charAt(i);
      if (Character.isLetter(c)) {
        encontroLetra = true;
        indice = indice * 26 + (Character.toUpperCase(c) - 'A' + 1);
      } else {
        break;
      }
    }
    if (!encontroLetra) {
      return ordenActual;
    }
    return Math.max(0, indice - 1);
  }

  private static String[] expandirFila(Map<Integer, String> fila, int maxColumnas) {
    int max = maxColumnas;
    for (Integer idx : fila.keySet()) {
      if (idx != null && idx + 1 > max) {
        max = idx + 1;
      }
    }
    String[] resultado = new String[max];
    for (int i = 0; i < max; i++) {
      String v = fila.get(i);
      resultado[i] = v == null ? "" : v;
    }
    return resultado;
  }

  private static String[] normalizarFila(String[] fila, int maxColumnas) {
    if (fila.length == maxColumnas) {
      return fila;
    }
    String[] nueva = new String[maxColumnas];
    for (int i = 0; i < maxColumnas; i++) {
      nueva[i] = i < fila.length && fila[i] != null ? fila[i] : "";
    }
    return nueva;
  }

  private static boolean filaVacia(String[] fila) {
    for (String v : fila) {
      if (v != null && !v.trim().isEmpty()) {
        return false;
      }
    }
    return true;
  }

  private static int parseEntero(String valor, int defecto) {
    if (valor == null || valor.isBlank()) {
      return defecto;
    }
    try {
      return Integer.parseInt(valor.trim());
    } catch (NumberFormatException e) {
      return defecto;
    }
  }

  private static Integer parseEnteroObjeto(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    try {
      // algunos excels guardan "1.0"
      String v = valor.trim();
      if (v.indexOf('.') >= 0) {
        double d = Double.parseDouble(v);
        return (int) Math.round(d);
      }
      return Integer.parseInt(v);
    } catch (NumberFormatException e) {
      return null;
    }
  }

  private static String atributo(XMLStreamReader reader, String nombreLocal) {
    // Busca atributo con namespace (r:id) por localName
    for (int i = 0; i < reader.getAttributeCount(); i++) {
      String local = reader.getAttributeLocalName(i);
      String nombre = reader.getAttributeName(i).getLocalPart();
      if (nombreLocal.equals(local) || nombreLocal.equals(nombre)) {
        // preferir el que sea de relaciones (r:id) pero devolver cualquiera que coincida
        String ns = reader.getAttributeNamespace(i);
        if (ns != null && ns.contains("relationships")) {
          return reader.getAttributeValue(i);
        }
      }
    }
    return null;
  }

  private static String atributoPorLocal(XMLStreamReader reader, String nombreLocal) {
    for (int i = 0; i < reader.getAttributeCount(); i++) {
      if (nombreLocal.equals(reader.getAttributeLocalName(i))) {
        return reader.getAttributeValue(i);
      }
    }
    return null;
  }

  private static XMLInputFactory crearFactory() {
    XMLInputFactory factory = XMLInputFactory.newFactory();
    // Seguridad básica / evitar DTD externo
    try {
      factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, Boolean.FALSE);
    } catch (Exception ignored) {
    }
    try {
      factory.setProperty(XMLInputFactory.SUPPORT_DTD, Boolean.FALSE);
    } catch (Exception ignored) {
    }
    return factory;
  }
}
