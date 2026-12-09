package proyectofinal.Repositories;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import proyectofinal.Models.ImportacionTabla;
import proyectofinal.Models.ImportacionTabla.Columna;
import proyectofinal.Models.ImportacionTabla.TipoColumna;
import proyectofinal.config.Conexion;

public class ImportarCsvRepository {

  private static final String T_CIUDADES = "ciudades";
  private static final String T_UNIDADES = "unidades_medidas";
  private static final String T_DEPARTAMENTOS = "departamentos";
  private static final String T_ROLES = "roles";
  private static final String T_TIPO_CUENTA = "tipo_cuenta";
  private static final String T_CUENTAS = "cuentas";
  private static final String T_BANCOS = "bancos";
  private static final String T_FORMAS_PAGO = "formas_pago";
  private static final String T_BODEGAS = "bodegas";
  private static final String T_CLIENTES = "clientes";
  private static final String T_PROVEEDORES = "proveedores";
  private static final String T_PRODUCTOS = "productos";

  private static final Set<String> TABLAS_SOPORTADAS = new HashSet<>(Arrays.asList(
      T_CIUDADES, T_UNIDADES, T_DEPARTAMENTOS, T_ROLES, T_TIPO_CUENTA, T_CUENTAS,
      T_BANCOS, T_FORMAS_PAGO, T_BODEGAS, T_CLIENTES, T_PROVEEDORES, T_PRODUCTOS));

  private static final Set<String> TABLAS_FK_PERMITIDAS = new HashSet<>(Arrays.asList(
      T_CIUDADES, T_UNIDADES, T_TIPO_CUENTA, T_CUENTAS));

  private static final Map<String, ImportacionTabla> TABLAS;

  static {
    Map<String, ImportacionTabla> m = new LinkedHashMap<>();
    m.put(T_CIUDADES, new ImportacionTabla(T_CIUDADES, "Ciudades", "id_ciudad", "CIU", 2, Arrays.asList(
        new Columna("id_ciudad", "ID ciudad", true, TipoColumna.STRING, true),
        new Columna("ciu_descripcion", "Descripción", true, TipoColumna.STRING, false))));

    m.put(T_UNIDADES, new ImportacionTabla(T_UNIDADES, "Unidades de medida", "id_unidad_medida", "UM", 3, Arrays.asList(
        new Columna("id_unidad_medida", "ID unidad", true, TipoColumna.STRING, true),
        new Columna("um_descripcion", "Descripción", true, TipoColumna.STRING, false))));

    m.put(T_DEPARTAMENTOS, new ImportacionTabla(T_DEPARTAMENTOS, "Departamentos", "id_departamento", "DEP", 3, Arrays.asList(
        new Columna("id_departamento", "ID departamento", true, TipoColumna.STRING, true),
        new Columna("dep_nombre", "Nombre", true, TipoColumna.STRING, false),
        new Columna("dep_telefono", "Teléfono", false, TipoColumna.TELEFONO, false),
        new Columna("dep_mail", "Correo", false, TipoColumna.EMAIL, false),
        new Columna("dep_descripcion", "Descripción", false, TipoColumna.STRING, false),
        new Columna("estado_dep", "Estado", false, TipoColumna.ESTADO_ACT_INA, false))));

    m.put(T_ROLES, new ImportacionTabla(T_ROLES, "Roles", "id_rol", "ROL", 3, Arrays.asList(
        new Columna("id_rol", "ID rol", true, TipoColumna.STRING, true),
        new Columna("rol_descripcion", "Descripción", true, TipoColumna.STRING, false),
        new Columna("estado_rol", "Estado", false, TipoColumna.ESTADO_ACT_INA, false))));

    m.put(T_TIPO_CUENTA, new ImportacionTabla(T_TIPO_CUENTA, "Tipos de cuenta", "id_tipo_cta", "TC", 1, Arrays.asList(
        new Columna("id_tipo_cta", "ID tipo", true, TipoColumna.STRING, true),
        new Columna("tip_descripcion", "Descripción", true, TipoColumna.STRING, false))));

    m.put(T_CUENTAS, new ImportacionTabla(T_CUENTAS, "Cuentas", "id_cuenta", "", 0, Arrays.asList(
        new Columna("id_cuenta", "ID cuenta", true, TipoColumna.STRING, true),
        new Columna("id_cuenta_padre", "ID cuenta padre", false, TipoColumna.STRING, false, T_CUENTAS),
        new Columna("cue_tipo", "Tipo cuenta", true, TipoColumna.STRING, false, T_TIPO_CUENTA),
        new Columna("cue_nivel", "Nivel", true, TipoColumna.INT, false),
        new Columna("cue_descripcion", "Descripción", true, TipoColumna.STRING, false),
        new Columna("estado_cue", "Estado", false, TipoColumna.ESTADO_ACT_INA, false))));

    m.put(T_BANCOS, new ImportacionTabla(T_BANCOS, "Bancos", "id_banco", "BAN", 3, Arrays.asList(
        new Columna("id_banco", "ID banco", true, TipoColumna.STRING, true),
        new Columna("ban_nombre", "Nombre", true, TipoColumna.STRING, false),
        new Columna("estado_ban", "Estado", false, TipoColumna.ESTADO_ACT_INA, false))));

    m.put(T_FORMAS_PAGO, new ImportacionTabla(T_FORMAS_PAGO, "Formas de pago", "id_forma_pago", "FP", 3, Arrays.asList(
        new Columna("id_forma_pago", "ID forma pago", true, TipoColumna.STRING, true),
        new Columna("fpa_descripcion", "Descripción", true, TipoColumna.STRING, false),
        new Columna("estado_fpa", "Estado", false, TipoColumna.ESTADO_ACT_INA, false))));

    m.put(T_BODEGAS, new ImportacionTabla(T_BODEGAS, "Bodegas", "id_bodega", "BOD", 3, Arrays.asList(
        new Columna("id_bodega", "ID bodega", true, TipoColumna.STRING, true),
        new Columna("bod_nombre", "Nombre", true, TipoColumna.STRING, false),
        new Columna("bod_direccion", "Dirección", false, TipoColumna.STRING, false),
        new Columna("estado_bod", "Estado", false, TipoColumna.ESTADO_ACT_INA, false))));

    m.put(T_CLIENTES, new ImportacionTabla(T_CLIENTES, "Clientes", "id_cliente", "CLI", 4, Arrays.asList(
        new Columna("id_cliente", "ID cliente", true, TipoColumna.STRING, true),
        new Columna("id_ciudad", "ID ciudad", true, TipoColumna.STRING, false, T_CIUDADES),
        new Columna("cli_nombre", "Nombre", true, TipoColumna.STRING, false),
        new Columna("cli_ruc_ced", "RUC/Cédula", true, TipoColumna.RUC, false),
        new Columna("cli_telefono", "Teléfono", false, TipoColumna.TELEFONO, false),
        new Columna("cli_celular", "Celular", false, TipoColumna.TELEFONO, false),
        new Columna("cli_mail", "Correo", false, TipoColumna.EMAIL, false),
        new Columna("cli_direccion", "Dirección", false, TipoColumna.STRING, false),
        new Columna("estado_cli", "Estado", false, TipoColumna.ESTADO_ACT_INA, false))));

    m.put(T_PROVEEDORES, new ImportacionTabla(T_PROVEEDORES, "Proveedores", "id_proveedor", "PROV", 4, Arrays.asList(
        new Columna("id_proveedor", "ID proveedor", true, TipoColumna.STRING, true),
        new Columna("id_ciudad", "ID ciudad", true, TipoColumna.STRING, false, T_CIUDADES),
        new Columna("prv_nombre", "Nombre", true, TipoColumna.STRING, false),
        new Columna("prv_ruc_ced", "RUC/Cédula", true, TipoColumna.RUC, false),
        new Columna("prv_telefono", "Teléfono", false, TipoColumna.TELEFONO, false),
        new Columna("prv_celular", "Celular", false, TipoColumna.TELEFONO, false),
        new Columna("prv_mail", "Correo", false, TipoColumna.EMAIL, false),
        new Columna("prv_direccion", "Dirección", false, TipoColumna.STRING, false),
        new Columna("estado_prv", "Estado", false, TipoColumna.ESTADO_ACT_INA, false))));

    m.put(T_PRODUCTOS, new ImportacionTabla(T_PRODUCTOS, "Productos", "id_producto", "PROD", 4, Arrays.asList(
        new Columna("id_producto", "ID producto", true, TipoColumna.STRING, true),
        new Columna("pro_nombre", "Nombre", true, TipoColumna.STRING, false),
        new Columna("pro_descripcion", "Descripción", true, TipoColumna.STRING, false),
        new Columna("pro_um_compra", "UM compra", true, TipoColumna.STRING, false, T_UNIDADES),
        new Columna("pro_um_venta", "UM venta", true, TipoColumna.STRING, false, T_UNIDADES),
        new Columna("pro_valor_compra", "Valor compra", false, TipoColumna.DECIMAL, false),
        new Columna("pro_precio_venta", "Precio venta", false, TipoColumna.DECIMAL, false),
        new Columna("pro_grava_iva", "Grava IVA", false, TipoColumna.BOOLEAN, false),
        new Columna("pro_saldo_inicial", "Saldo inicial", false, TipoColumna.INT, false),
        new Columna("estado_prod", "Estado", false, TipoColumna.ESTADO_ACT_INA, false))));

    TABLAS = Collections.unmodifiableMap(m);
  }

  public List<ImportacionTabla> tablasSoportadas() {
    return new ArrayList<>(TABLAS.values());
  }

  public ImportacionTabla obtenerTabla(String nombreTabla) {
    if (nombreTabla == null) {
      return null;
    }
    return TABLAS.get(nombreTabla.trim().toLowerCase());
  }

  public boolean esTablaSoportada(String nombreTabla) {
    return nombreTabla != null && TABLAS_SOPORTADAS.contains(nombreTabla.trim().toLowerCase());
  }

  public boolean existeId(String tabla, String id) throws SQLException {
    String sql = sqlExisteId(tabla);
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  public String obtenerMaxId(String tabla) throws SQLException {
    String sql = sqlMaxId(tabla);
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      if (rs.next()) {
        String max = rs.getString(1);
        if (max != null && !max.isBlank()) {
          return max;
        }
      }
    }
    return null;
  }

  public Set<String> idsExistentes(String tabla) throws SQLException {
    String sql = sqlSelectIds(tabla);
    Set<String> ids = new HashSet<>();
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        String id = rs.getString(1);
        if (id != null) {
          ids.add(id);
        }
      }
    }
    return ids;
  }

  public boolean existeFk(String tablaFk, String id) throws SQLException {
    String sql = sqlExisteFk(tablaFk);
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    }
  }

  public void insertarLote(String tabla, List<Map<String, String>> filas) throws SQLException {
    if (filas == null || filas.isEmpty()) {
      return;
    }
    String nombre = normalizarTablaSoportada(tabla);
    String sql = sqlInsert(nombre);
    try (Connection c = Conexion.get()) {
      boolean autoCommitAnterior = c.getAutoCommit();
      c.setAutoCommit(false);
      try (PreparedStatement ps = c.prepareStatement(sql)) {
        for (Map<String, String> fila : filas) {
          bindFila(ps, nombre, fila);
          ps.addBatch();
        }
        ps.executeBatch();
        c.commit();
      } catch (SQLException e) {
        c.rollback();
        throw e;
      } finally {
        c.setAutoCommit(autoCommitAnterior);
      }
    }
  }

  private String normalizarTablaSoportada(String tabla) {
    if (tabla == null) {
      throw new IllegalArgumentException("La tabla es obligatoria");
    }
    String nombre = tabla.trim().toLowerCase();
    if (!TABLAS_SOPORTADAS.contains(nombre)) {
      throw new IllegalArgumentException("Tabla no soportada: " + tabla);
    }
    return nombre;
  }

  private String normalizarTablaFk(String tablaFk) {
    if (tablaFk == null) {
      throw new IllegalArgumentException("La tabla FK es obligatoria");
    }
    String nombre = tablaFk.trim().toLowerCase();
    if (!TABLAS_FK_PERMITIDAS.contains(nombre)) {
      throw new IllegalArgumentException("Tabla FK no soportada: " + tablaFk);
    }
    return nombre;
  }

  private String sqlExisteId(String tabla) {
    switch (normalizarTablaSoportada(tabla)) {
      case T_CIUDADES:
        return "SELECT 1 FROM ciudades WHERE id_ciudad = ?";
      case T_UNIDADES:
        return "SELECT 1 FROM unidades_medidas WHERE id_unidad_medida = ?";
      case T_DEPARTAMENTOS:
        return "SELECT 1 FROM departamentos WHERE id_departamento = ?";
      case T_ROLES:
        return "SELECT 1 FROM roles WHERE id_rol = ?";
      case T_TIPO_CUENTA:
        return "SELECT 1 FROM tipo_cuenta WHERE id_tipo_cta = ?";
      case T_CUENTAS:
        return "SELECT 1 FROM cuentas WHERE id_cuenta = ?";
      case T_BANCOS:
        return "SELECT 1 FROM bancos WHERE id_banco = ?";
      case T_FORMAS_PAGO:
        return "SELECT 1 FROM formas_pago WHERE id_forma_pago = ?";
      case T_BODEGAS:
        return "SELECT 1 FROM bodegas WHERE id_bodega = ?";
      case T_CLIENTES:
        return "SELECT 1 FROM clientes WHERE id_cliente = ?";
      case T_PROVEEDORES:
        return "SELECT 1 FROM proveedores WHERE id_proveedor = ?";
      case T_PRODUCTOS:
        return "SELECT 1 FROM productos WHERE id_producto = ?";
      default:
        throw new IllegalArgumentException("Tabla no soportada: " + tabla);
    }
  }

  private String sqlMaxId(String tabla) {
    switch (normalizarTablaSoportada(tabla)) {
      case T_CIUDADES:
        return "SELECT MAX(id_ciudad) FROM ciudades";
      case T_UNIDADES:
        return "SELECT MAX(id_unidad_medida) FROM unidades_medidas";
      case T_DEPARTAMENTOS:
        return "SELECT MAX(id_departamento) FROM departamentos";
      case T_ROLES:
        return "SELECT MAX(id_rol) FROM roles";
      case T_TIPO_CUENTA:
        return "SELECT MAX(id_tipo_cta) FROM tipo_cuenta";
      case T_CUENTAS:
        return "SELECT MAX(id_cuenta) FROM cuentas";
      case T_BANCOS:
        return "SELECT MAX(id_banco) FROM bancos";
      case T_FORMAS_PAGO:
        return "SELECT MAX(id_forma_pago) FROM formas_pago";
      case T_BODEGAS:
        return "SELECT MAX(id_bodega) FROM bodegas";
      case T_CLIENTES:
        return "SELECT MAX(id_cliente) FROM clientes";
      case T_PROVEEDORES:
        return "SELECT MAX(id_proveedor) FROM proveedores";
      case T_PRODUCTOS:
        return "SELECT MAX(id_producto) FROM productos";
      default:
        throw new IllegalArgumentException("Tabla no soportada: " + tabla);
    }
  }

  private String sqlSelectIds(String tabla) {
    switch (normalizarTablaSoportada(tabla)) {
      case T_CIUDADES:
        return "SELECT id_ciudad FROM ciudades";
      case T_UNIDADES:
        return "SELECT id_unidad_medida FROM unidades_medidas";
      case T_DEPARTAMENTOS:
        return "SELECT id_departamento FROM departamentos";
      case T_ROLES:
        return "SELECT id_rol FROM roles";
      case T_TIPO_CUENTA:
        return "SELECT id_tipo_cta FROM tipo_cuenta";
      case T_CUENTAS:
        return "SELECT id_cuenta FROM cuentas";
      case T_BANCOS:
        return "SELECT id_banco FROM bancos";
      case T_FORMAS_PAGO:
        return "SELECT id_forma_pago FROM formas_pago";
      case T_BODEGAS:
        return "SELECT id_bodega FROM bodegas";
      case T_CLIENTES:
        return "SELECT id_cliente FROM clientes";
      case T_PROVEEDORES:
        return "SELECT id_proveedor FROM proveedores";
      case T_PRODUCTOS:
        return "SELECT id_producto FROM productos";
      default:
        throw new IllegalArgumentException("Tabla no soportada: " + tabla);
    }
  }

  private String sqlExisteFk(String tablaFk) {
    switch (normalizarTablaFk(tablaFk)) {
      case T_CIUDADES:
        return "SELECT 1 FROM ciudades WHERE id_ciudad = ?";
      case T_UNIDADES:
        return "SELECT 1 FROM unidades_medidas WHERE id_unidad_medida = ?";
      case T_TIPO_CUENTA:
        return "SELECT 1 FROM tipo_cuenta WHERE id_tipo_cta = ?";
      case T_CUENTAS:
        return "SELECT 1 FROM cuentas WHERE id_cuenta = ?";
      default:
        throw new IllegalArgumentException("Tabla FK no soportada: " + tablaFk);
    }
  }

  private String sqlInsert(String tabla) {
    switch (tabla) {
      case T_CIUDADES:
        return "INSERT INTO ciudades (id_ciudad, ciu_descripcion) VALUES (?, ?)";
      case T_UNIDADES:
        return "INSERT INTO unidades_medidas (id_unidad_medida, um_descripcion) VALUES (?, ?)";
      case T_DEPARTAMENTOS:
        return "INSERT INTO departamentos (id_departamento, dep_nombre, dep_telefono, dep_mail, dep_descripcion, estado_dep) VALUES (?, ?, ?, ?, ?, ?)";
      case T_ROLES:
        return "INSERT INTO roles (id_rol, rol_descripcion, estado_rol) VALUES (?, ?, ?)";
      case T_TIPO_CUENTA:
        return "INSERT INTO tipo_cuenta (id_tipo_cta, tip_descripcion) VALUES (?, ?)";
      case T_CUENTAS:
        return "INSERT INTO cuentas (id_cuenta, id_cuenta_padre, cue_tipo, cue_nivel, cue_descripcion, estado_cue) VALUES (?, ?, ?, ?, ?, ?)";
      case T_BANCOS:
        return "INSERT INTO bancos (id_banco, ban_nombre, estado_ban) VALUES (?, ?, ?)";
      case T_FORMAS_PAGO:
        return "INSERT INTO formas_pago (id_forma_pago, fpa_descripcion, estado_fpa) VALUES (?, ?, ?)";
      case T_BODEGAS:
        return "INSERT INTO bodegas (id_bodega, bod_nombre, bod_direccion, estado_bod) VALUES (?, ?, ?, ?)";
      case T_CLIENTES:
        return "INSERT INTO clientes (id_cliente, id_ciudad, cli_nombre, cli_ruc_ced, cli_telefono, cli_celular, cli_mail, cli_direccion, estado_cli) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
      case T_PROVEEDORES:
        return "INSERT INTO proveedores (id_proveedor, id_ciudad, prv_nombre, prv_ruc_ced, prv_telefono, prv_celular, prv_mail, prv_direccion, estado_prv) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
      case T_PRODUCTOS:
        return "INSERT INTO productos (id_producto, pro_nombre, pro_descripcion, pro_um_compra, pro_um_venta, pro_valor_compra, pro_precio_venta, pro_grava_iva, pro_saldo_inicial, pro_qty_ingresos, pro_qty_egresos, pro_qty_ajustes, pro_saldo_final, estado_prod) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0, 0, ?, ?)";
      default:
        throw new IllegalArgumentException("Tabla no soportada: " + tabla);
    }
  }

  private void bindFila(PreparedStatement ps, String tabla, Map<String, String> fila) throws SQLException {
    switch (tabla) {
      case T_CIUDADES:
        ps.setString(1, textoObligatorio(fila, "id_ciudad"));
        ps.setString(2, textoObligatorio(fila, "ciu_descripcion"));
        return;
      case T_UNIDADES:
        ps.setString(1, textoObligatorio(fila, "id_unidad_medida"));
        ps.setString(2, textoObligatorio(fila, "um_descripcion"));
        return;
      case T_DEPARTAMENTOS:
        ps.setString(1, textoObligatorio(fila, "id_departamento"));
        ps.setString(2, textoObligatorio(fila, "dep_nombre"));
        setTextoOpcional(ps, 3, fila.get("dep_telefono"));
        setTextoOpcional(ps, 4, fila.get("dep_mail"));
        setTextoOpcional(ps, 5, fila.get("dep_descripcion"));
        ps.setString(6, estadoActIna(fila.get("estado_dep")));
        return;
      case T_ROLES:
        ps.setString(1, textoObligatorio(fila, "id_rol"));
        ps.setString(2, textoObligatorio(fila, "rol_descripcion"));
        ps.setString(3, estadoActIna(fila.get("estado_rol")));
        return;
      case T_TIPO_CUENTA:
        ps.setString(1, textoObligatorio(fila, "id_tipo_cta"));
        ps.setString(2, textoObligatorio(fila, "tip_descripcion"));
        return;
      case T_CUENTAS:
        ps.setString(1, textoObligatorio(fila, "id_cuenta"));
        setTextoOpcional(ps, 2, fila.get("id_cuenta_padre"));
        ps.setString(3, textoObligatorio(fila, "cue_tipo"));
        ps.setInt(4, entero(fila.get("cue_nivel"), 0));
        ps.setString(5, textoObligatorio(fila, "cue_descripcion"));
        ps.setString(6, estadoActIna(fila.get("estado_cue")));
        return;
      case T_BANCOS:
        ps.setString(1, textoObligatorio(fila, "id_banco"));
        ps.setString(2, textoObligatorio(fila, "ban_nombre"));
        ps.setString(3, estadoActIna(fila.get("estado_ban")));
        return;
      case T_FORMAS_PAGO:
        ps.setString(1, textoObligatorio(fila, "id_forma_pago"));
        ps.setString(2, textoObligatorio(fila, "fpa_descripcion"));
        ps.setString(3, estadoActIna(fila.get("estado_fpa")));
        return;
      case T_BODEGAS:
        ps.setString(1, textoObligatorio(fila, "id_bodega"));
        ps.setString(2, textoObligatorio(fila, "bod_nombre"));
        setTextoOpcional(ps, 3, fila.get("bod_direccion"));
        ps.setString(4, estadoActIna(fila.get("estado_bod")));
        return;
      case T_CLIENTES:
        ps.setString(1, textoObligatorio(fila, "id_cliente"));
        ps.setString(2, textoObligatorio(fila, "id_ciudad"));
        ps.setString(3, textoObligatorio(fila, "cli_nombre"));
        ps.setString(4, textoObligatorio(fila, "cli_ruc_ced"));
        setTextoOpcional(ps, 5, fila.get("cli_telefono"));
        setTextoOpcional(ps, 6, fila.get("cli_celular"));
        setTextoOpcional(ps, 7, fila.get("cli_mail"));
        setTextoOpcional(ps, 8, fila.get("cli_direccion"));
        ps.setString(9, estadoActIna(fila.get("estado_cli")));
        return;
      case T_PROVEEDORES:
        ps.setString(1, textoObligatorio(fila, "id_proveedor"));
        ps.setString(2, textoObligatorio(fila, "id_ciudad"));
        ps.setString(3, textoObligatorio(fila, "prv_nombre"));
        ps.setString(4, textoObligatorio(fila, "prv_ruc_ced"));
        setTextoOpcional(ps, 5, fila.get("prv_telefono"));
        setTextoOpcional(ps, 6, fila.get("prv_celular"));
        setTextoOpcional(ps, 7, fila.get("prv_mail"));
        setTextoOpcional(ps, 8, fila.get("prv_direccion"));
        ps.setString(9, estadoActIna(fila.get("estado_prv")));
        return;
      case T_PRODUCTOS:
        int saldoInicial = entero(fila.get("pro_saldo_inicial"), 0);
        ps.setString(1, textoObligatorio(fila, "id_producto"));
        ps.setString(2, textoObligatorio(fila, "pro_nombre"));
        ps.setString(3, textoObligatorio(fila, "pro_descripcion"));
        ps.setString(4, textoObligatorio(fila, "pro_um_compra"));
        ps.setString(5, textoObligatorio(fila, "pro_um_venta"));
        ps.setBigDecimal(6, decimal(fila.get("pro_valor_compra"), BigDecimal.ZERO));
        ps.setBigDecimal(7, decimal(fila.get("pro_precio_venta"), BigDecimal.ZERO));
        ps.setBoolean(8, booleano(fila.get("pro_grava_iva"), true));
        ps.setInt(9, saldoInicial);
        ps.setInt(10, saldoInicial); // pro_saldo_final = saldo_inicial
        ps.setString(11, estadoActIna(fila.get("estado_prod")));
        return;
      default:
        throw new IllegalArgumentException("Tabla no soportada: " + tabla);
    }
  }

  private String textoObligatorio(Map<String, String> fila, String columna) {
    String valor = texto(fila == null ? null : fila.get(columna));
    if (valor == null) {
      throw new IllegalArgumentException("Falta valor para " + columna);
    }
    return valor;
  }

  private void setTextoOpcional(PreparedStatement ps, int indice, String valor) throws SQLException {
    String limpio = texto(valor);
    if (limpio == null) {
      ps.setNull(indice, Types.VARCHAR);
    } else {
      ps.setString(indice, limpio);
    }
  }

  private String texto(String valor) {
    if (valor == null) {
      return null;
    }
    String limpio = valor.trim();
    return limpio.isEmpty() ? null : limpio;
  }

  private String estadoActIna(String valor) {
    String limpio = texto(valor);
    if (limpio == null) {
      return "ACT";
    }
    String normalizado = limpio.toUpperCase();
    if ("ACT".equals(normalizado) || "INA".equals(normalizado)) {
      return normalizado;
    }
    throw new IllegalArgumentException("Estado inválido: " + valor);
  }

  private int entero(String valor, int defecto) {
    String limpio = texto(valor);
    if (limpio == null) {
      return defecto;
    }
    return Integer.parseInt(limpio);
  }

  private BigDecimal decimal(String valor, BigDecimal defecto) {
    String limpio = texto(valor);
    if (limpio == null) {
      return defecto;
    }
    return new BigDecimal(limpio.replace(',', '.'));
  }

  private boolean booleano(String valor, boolean defecto) {
    String limpio = texto(valor);
    if (limpio == null) {
      return defecto;
    }
    String normalizado = limpio.toLowerCase();
    switch (normalizado) {
      case "true":
      case "1":
      case "si":
      case "sí":
      case "s":
      case "t":
        return true;
      case "false":
      case "0":
      case "no":
      case "n":
      case "f":
        return false;
      default:
        throw new IllegalArgumentException("Valor booleano inválido: " + valor);
    }
  }
}
