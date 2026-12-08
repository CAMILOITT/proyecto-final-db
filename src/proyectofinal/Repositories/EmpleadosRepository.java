package proyectofinal.Repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import proyectofinal.Enum.EstadoGeneral;
import proyectofinal.Models.Empleado;
import proyectofinal.Utils.GeneradorIds;
import proyectofinal.config.Conexion;

public class EmpleadosRepository {

  public List<Empleado> listar() throws SQLException {
    List<Empleado> resultado = new ArrayList<>();
    String sql = "SELECT id_empleado, id_departamento, id_rol, emp_cedula, emp_apellido1, emp_apellido2, emp_nombre1, emp_nombre2, emp_sexo, emp_fechanacimiento, emp_sueldo, emp_mail, emp_mail_personal, estado_emp FROM empleados ORDER BY id_empleado";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        resultado.add(new Empleado(
            rs.getString("id_empleado"), rs.getString("id_departamento"), rs.getString("id_rol"),
            rs.getString("emp_cedula"), rs.getString("emp_apellido1"), rs.getString("emp_apellido2"),
            rs.getString("emp_nombre1"), rs.getString("emp_nombre2"), rs.getString("emp_sexo"),
            rs.getDate("emp_fechanacimiento"), rs.getBigDecimal("emp_sueldo"),
            rs.getString("emp_mail"), rs.getString("emp_mail_personal"),
            EstadoGeneral.fromCodigo(rs.getString("estado_emp"))));
      }
    }
    return resultado;
  }

  public String generarCodigo() throws SQLException {
    String sql = "SELECT COALESCE(MAX(id_empleado),'EMP0000') FROM empleados";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      String max = "EMP0000";
      if (rs.next())
        max = rs.getString(1);
      return GeneradorIds.siguienteDesdeMaximo(max, "EMP", 4);
    }
  }

  public Empleado buscarPorId(String id) throws SQLException {
    String sql = """
        SELECT id_empleado, id_departamento, id_rol, emp_cedula, emp_apellido1, emp_apellido2, emp_nombre1, emp_nombre2, emp_sexo, emp_fechanacimiento, emp_sueldo, emp_mail, emp_mail_personal, estado_emp
        FROM empleados WHERE id_empleado = ?""";

    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return new Empleado(
              rs.getString("id_empleado"), rs.getString("id_departamento"), rs.getString("id_rol"),
              rs.getString("emp_cedula"), rs.getString("emp_apellido1"), rs.getString("emp_apellido2"),
              rs.getString("emp_nombre1"), rs.getString("emp_nombre2"), rs.getString("emp_sexo"),
              rs.getDate("emp_fechanacimiento"), rs.getBigDecimal("emp_sueldo"),
              rs.getString("emp_mail"), rs.getString("emp_mail_personal"),
              EstadoGeneral.fromCodigo(rs.getString("estado_emp")));
        }
      }
    }
    return null;
  }

  public void insertar(Empleado e) throws SQLException {
    String sql = "INSERT INTO empleados (id_empleado, id_departamento, id_rol, emp_cedula, emp_apellido1, emp_apellido2, emp_nombre1, emp_nombre2, emp_sexo, emp_fechanacimiento, emp_sueldo, emp_mail, emp_mail_personal, estado_emp) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
    try (Connection conn = Conexion.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, e.id());
      ps.setString(2, e.idDepartamento());
      ps.setString(3, e.idRol());
      ps.setString(4, e.cedula());
      ps.setString(5, e.apellido1());
      ps.setString(6, e.apellido2());
      ps.setString(7, e.nombre1());
      ps.setString(8, e.nombre2());
      ps.setString(9, e.sexo());
      ps.setDate(10, e.fechaNacimiento());
      ps.setBigDecimal(11, e.sueldo());
      ps.setString(12, e.mail());
      ps.setString(13, e.mailPersonal());
      ps.setString(14, e.estado().getCodigo());
      ps.executeUpdate();
    }
  }

  public void actualizar(Empleado e) throws SQLException {
    String sql = """
        UPDATE empleados
        SET id_departamento=?,
            id_rol=?,
            emp_cedula=?,
            emp_apellido1=?,
            emp_apellido2=?,
            emp_nombre1=?,
            emp_nombre2=?,
            emp_sexo=?,
            emp_fechanacimiento=?,
            emp_sueldo=?,
            emp_mail=?,
            emp_mail_personal=?,
            estado_emp=?
        WHERE id_empleado=?
        """;
    try (Connection conn = Conexion.get(); PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, e.idDepartamento());
      ps.setString(2, e.idRol());
      ps.setString(3, e.cedula());
      ps.setString(4, e.apellido1());
      ps.setString(5, e.apellido2());
      ps.setString(6, e.nombre1());
      ps.setString(7, e.nombre2());
      ps.setString(8, e.sexo());
      ps.setDate(9, e.fechaNacimiento());
      ps.setBigDecimal(10, e.sueldo());
      ps.setString(11, e.mail());
      ps.setString(12, e.mailPersonal());
      ps.setString(13, e.estado().getCodigo());
      ps.setString(14, e.id());
      ps.executeUpdate();
    }
  }

  public List<String[]> departamentos() throws SQLException {
    List<String[]> r = new ArrayList<>();
    String sql = "SELECT id_departamento, dep_nombre FROM departamentos WHERE estado_dep='ACT' ORDER BY dep_nombre";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next())
        r.add(new String[] { rs.getString("id_departamento"), rs.getString("dep_nombre") });
    }
    return r;
  }

  public List<String[]> roles() throws SQLException {
    List<String[]> r = new ArrayList<>();
    String sql = "SELECT id_rol, rol_descripcion FROM roles WHERE estado_rol='ACT' ORDER BY rol_descripcion";
    try (Connection c = Conexion.get();
        PreparedStatement ps = c.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next())
        r.add(new String[] { rs.getString("id_rol"), rs.getString("rol_descripcion") });
    }
    return r;
  }

  public void cambiarEstado(String id, EstadoGeneral estado) throws SQLException {
    String sql = "UPDATE empleados SET estado_emp = ? WHERE id_empleado = ?";
    try (Connection c = Conexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, estado.getCodigo());
      ps.setString(2, id);
      ps.executeUpdate();
    }
  }
}