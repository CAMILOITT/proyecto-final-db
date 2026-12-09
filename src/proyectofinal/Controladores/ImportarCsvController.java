package proyectofinal.Controladores;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import proyectofinal.Models.ImportacionFila;
import proyectofinal.Models.ImportacionFila.Estado;
import proyectofinal.Models.ImportacionTabla;
import proyectofinal.Models.ImportacionTabla.Columna;
import proyectofinal.Models.ImportacionTabla.TipoColumna;
import proyectofinal.Repositories.ImportarCsvRepository;
import proyectofinal.Utils.GeneradorIds;
import proyectofinal.Utils.LectorCsv;
import proyectofinal.Utils.LectorExcel;
import proyectofinal.Utils.Validaciones;

public class ImportarCsvController {

  private static final Map<String, Integer> LONGITUDES_MAX = crearLongitudesMax();

  private final ImportarCsvRepository repository;

  public ImportarCsvController() {
    this(new ImportarCsvRepository());
  }

  public ImportarCsvController(ImportarCsvRepository repository) {
    this.repository = repository;
  }

  public List<ImportacionTabla> tablasSoportadas() {
    return repository.tablasSoportadas();
  }

  public ImportacionTabla obtenerTabla(String nombreTabla) {
    return repository.obtenerTabla(nombreTabla);
  }

  public List<String[]> leerArchivo(File archivo, char separadorCsv) throws IOException {
    if (archivo == null) {
      throw new IOException("No se seleccionó ningún archivo.");
    }
    String nombre = archivo.getName() == null ? "" : archivo.getName().toLowerCase(Locale.ROOT);
    if (nombre.endsWith(".csv")) {
      return LectorCsv.leer(archivo, separadorCsv);
    }
    if (nombre.endsWith(".xlsx") || nombre.endsWith(".xls")) {
      return LectorExcel.leer(archivo);
    }
    throw new IOException("Formato de archivo no soportado. Use .csv o .xlsx.");
  }

  public List<ImportacionFila> prepararFilas(ImportacionTabla tabla, List<String[]> datos,
      boolean primeraFilaEncabezados) {
    if (tabla == null) {
      throw new IllegalArgumentException("La tabla es obligatoria.");
    }
    List<ImportacionFila> resultado = new ArrayList<>();
    if (datos == null || datos.isEmpty()) {
      return resultado;
    }

    Map<Integer, Columna> mapaColumnas = new HashMap<>();
    int inicio = 0;

    if (primeraFilaEncabezados) {
      String[] encabezados = datos.get(0);
      mapaColumnas = mapearEncabezados(tabla, encabezados);
      inicio = 1;
    } else {
      List<Columna> columnas = tabla.getColumnas();
      for (int i = 0; i < columnas.size(); i++) {
        mapaColumnas.put(i, columnas.get(i));
      }
    }

    int numeroFila = 1;
    for (int i = inicio; i < datos.size(); i++) {
      String[] filaDatos = datos.get(i);
      if (filaVacia(filaDatos)) {
        continue;
      }
      Map<String, String> originales = new LinkedHashMap<>();
      for (Columna col : tabla.getColumnas()) {
        originales.put(col.getNombre(), "");
      }
      for (Map.Entry<Integer, Columna> entry : mapaColumnas.entrySet()) {
        int indice = entry.getKey();
        Columna col = entry.getValue();
        String valor = "";
        if (filaDatos != null && indice >= 0 && indice < filaDatos.length && filaDatos[indice] != null) {
          valor = filaDatos[indice];
        }
        originales.put(col.getNombre(), valor);
      }

      ImportacionFila fila = new ImportacionFila();
      fila.setNumeroFila(numeroFila++);
      fila.setValoresOriginales(originales);
      fila.setValoresFinales(new LinkedHashMap<String, String>());
      fila.setEstado(Estado.PENDIENTE);
      fila.setMensaje("");
      resultado.add(fila);
    }

    return resultado;
  }

  public void validar(ImportacionTabla tabla, List<ImportacionFila> filas) throws SQLException {
    if (tabla == null) {
      throw new IllegalArgumentException("La tabla es obligatoria.");
    }
    if (filas == null) {
      return;
    }

    Set<String> idsExistentesBd = repository.idsExistentes(tabla.getNombreTabla());
    String maxId = repository.obtenerMaxId(tabla.getNombreTabla());
    String ultimoIdGenerado = maxId;

    // Conteo de IDs explícitos para detectar duplicados dentro del archivo.
    Map<String, Integer> conteoIdsExplicitos = new HashMap<>();
    for (ImportacionFila fila : filas) {
      if (fila == null) {
        continue;
      }
      String idNormalizado = normalizarId(obtenerValorOriginal(fila, tabla.getColumnaId()));
      if (!idNormalizado.isEmpty()) {
        conteoIdsExplicitos.put(idNormalizado, conteoIdsExplicitos.getOrDefault(idNormalizado, 0) + 1);
      }
    }

    Set<String> idsUsadosLote = new HashSet<>();
    // Reservar IDs explícitos para que la autogeneración no los use.
    Set<String> reservados = new HashSet<>(idsExistentesBd);
    reservados.addAll(conteoIdsExplicitos.keySet());

    for (ImportacionFila fila : filas) {
      if (fila == null) {
        continue;
      }

      List<String> errores = new ArrayList<>();
      Map<String, String> finales = new LinkedHashMap<>();

      // 1) Normalizar y validar columnas (excepto ID, que se resuelve después)
      for (Columna col : tabla.getColumnas()) {
        String original = obtenerValorOriginal(fila, col.getNombre());
        if (col.isId()) {
          continue;
        }
        String normalizado = normalizarValor(col, original);
        String error = validarValor(col, normalizado);
        if (error != null) {
          errores.add(error);
        } else if (col.getTablaFk() != null && !normalizado.isEmpty()) {
          boolean existe = repository.existeFk(col.getTablaFk(), normalizado);
          if (!existe) {
            errores.add(col.getEtiqueta() + ": el valor '" + normalizado + "' no existe en " + col.getTablaFk() + ".");
          }
        }
        finales.put(col.getNombre(), normalizado);
      }

      // 2) Resolver ID (mixto)
      String idOriginal = normalizarId(obtenerValorOriginal(fila, tabla.getColumnaId()));
      String idFinal = "";
      boolean conflictoId = false;

      if (idOriginal.isEmpty()) {
        // Autogenerar
        if (tabla.getDigitosId() <= 0 || tabla.getPrefijoId() == null || tabla.getPrefijoId().isBlank()) {
          // Tablas como cuentas/tipo_cuenta sin autogeneración confiable: exigir ID
          errores.add("El ID es obligatorio para la tabla " + tabla.getNombreVisible() + "; no se puede autogenerar.");
        } else {
          String candidato = generarSiguienteId(tabla, ultimoIdGenerado, reservados, idsUsadosLote);
          ultimoIdGenerado = candidato;
          idFinal = candidato;
          reservados.add(candidato);
        }
      } else {
        // ID provisto
        String errorId = validarFormatoId(tabla, idOriginal);
        if (errorId != null) {
          errores.add(errorId);
        }
        idFinal = idOriginal;

        // Conflicto por existencia en BD
        if (errorId == null && idsExistentesBd.contains(idOriginal)) {
          conflictoId = true;
        }
        // Conflicto por duplicado en el archivo
        if (errorId == null && conteoIdsExplicitos.getOrDefault(idOriginal, 0) > 1) {
          conflictoId = true;
        }
        // Conflicto por ya usado en este lote
        if (errorId == null && idsUsadosLote.contains(idOriginal)) {
          conflictoId = true;
        }
      }

      if (!idFinal.isEmpty()) {
        idsUsadosLote.add(idFinal);
      }

      finales.put(tabla.getColumnaId(), idFinal);
      fila.setIdFinal(idFinal);
      fila.setValoresFinales(finales);

      if (!errores.isEmpty()) {
        fila.setEstado(Estado.ERROR);
        fila.setMensaje(unirMensajes(errores));
      } else if (conflictoId) {
        fila.setEstado(Estado.CONFLICTO_ID);
        fila.setMensaje("El ID '" + idFinal + "' ya existe en la base de datos o está repetido en el archivo. Resuélvalo antes de importar.");
      } else {
        fila.setEstado(Estado.VALIDA);
        fila.setMensaje("Listo para importar.");
      }
    }
  }

  public void regenerarId(ImportacionTabla tabla, ImportacionFila fila, List<ImportacionFila> filas)
      throws SQLException {
    if (tabla == null || fila == null) {
      throw new IllegalArgumentException("La tabla y la fila son obligatorias.");
    }
    if (tabla.getDigitosId() <= 0 || tabla.getPrefijoId() == null || tabla.getPrefijoId().isBlank()) {
      throw new SQLException("La tabla " + tabla.getNombreVisible() + " no admite autogeneración de ID. Ingrese un ID manual.");
    }

    Set<String> idsOcupados = obtenerIdsOcupados(tabla, filas, fila);
    String maxId = repository.obtenerMaxId(tabla.getNombreTabla());
    String ultimo = maxId;

    // Considerar también IDs del lote para no retroceder.
    if (filas != null) {
      for (ImportacionFila otra : filas) {
        if (otra == null || otra == fila) {
          continue;
        }
        String id = otra.getIdFinal();
        if (id == null || id.isBlank()) {
          id = normalizarId(obtenerValorOriginal(otra, tabla.getColumnaId()));
        }
        if (esIdDelPrefijo(tabla, id) && esMayorId(tabla, id, ultimo)) {
          ultimo = id;
        }
      }
    }

    String candidato = generarSiguienteId(tabla, ultimo, idsOcupados, new HashSet<String>());
    aplicarIdAFila(tabla, fila, candidato);
  }

  public String validarIdManual(ImportacionTabla tabla, ImportacionFila fila, String nuevoId,
      List<ImportacionFila> filas) throws SQLException {
    if (tabla == null || fila == null) {
      return "La tabla y la fila son obligatorias.";
    }
    String idNormalizado = normalizarId(nuevoId);
    if (idNormalizado.isEmpty()) {
      return "El ID es obligatorio.";
    }

    String errorFormato = validarFormatoId(tabla, idNormalizado);
    if (errorFormato != null) {
      return errorFormato;
    }

    Set<String> idsOcupados = obtenerIdsOcupados(tabla, filas, fila);
    if (idsOcupados.contains(idNormalizado)) {
      return "El ID '" + idNormalizado + "' ya existe en la base de datos o está repetido en el archivo.";
    }

    // También verificar contra BD por si idsOcupados se construyó sin BD (no es el caso, pero seguro)
    if (repository.existeId(tabla.getNombreTabla(), idNormalizado)) {
      // existeId ya está cubierto por idsOcupados, pero lo dejamos como resguardo
      return "El ID '" + idNormalizado + "' ya existe en la base de datos.";
    }

    aplicarIdAFila(tabla, fila, idNormalizado);
    return null;
  }

  public void importar(ImportacionTabla tabla, List<ImportacionFila> filas) throws SQLException {
    if (tabla == null) {
      throw new IllegalArgumentException("La tabla es obligatoria.");
    }
    if (filas == null || filas.isEmpty()) {
      throw new IllegalArgumentException("No hay filas para importar.");
    }

    List<Map<String, String>> lote = new ArrayList<>();
    for (ImportacionFila fila : filas) {
      if (fila == null) {
        continue;
      }
      if (fila.getEstado() == Estado.ERROR) {
        throw new SQLException("No se puede importar: hay filas con errores. Corrija los errores antes de continuar.");
      }
      if (fila.getEstado() == Estado.CONFLICTO_ID) {
        throw new SQLException("No se puede importar: hay conflictos de ID pendientes. Resuélvalos antes de continuar.");
      }
      if (fila.getEstado() != Estado.VALIDA) {
        throw new SQLException("No se puede importar: hay filas sin validar. Valide la vista previa antes de continuar.");
      }
      Map<String, String> valores = new LinkedHashMap<>();
      if (fila.getValoresFinales() != null) {
        valores.putAll(fila.getValoresFinales());
      }
      // asegurar idFinal
      if (fila.getIdFinal() != null && !fila.getIdFinal().isBlank()) {
        valores.put(tabla.getColumnaId(), fila.getIdFinal());
      }
      lote.add(valores);
    }

    if (lote.isEmpty()) {
      throw new IllegalArgumentException("No hay filas válidas para importar.");
    }

    repository.insertarLote(tabla.getNombreTabla(), lote);

    for (ImportacionFila fila : filas) {
      if (fila != null && fila.getEstado() == Estado.VALIDA) {
        fila.setEstado(Estado.IMPORTADA);
        fila.setMensaje("Importada correctamente.");
      }
    }
  }

  // ----------------- Helpers de mapeo -----------------

  private Map<Integer, Columna> mapearEncabezados(ImportacionTabla tabla, String[] encabezados) {
    Map<Integer, Columna> mapa = new HashMap<>();
    if (encabezados == null) {
      return mapa;
    }
    Map<String, Columna> porNombre = new HashMap<>();
    for (Columna col : tabla.getColumnas()) {
      porNombre.put(normalizarClave(col.getNombre()), col);
      porNombre.put(normalizarClave(col.getEtiqueta()), col);
    }
    for (int i = 0; i < encabezados.length; i++) {
      String encabezado = encabezados[i];
      if (encabezado == null) {
        continue;
      }
      String clave = normalizarClave(encabezado);
      if (clave.isEmpty()) {
        continue;
      }
      Columna col = porNombre.get(clave);
      if (col != null && !mapa.containsValue(col)) {
        mapa.put(i, col);
      }
    }
    return mapa;
  }

  private String normalizarClave(String valor) {
    if (valor == null) {
      return "";
    }
    String s = valor.trim().toLowerCase(Locale.ROOT);
    // quitar acentos
    s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    // quitar caracteres no alfanuméricos excepto _
    s = s.replaceAll("[^a-z0-9_]", "");
    return s;
  }

  private boolean filaVacia(String[] filaDatos) {
    if (filaDatos == null) {
      return true;
    }
    for (String v : filaDatos) {
      if (v != null && !v.trim().isEmpty()) {
        return true;
      }
    }
    return true;
  }

  private String obtenerValorOriginal(ImportacionFila fila, String columna) {
    if (fila == null || fila.getValoresOriginales() == null || columna == null) {
      return "";
    }
    String valor = fila.getValoresOriginales().get(columna);
    return valor == null ? "" : valor;
  }

  // ----------------- Normalización y validación -----------------

  private String normalizarValor(Columna col, String original) {
    String v = original == null ? "" : original.trim();
    if (v.isEmpty()) {
      if (col.getTipo() == TipoColumna.ESTADO_ACT_INA) {
        return "ACT";
      }
      if (col.getTipo() == TipoColumna.BOOLEAN) {
        // dejar vacío para que aplique default en repositorio/validación; pero mejor normalizar a vacío
        return "";
      }
      return "";
    }

    switch (col.getTipo()) {
      case ESTADO_ACT_INA:
        return v.toUpperCase(Locale.ROOT);
      case BOOLEAN:
        return normalizarBoolean(v);
      case DECIMAL:
        return v.replace(',', '.').trim();
      case INT:
        return v.trim();
      case EMAIL:
        return v.trim();
      case RUC:
        return v.trim();
      case TELEFONO:
        return v.trim();
      case FECHA:
        return v.trim();
      case STRING:
      default:
        // IDs y códigos en mayúsculas cuando son cortos/tipo código
        if (esCodigo(col)) {
          return v.toUpperCase(Locale.ROOT);
        }
        return v;
    }
  }

  private boolean esCodigo(Columna col) {
    if (col == null) {
      return false;
    }
    if (col.isId()) {
      return true;
    }
    String n = col.getNombre();
    return "cue_tipo".equals(n) || "id_cuenta_padre".equals(n) || "pro_um_compra".equals(n)
        || "pro_um_venta".equals(n) || "id_ciudad".equals(n);
  }

  private String normalizarBoolean(String valor) {
    String n = valor.trim().toLowerCase(Locale.ROOT);
    if ("true".equals(n) || "1".equals(n) || "si".equals(n) || "sí".equals(n) || "s".equals(n) || "t".equals(n)) {
      return "true";
    }
    if ("false".equals(n) || "0".equals(n) || "no".equals(n) || "n".equals(n) || "f".equals(n)) {
      return "false";
    }
    return valor.trim();
  }

  private String validarValor(Columna col, String valor) {
    String etiqueta = col.getEtiqueta();

    if (col.isRequerida()) {
      String err = Validaciones.requerido(valor, etiqueta);
      if (err != null) {
        return err;
      }
    }

    if (valor == null || valor.isEmpty()) {
      return null;
    }

    Integer max = LONGITUDES_MAX.get(col.getNombre());
    if (max != null) {
      String errMax = Validaciones.maximo(valor, max, etiqueta);
      if (errMax != null) {
        return errMax;
      }
    }

    switch (col.getTipo()) {
      case INT:
        return validarEntero(valor, etiqueta);
      case DECIMAL:
        return validarDecimal(valor, etiqueta);
      case BOOLEAN:
        return validarBoolean(valor, etiqueta);
      case EMAIL:
        return Validaciones.email(valor, etiqueta);
      case RUC:
        return Validaciones.cedulaRuc(valor, etiqueta);
      case TELEFONO:
        return Validaciones.telefono(valor, etiqueta);
      case ESTADO_ACT_INA:
        if (!"ACT".equals(valor) && !"INA".equals(valor)) {
          return "El campo " + etiqueta + " debe ser ACT o INA.";
        }
        return null;
      case FECHA:
        return Validaciones.fecha(valor, etiqueta);
      case STRING:
      default:
        return null;
    }
  }

  private String validarEntero(String valor, String etiqueta) {
    String v = valor == null ? "" : valor.trim();
    if (v.isEmpty()) {
      return null;
    }
    try {
      Integer.parseInt(v);
      return null;
    } catch (NumberFormatException e) {
      return "El campo " + etiqueta + " debe ser un número entero.";
    }
  }

  private String validarDecimal(String valor, String etiqueta) {
    String v = valor == null ? "" : valor.trim().replace(',', '.');
    if (v.isEmpty()) {
      return null;
    }
    try {
      BigDecimal n = new BigDecimal(v);
      if (n.compareTo(BigDecimal.ZERO) < 0) {
        return "El campo " + etiqueta + " no puede ser negativo.";
      }
      return null;
    } catch (NumberFormatException e) {
      return "El campo " + etiqueta + " debe ser un número decimal válido.";
    }
  }

  private String validarBoolean(String valor, String etiqueta) {
    String v = valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    if (v.isEmpty()) {
      return null;
    }
    if ("true".equals(v) || "false".equals(v) || "1".equals(v) || "0".equals(v)
        || "si".equals(v) || "sí".equals(v) || "no".equals(v) || "s".equals(v) || "n".equals(v)) {
      return null;
    }
    return "El campo " + etiqueta + " debe ser Sí/No (o true/false, 1/0).";
  }

  private String validarFormatoId(ImportacionTabla tabla, String id) {
    if (id == null || id.isBlank()) {
      return "El ID es obligatorio.";
    }
    Integer max = LONGITUDES_MAX.get(tabla.getColumnaId());
    if (max != null && id.length() > max) {
      return "El ID no puede superar " + max + " caracteres.";
    }
    // longitud general de ids varchar(10) por defecto
    if (max == null && id.length() > 10) {
      return "El ID no puede superar 10 caracteres.";
    }

    if (tabla.getDigitosId() > 0 && tabla.getPrefijoId() != null && !tabla.getPrefijoId().isBlank()) {
      String prefijo = tabla.getPrefijoId().toUpperCase(Locale.ROOT);
      if (!id.toUpperCase(Locale.ROOT).startsWith(prefijo)) {
        return "El ID debe comenzar con el prefijo '" + prefijo + "'.";
      }
      String numero = id.substring(prefijo.length());
      if (numero.length() != tabla.getDigitosId()) {
        return "El ID debe tener el formato " + prefijo + " seguido de " + tabla.getDigitosId() + " dígitos.";
      }
      if (!numero.matches("\\d+")) {
        return "La parte numérica del ID debe contener solo dígitos.";
      }
    }
    return null;
  }

  private String normalizarId(String valor) {
    if (valor == null) {
      return "";
    }
    String v = valor.trim();
    if (v.isEmpty()) {
      return "";
    }
    return v.toUpperCase(Locale.ROOT);
  }

  // ----------------- IDs / autogeneración -----------------

  private String generarSiguienteId(ImportacionTabla tabla, String ultimoIdGenerado,
      Set<String> reservados, Set<String> idsUsadosLote) {
    String prefijo = tabla.getPrefijoId();
    int digitos = tabla.getDigitosId();
    String base = ultimoIdGenerado;

    // Si no hay base válida, construir ID base "PREFIJO000..0" para que siguienteDesdeMaximo sume 1
    if (base == null || base.isBlank() || !esIdDelPrefijo(tabla, base)) {
      String formato = "%0" + digitos + "d";
      base = prefijo.toUpperCase(Locale.ROOT) + String.format(Locale.ROOT, formato, 0);
    }

    String candidato = base;
    // Generar hasta encontrar uno libre. Usamos GeneradorIds cuando el formato es compatible.
    for (int i = 0; i < 100000; i++) {
      candidato = siguienteIdSeguro(candidato, prefijo, digitos);
      if (!reservados.contains(candidato) && !idsUsadosLote.contains(candidato)) {
        return candidato;
      }
      // seguir avanzando
      base = candidato;
    }
    // Fallback improbable: usar timestamp-like número
    long n = extraerConsecutivo(base, prefijo, digitos) + 1;
    return formatearId(prefijo, digitos, n);
  }

  private String siguienteIdSeguro(String maximo, String prefijo, int digitos) {
    try {
      if (maximo != null && maximo.startsWith(prefijo)) {
        return GeneradorIds.siguienteDesdeMaximo(maximo, prefijo, digitos);
      }
    } catch (Exception ignored) {
      // fallback manual
    }
    long siguiente = extraerConsecutivo(maximo, prefijo, digitos) + 1;
    return formatearId(prefijo, digitos, siguiente);
  }

  private boolean esIdDelPrefijo(ImportacionTabla tabla, String id) {
    if (id == null || id.isBlank()) {
      return false;
    }
    if (tabla.getDigitosId() <= 0 || tabla.getPrefijoId() == null || tabla.getPrefijoId().isBlank()) {
      return false;
    }
    String prefijo = tabla.getPrefijoId().toUpperCase(Locale.ROOT);
    String limpio = id.trim().toUpperCase(Locale.ROOT);
    if (!limpio.startsWith(prefijo)) {
      return false;
    }
    String numero = limpio.substring(prefijo.length());
    return numero.length() == tabla.getDigitosId() && numero.matches("\\d+");
  }

  private boolean esMayorId(ImportacionTabla tabla, String a, String b) {
    if (!esIdDelPrefijo(tabla, a)) {
      return false;
    }
    if (!esIdDelPrefijo(tabla, b)) {
      return true;
    }
    long na = extraerConsecutivo(a, tabla.getPrefijoId(), tabla.getDigitosId());
    long nb = extraerConsecutivo(b, tabla.getPrefijoId(), tabla.getDigitosId());
    return na > nb;
  }

  private long extraerConsecutivo(String id, String prefijo, int digitos) {
    if (digitos <= 0 || prefijo == null || prefijo.isBlank()) {
      return 0;
    }
    if (id == null || id.isBlank()) {
      return 0;
    }
    String limpio = id.trim();
    String prefijoUpper = prefijo.toUpperCase(Locale.ROOT);
    if (!limpio.toUpperCase(Locale.ROOT).startsWith(prefijoUpper)) {
      return 0;
    }
    String numero = limpio.substring(prefijo.length());
    if (!numero.matches("\\d+")) {
      return 0;
    }
    try {
      return Long.parseLong(numero);
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  private String formatearId(String prefijo, int digitos, long consecutivo) {
    String formato = "%0" + digitos + "d";
    return prefijo.toUpperCase(Locale.ROOT) + String.format(Locale.ROOT, formato, consecutivo);
  }

  private Set<String> obtenerIdsOcupados(ImportacionTabla tabla, List<ImportacionFila> filas, ImportacionFila filaActual)
      throws SQLException {
    Set<String> ocupados = new HashSet<>(repository.idsExistentes(tabla.getNombreTabla()));
    if (filas != null) {
      for (ImportacionFila otra : filas) {
        if (otra == null || otra == filaActual) {
          continue;
        }
        String id = otra.getIdFinal();
        if (id == null || id.isBlank()) {
          id = normalizarId(obtenerValorOriginal(otra, tabla.getColumnaId()));
        } else {
          id = normalizarId(id);
        }
        if (!id.isEmpty()) {
          ocupados.add(id);
        }
      }
    }
    return ocupados;
  }

  private void aplicarIdAFila(ImportacionTabla tabla, ImportacionFila fila, String idFinal) {
    fila.setIdFinal(idFinal);
    Map<String, String> finales = fila.getValoresFinales();
    if (finales == null) {
      finales = new LinkedHashMap<>();
      // copiar originales normalizados básicos si no existen
      for (Columna col : tabla.getColumnas()) {
        if (col.isId()) continue;
        finales.put(col.getNombre(), normalizarValor(col, obtenerValorOriginal(fila, col.getNombre())));
      }
      fila.setValoresFinales(finales);
    }
    finales.put(tabla.getColumnaId(), idFinal);

    // Recalcular estado: si solo era conflicto, pasar a VALIDA; si hay otros errores, mantener ERROR.
    if (fila.getEstado() == Estado.CONFLICTO_ID) {
      // Verificar si hay errores de validación en otras columnas
      String errorOtro = validarColumnasNoId(tabla, fila);
      if (errorOtro == null) {
        fila.setEstado(Estado.VALIDA);
        fila.setMensaje("Listo para importar.");
      } else {
        fila.setEstado(Estado.ERROR);
        fila.setMensaje(errorOtro);
      }
    } else if (fila.getEstado() == null || fila.getEstado() == Estado.PENDIENTE) {
      String errorOtro = validarColumnasNoId(tabla, fila);
      if (errorOtro == null) {
        fila.setEstado(Estado.VALIDA);
        fila.setMensaje("Listo para importar.");
      } else {
        fila.setEstado(Estado.ERROR);
        fila.setMensaje(errorOtro);
      }
    } else if (fila.getEstado() == Estado.ERROR) {
      // intentar revalidar completo
      String errorOtro = validarColumnasNoId(tabla, fila);
      String errorId = validarFormatoId(tabla, idFinal);
      if (errorOtro == null && errorId == null) {
        fila.setEstado(Estado.VALIDA);
        fila.setMensaje("Listo para importar.");
      } else {
        fila.setMensaje(unirMensajes(listaNoNulos(errorId, errorOtro)));
      }
    }
  }

  private String validarColumnasNoId(ImportacionTabla tabla, ImportacionFila fila) {
    List<String> errores = new ArrayList<>();
    for (Columna col : tabla.getColumnas()) {
      if (col.isId()) {
        continue;
      }
      String valor = fila.getValoresFinales() != null ? fila.getValoresFinales().get(col.getNombre()) : null;
      if (valor == null) {
        valor = normalizarValor(col, obtenerValorOriginal(fila, col.getNombre()));
      }
      String err = validarValor(col, valor);
      if (err != null) {
        errores.add(err);
      }
    }
    if (errores.isEmpty()) {
      return null;
    }
    return unirMensajes(errores);
  }

  private List<String> listaNoNulos(String... valores) {
    List<String> lista = new ArrayList<>();
    if (valores == null) return lista;
    for (String v : valores) {
      if (v != null && !v.isBlank()) {
        lista.add(v);
      }
    }
    return lista;
  }

  private String unirMensajes(List<String> errores) {
    if (errores == null || errores.isEmpty()) {
      return "";
    }
    StringBuilder sb = new StringBuilder();
    for (String e : errores) {
      if (e == null || e.isBlank()) continue;
      if (sb.length() > 0) {
        sb.append(" | ");
      }
      sb.append(e);
    }
    return sb.toString();
  }

  // ----------------- Longitudes conocidas -----------------

  private static Map<String, Integer> crearLongitudesMax() {
    Map<String, Integer> m = new HashMap<>();
    // IDs
    m.put("id_ciudad", 5);
    m.put("id_unidad_medida", 5);
    m.put("id_tipo_cta", 3);
    m.put("id_cuenta", 20);
    m.put("id_cuenta_padre", 20);
    m.put("id_departamento", 10);
    m.put("id_rol", 10);
    m.put("id_banco", 10);
    m.put("id_forma_pago", 10);
    m.put("id_bodega", 10);
    m.put("id_cliente", 10);
    m.put("id_proveedor", 10);
    m.put("id_producto", 10);
    // nombres/descripciones
    m.put("ciu_descripcion", 60);
    m.put("um_descripcion", 60);
    m.put("dep_nombre", 60);
    m.put("dep_descripcion", 100);
    m.put("rol_descripcion", 60);
    m.put("tip_descripcion", 60);
    m.put("cue_descripcion", 100);
    m.put("ban_nombre", 60);
    m.put("fpa_descripcion", 60);
    m.put("bod_nombre", 60);
    m.put("bod_direccion", 100);
    m.put("cli_nombre", 60);
    m.put("cli_direccion", 100);
    m.put("prv_nombre", 60);
    m.put("prv_direccion", 100);
    m.put("pro_nombre", 60);
    m.put("pro_descripcion", 60);
    // contacto
    m.put("dep_telefono", 15);
    m.put("dep_mail", 80);
    m.put("cli_telefono", 15);
    m.put("cli_celular", 15);
    m.put("cli_mail", 80);
    m.put("prv_telefono", 15);
    m.put("prv_celular", 15);
    m.put("prv_mail", 80);
    // documento
    m.put("cli_ruc_ced", 13);
    m.put("prv_ruc_ced", 13);
    // otros
    m.put("cue_tipo", 3);
    m.put("pro_um_compra", 5);
    m.put("pro_um_venta", 5);
    m.put("estado_dep", 3);
    m.put("estado_rol", 3);
    m.put("estado_cue", 3);
    m.put("estado_ban", 3);
    m.put("estado_fpa", 3);
    m.put("estado_bod", 3);
    m.put("estado_cli", 3);
    m.put("estado_prv", 3);
    m.put("estado_prod", 3);
    return m;
  }
}
