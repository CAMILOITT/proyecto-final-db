package proyectofinal.Repositories;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import proyectofinal.Models.DefinicionReporte;
import proyectofinal.Utils.Palette;
import proyectofinal.config.Conexion;

/**
 * Repositorio para consultar las VIEWs de reportes P4.4 en PostgreSQL
 * aplicando parámetros de selección desplegables.
 */
public class ReportesRepository {

  private static final DecimalFormat DEC_FMT = new DecimalFormat("#,##0.00");
  private static final SimpleDateFormat TS_FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm");

  public static class ResultadoReporte {
    public final List<Vector<Object>> filas;
    public final Map<Integer, BigDecimal> totalesPorColumna;

    public ResultadoReporte(List<Vector<Object>> filas, Map<Integer, BigDecimal> totalesPorColumna) {
      this.filas = filas;
      this.totalesPorColumna = totalesPorColumna;
    }
  }

  public List<DefinicionReporte> obtenerCatalogo() {
    List<DefinicionReporte> lista = new ArrayList<>();

    // COMPRAS
    lista.add(new DefinicionReporte(
        "OC_CONSOLIDADAS", "Compras", "Órdenes de Compra Consolidadas",
        "public.vw_rep_ordenes_compra",
        new String[] { "id_compra", "fecha_emision", "proveedor", "ciudad", "total_lineas", "subtotal", "iva", "total",
            "estado" },
        new String[] { "ID Compra", "Fecha", "Proveedor", "Ciudad", "Líneas", "Subtotal", "IVA", "Total", "Estado" },
        "proveedor", "fecha_emision", "estado", "fecha_emision DESC, id_compra DESC",
        new int[] { 4, 5, 6, 7 }, new int[] { 5, 6, 7 }, 8, Palette.COMPRAS));

    lista.add(new DefinicionReporte(
        "PROV_PRODUCTOS", "Compras", "Proveedores y Artículos (Costo vs Venta)",
        "public.vw_rep_proveedores_productos",
        new String[] { "id_proveedor", "proveedor", "ciudad", "id_producto", "producto", "costo_compra", "precio_venta",
            "utilidad_unitaria", "resultado", "estado" },
        new String[] { "ID Prov.", "Proveedor", "Ciudad", "ID Prod.", "Producto", "Costo", "P.V.P.", "Diferencia",
            "Resultado", "Estado" },
        "proveedor", null, "estado", "proveedor ASC, producto ASC",
        new int[] { 5, 6, 7 }, new int[] { 5, 6, 7 }, 9, Palette.COMPRAS));

    // INVENTARIOS
    lista.add(new DefinicionReporte(
        "INV_EXISTENCIAS", "Inventarios", "Existencias y Valorización de Inventario",
        "public.vw_rep_inventario_productos",
        new String[] { "id_producto", "producto", "um_compra", "um_venta", "costo_unitario", "precio_venta",
            "saldo_inicial", "ingresos", "egresos", "ajustes", "saldo_final", "valor_inventario", "estado" },
        new String[] { "Código", "Producto", "U/M Compra", "U/M Venta", "Costo", "P.V.P.", "Inicial", "Ingresos",
            "Egresos", "Ajustes", "Saldo Final", "Valorizado", "Estado" },
        "producto", null, "estado", "id_producto ASC",
        new int[] { 4, 5, 6, 7, 8, 9, 10, 11 }, new int[] { 10, 11 }, 12, Palette.INVENTARIOS));

    lista.add(new DefinicionReporte(
        "INV_AJUSTES", "Inventarios", "Ajustes de Inventario y Responsables",
        "public.vw_rep_ajustes_inventario",
        new String[] { "id_ajuste", "fecha_emision", "responsable", "motivo", "id_producto", "producto",
            "cantidad_ajuste", "monto_ajuste", "estado" },
        new String[] { "ID Ajuste", "Fecha", "Responsable", "Motivo", "ID Prod.", "Producto", "Cant. Ajuste", "Monto",
            "Estado" },
        "motivo", "fecha_emision", "estado", "monto_ajuste DESC, fecha_emision DESC",
        new int[] { 6, 7 }, new int[] { 7 }, 8, Palette.INVENTARIOS));

    // VENTAS
    lista.add(new DefinicionReporte(
        "VEN_FACTURAS", "Ventas", "Facturación por Cliente y Ciudad",
        "public.vw_rep_facturas_clientes",
        new String[] { "id_factura", "fecha_emision", "cliente", "ruc_cedula", "ciudad", "subtotal", "iva", "total",
            "porcentaje_iva", "estado" },
        new String[] { "ID Factura", "Fecha", "Cliente", "RUC/Cédula", "Ciudad", "Subtotal", "IVA", "Total", "% IVA",
            "Estado" },
        "cliente", "fecha_emision", "estado", "fecha_emision DESC, id_factura DESC",
        new int[] { 5, 6, 7, 8 }, new int[] { 5, 6, 7 }, 9, Palette.VENTAS));

    lista.add(new DefinicionReporte(
        "VEN_TOP_CLIENTES", "Ventas", "Top Clientes por Monto de Compra",
        "public.vw_rep_top_clientes",
        new String[] { "id_cliente", "cliente", "ruc_cedula", "ciudad", "total_facturas", "monto_total", "estado" },
        new String[] { "ID Cliente", "Cliente", "RUC/Cédula", "Ciudad", "Facturas", "Monto Total", "Estado" },
        "cliente", null, "estado", "monto_total DESC, cliente ASC",
        new int[] { 4, 5 }, new int[] { 4, 5 }, 6, Palette.VENTAS));

    // TALENTO HUMANO
    lista.add(new DefinicionReporte(
        "TTHH_CARGAS", "Talento Humano", "Cargas Familiares por Empleado",
        "public.vw_rep_cargas_familiares",
        new String[] { "id_empleado", "empleado", "departamento", "id_carga", "carga_familiar", "sexo",
            "fecha_nacimiento", "edad", "estado" },
        new String[] { "ID Emp.", "Empleado", "Departamento", "ID Carga", "Carga Familiar", "Sexo", "F. Nacimiento",
            "Edad", "Estado" },
        "empleado", null, "estado", "empleado ASC, edad ASC",
        new int[] { 7 }, new int[0], 8, Palette.TALENTO));

    lista.add(new DefinicionReporte(
        "TTHH_ROL", "Talento Humano", "Rol de Pagos por Empleado",
        "public.vw_rep_rol_pagos",
        new String[] { "id_pago", "periodo", "fecha_emision", "id_empleado", "empleado", "departamento", "sueldo_base",
            "bonificaciones", "descuentos", "neto_depositar", "estado" },
        new String[] { "ID Rol", "Período", "Fecha", "ID Emp.", "Empleado", "Departamento", "Sueldo", "Bonif.", "Desc.",
            "Neto", "Estado" },
        "empleado", "fecha_emision", "estado", "fecha_emision DESC, empleado ASC",
        new int[] { 6, 7, 8, 9 }, new int[] { 6, 7, 8, 9 }, 10, Palette.TALENTO));

    // CONTABILIDAD
    lista.add(new DefinicionReporte(
        "CON_DIARIO", "Contabilidad", "Diario General (Asientos y Cuentas)",
        "public.vw_rep_diario_general",
        new String[] { "id_asiento", "fecha_emision", "descripcion", "linea", "id_cuenta", "cuenta", "debe", "haber",
            "estado" },
        new String[] { "Asiento", "Fecha", "Descripción", "Línea", "Cuenta", "Nombre Cuenta", "Debe", "Haber",
            "Estado" },
        "descripcion", "fecha_emision", "estado", "fecha_emision DESC, id_asiento ASC, linea ASC",
        new int[] { 3, 6, 7 }, new int[] { 6, 7 }, 8, Palette.CONTABILIDAD));

    lista.add(new DefinicionReporte(
        "CON_BALANCE", "Contabilidad", "Balance de Comprobación por Cuenta",
        "public.vw_rep_balance_cuentas",
        new String[] { "id_cuenta", "cuenta", "tipo", "nivel", "total_debe", "total_haber", "saldo", "estado" },
        new String[] { "Código", "Cuenta Contable", "Tipo", "Nivel", "Total Debe", "Total Haber", "Saldo", "Estado" },
        "cuenta", null, "estado", "id_cuenta ASC",
        new int[] { 3, 4, 5, 6 }, new int[] { 4, 5, 6 }, 7, Palette.CONTABILIDAD));

    return lista;
  }

  public ResultadoReporte ejecutar(
      DefinicionReporte rep,
      String operadorTexto,
      String valorTexto,
      String estadoFiltro,
      String periodoFiltro) throws SQLException {

    StringBuilder sql = new StringBuilder();
    sql.append("SELECT ").append(String.join(", ", rep.getColumnasSql()))
        .append(" FROM ").append(rep.getVistaSql())
        .append(" WHERE 1=1");

    List<Object> params = new ArrayList<>();

    // Filtro de texto con operador desplegable (=, Comienza por, Contiene)
    String textoLimpio = valorTexto == null ? "" : valorTexto.trim();
    if (!textoLimpio.isEmpty() && rep.getCampoBusquedaDefault() != null) {
      String col = rep.getCampoBusquedaDefault();
      if ("=".equals(operadorTexto)) {
        sql.append(" AND LOWER(CAST(").append(col).append(" AS text)) = LOWER(?)");
        params.add(textoLimpio);
      } else if ("Comienza por".equals(operadorTexto)) {
        sql.append(" AND LOWER(CAST(").append(col).append(" AS text)) LIKE LOWER(?)");
        params.add(textoLimpio + "%");
      } else {
        sql.append(" AND LOWER(CAST(").append(col).append(" AS text)) LIKE LOWER(?)");
        params.add("%" + textoLimpio + "%");
      }
    }

    // Filtro de estado desplegable
    if (estadoFiltro != null && !"Todos".equalsIgnoreCase(estadoFiltro) && rep.getCampoEstado() != null) {
      sql.append(" AND ").append(rep.getCampoEstado()).append(" = ?");
      params.add(estadoFiltro.trim());
    }

    // Filtro de período desplegable
    if (periodoFiltro != null && !"Todos".equalsIgnoreCase(periodoFiltro) && rep.getCampoFecha() != null) {
      String colF = rep.getCampoFecha();
      if ("Hoy".equals(periodoFiltro)) {
        sql.append(" AND DATE(").append(colF).append(") = CURRENT_DATE");
      } else if ("Este mes".equals(periodoFiltro)) {
        sql.append(" AND DATE_TRUNC('month', ").append(colF).append(") = DATE_TRUNC('month', CURRENT_DATE)");
      } else if ("Este año".equals(periodoFiltro)) {
        sql.append(" AND EXTRACT(YEAR FROM ").append(colF).append(") = EXTRACT(YEAR FROM CURRENT_DATE)");
      } else if ("Año 2025".equals(periodoFiltro)) {
        sql.append(" AND EXTRACT(YEAR FROM ").append(colF).append(") = 2025");
      }
    }

    if (rep.getOrdenDefault() != null && !rep.getOrdenDefault().isEmpty()) {
      sql.append(" ORDER BY ").append(rep.getOrdenDefault());
    }

    List<Vector<Object>> filas = new ArrayList<>();
    Map<Integer, BigDecimal> totales = new HashMap<>();
    for (int colIdx : rep.getColumnasSumar()) {
      totales.put(colIdx, BigDecimal.ZERO);
    }

    try (Connection conn = Conexion.get();
        PreparedStatement ps = conn.prepareStatement(sql.toString())) {
      for (int i = 0; i < params.size(); i++) {
        ps.setObject(i + 1, params.get(i));
      }
      try (ResultSet rs = ps.executeQuery()) {
        int nCols = rep.getColumnasSql().length;
        while (rs.next()) {
          Vector<Object> row = new Vector<>(nCols);
          for (int c = 0; c < nCols; c++) {
            Object val = rs.getObject(c + 1);
            if (val instanceof BigDecimal) {
              BigDecimal bd = (BigDecimal) val;
              if (totales.containsKey(c)) {
                totales.put(c, totales.get(c).add(bd));
              }
              row.add(DEC_FMT.format(bd));
            } else if (val instanceof Number && contiene(rep.getColumnasSumar(), c)) {
              BigDecimal bd = new BigDecimal(val.toString());
              totales.put(c, totales.get(c).add(bd));
              row.add(val.toString());
            } else if (val instanceof Timestamp) {
              row.add(TS_FMT.format((Timestamp) val));
            } else {
              row.add(val == null ? "" : val.toString());
            }
          }
          filas.add(row);
        }
      }
    }
    return new ResultadoReporte(filas, totales);
  }

  private boolean contiene(int[] arr, int target) {
    return Arrays.stream(arr).anyMatch(x -> x == target);
  }
}
