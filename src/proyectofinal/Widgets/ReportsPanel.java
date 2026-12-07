package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import proyectofinal.Utils.Palette;
import proyectofinal.Views.MainFrame;

public class ReportsPanel extends JPanel {

  private static final String[] COLUMNAS = { "", "#", "Fecha", "Tipo", "Autor", "Motivo", "Estado", "..." };
  private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 12);

  private final JLabel contador = new JLabel("Total: 0 registro(s)");

  public ReportsPanel(MainFrame padre) {
    setLayout(new BorderLayout(8, 8));
    setBackground(new Color(244, 244, 244));
    setBorder(new EmptyBorder(12, 16, 12, 16));

    // Encabezado
    JPanel header = new JPanel(new BorderLayout(8, 0));
    header.setOpaque(false);
    TitleLabel titulo = TitleLabel.principal("Reportes");
    titulo.setHorizontalAlignment(SwingConstants.LEFT);
    titulo.setBorder(new EmptyBorder(0, 4, 8, 0));
    header.add(titulo, BorderLayout.WEST);

    JPanel filtros = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
    filtros.setOpaque(false);
    AppTextField buscar = new AppTextField(20).placeholder("Buscar");
    filtros.add(buscar);
    filtros.add(new AppComboBox("Tipo", "Todos", "Egreso", "Ingreso", "Ajuste").build());
    filtros.add(new AppComboBox("Fecha", "Hoy", "Este mes", "Este año").build());
    filtros.add(new AppComboBox("Estado", "Todos", "Pendiente", "Cerrado", "Rechazado").build());
    AppButton lista = new AppButton("Lista", "");
    lista.setFont(FUENTE);
    lista.setBackground(Palette.COMPRAS);
    lista.setBorderPainted(false);
    lista.setFocusPainted(false);
    filtros.add(lista.build());
    AppButton tarjetas = new AppButton("Tarjetas", "");
    tarjetas.setFont(FUENTE);
    tarjetas.setBackground(new Color(230, 230, 230));
    tarjetas.setBorderPainted(false);
    tarjetas.setFocusPainted(false);
    filtros.add(tarjetas.build());
    header.add(filtros, BorderLayout.EAST);
    add(header, BorderLayout.NORTH);

    // Tabla
    DefaultTableModel modelo = new DefaultTableModel(COLUMNAS, 0) {
      @Override
      public boolean isCellEditable(int r, int c) {
        return c == 6;
      }
    };
    modelo
        .addRow(new Object[] { "", "135456", "2021-10-11", "Egreso", "Santiago", "Falta de stock", "Pendiente", "..." });
    modelo.addRow(new Object[] { "", "135457", "2021-10-11", "Ingreso", "María", "Compra", "Cerrado", "..." });
    modelo.addRow(new Object[] { "", "135458", "2021-10-12", "Ajuste", "Juan", "Inventario", "Rechazado", "..." });

    // datos para paginador
    java.util.List<java.util.Vector<Object>> datos = new java.util.ArrayList<>();
    for (int i = 0; i < modelo.getRowCount(); i++) {
      java.util.Vector<Object> v = new java.util.Vector<>();
      for (int c = 0; c < modelo.getColumnCount(); c++) {
        v.add(modelo.getValueAt(i, c));
      }
      datos.add(v);
    }
    modelo.setRowCount(0);

    JTable tabla = new JTable(modelo);
    TablaUtils.estilizar(tabla, 6, false);
    TablaUtils.instalarPillEstado(tabla, 6);
    tabla.setFont(FUENTE);
    tabla.setRowHeight(26);
    JScrollPane scroll = TablaUtils.envolverTabla(tabla);
    add(scroll, BorderLayout.CENTER);

    Paginador paginador = new Paginador(tabla, modelo, scroll, contador);
    paginador.setAcento(Palette.COMPRAS);
    paginador.setDatos(datos);

    JPanel sur = new JPanel(new java.awt.BorderLayout());
    sur.setOpaque(false);
    sur.add(paginador.getBarra(), java.awt.BorderLayout.CENTER);
    contador.setBorder(new javax.swing.border.EmptyBorder(4, 12, 8, 12));
    sur.add(contador, java.awt.BorderLayout.SOUTH);
    add(sur, BorderLayout.SOUTH);
  }
}
