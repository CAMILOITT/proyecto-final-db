package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Utils.Palette;
import proyectofinal.Views.MainFrame;

public class ReportsPanel extends JPanel {

  private static final String[] COLUMNAS = { "", "#", "Fecha", "Tipo", "Autor", "Motivo", "Estado", "..." };
  private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 12);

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
    filtros.add(new AppComboBox("Type", "A", "B").build());
    filtros.add(new AppComboBox("Date", "Hoy", "Mes").build());
    filtros.add(new AppComboBox("Status", "Pending", "Closed", "Declined").build());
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
        .addRow(new Object[] { "", "135456", "2021-10-11", "Egreso", "Santiago", "Falta de stock", "Pending", "..." });
    modelo.addRow(new Object[] { "", "135457", "2021-10-11", "Ingreso", "Maria", "Compra", "Closed", "..." });
    modelo.addRow(new Object[] { "", "135458", "2021-10-12", "Ajuste", "Juan", "Inventario", "Declined", "..." });

    JTable tabla = new JTable(modelo);
    tabla.setFont(FUENTE);
    tabla.setRowHeight(26);
    tabla.setSelectionBackground(new Color(220, 235, 252));
    JScrollPane scroll = new JScrollPane(tabla);
    scroll.setBorder(BorderFactory.createEmptyBorder());
    scroll.getViewport().setBackground(Color.WHITE);
    add(scroll, BorderLayout.CENTER);

    // Paginacion
    JPanel pag = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 8, 6));
    pag.setOpaque(false);
    AppButton ant = new AppButton("Anterior", "regresar");
    ant.setFont(FUENTE);
    ant.setBorderPainted(false);
    ant.setFocusPainted(false);
    pag.add(ant.build());
    for (int i = 1; i <= 5; i++) {
      AppButton n = new AppButton(String.valueOf(i), "");
      n.setFont(FUENTE);
      n.setBorderPainted(false);
      n.setFocusPainted(false);
      n.setBackground(i == 1 ? Palette.COMPRAS : new Color(230, 230, 230));
      pag.add(n.build());
    }
    JLabel ell = new JLabel("...");
    ell.setFont(FUENTE);
    pag.add(ell);
    AppButton sig = new AppButton("Siguiente", "flecha-derecha");
    sig.setFont(FUENTE);
    sig.setBorderPainted(false);
    sig.setFocusPainted(false);
    pag.add(sig.build());
    add(pag, BorderLayout.SOUTH);
  }
}