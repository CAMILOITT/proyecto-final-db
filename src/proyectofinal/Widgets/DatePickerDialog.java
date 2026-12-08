package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Window;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;

import proyectofinal.Utils.Palette;

public final class DatePickerDialog {

  private static final Locale LOCALE = Locale.forLanguageTag("es-EC");

  private DatePickerDialog() {
  }

  public static LocalDate seleccionar(java.awt.Component padre, LocalDate inicial) {
    LocalDate fecha = inicial == null ? LocalDate.now() : inicial;
    Window ventana = SwingUtilities.getWindowAncestor(padre);
    JDialog dialogo = new JDialog(ventana, "Seleccionar fecha", Dialog.ModalityType.APPLICATION_MODAL);
    dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

    AppComboBox meses = new AppComboBox();
    for (Month mes : Month.values()) {
      String nombre = mes.getDisplayName(TextStyle.FULL, LOCALE);
      meses.addItem(nombre.substring(0, 1).toUpperCase(LOCALE) + nombre.substring(1));
    }
    meses.setSelectedIndex(fecha.getMonthValue() - 1);
    JSpinner anio = new JSpinner(new SpinnerNumberModel(fecha.getYear(), 1900, 9999, 1));
    anio.setEditor(new JSpinner.NumberEditor(anio, "0"));

    JPanel cabecera = new JPanel(new BorderLayout(8, 0));
    cabecera.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
    cabecera.add(meses, BorderLayout.CENTER);
    cabecera.add(anio, BorderLayout.EAST);

    String[] dias = { "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom" };
    DefaultTableModel modelo = new DefaultTableModel(dias, 0) {
      @Override
      public boolean isCellEditable(int fila, int columna) {
        return false;
      }
    };
    JTable calendario = new JTable(modelo);
    calendario.setRowHeight(34);
    calendario.setCellSelectionEnabled(true);
    calendario.setSelectionBackground(Palette.AZUL_PILL);
    calendario.setSelectionForeground(java.awt.Color.WHITE);
    calendario.getTableHeader().setReorderingAllowed(false);
    calendario.setPreferredScrollableViewportSize(new Dimension(294, 204));

    LocalDate[] seleccion = new LocalDate[1];
    Runnable actualizar = () -> {
      modelo.setRowCount(0);
      int year = ((Number) anio.getValue()).intValue();
      int month = meses.getSelectedIndex() + 1;
      LocalDate primero = LocalDate.of(year, month, 1);
      int inicio = primero.getDayOfWeek().getValue() - 1;
      int diasMes = primero.lengthOfMonth();
      for (int semana = 0; semana < 6; semana++) {
        Object[] fila = new Object[7];
        for (int diaSemana = 0; diaSemana < 7; diaSemana++) {
          int dia = semana * 7 + diaSemana - inicio + 1;
          if (dia > 0 && dia <= diasMes) {
            fila[diaSemana] = dia;
          }
        }
        modelo.addRow(fila);
      }
    };

    meses.addActionListener(e -> actualizar.run());
    ChangeListener cambioAnio = e -> actualizar.run();
    anio.addChangeListener(cambioAnio);
    calendario.addMouseListener(new java.awt.event.MouseAdapter() {
      @Override
      public void mouseClicked(java.awt.event.MouseEvent e) {
        int fila = calendario.rowAtPoint(e.getPoint());
        int columna = calendario.columnAtPoint(e.getPoint());
        if (fila < 0 || columna < 0) {
          return;
        }
        Object valor = modelo.getValueAt(fila, columna);
        if (valor instanceof Number) {
          seleccion[0] = LocalDate.of(((Number) anio.getValue()).intValue(),
              meses.getSelectedIndex() + 1, ((Number) valor).intValue());
          dialogo.dispose();
        }
      }
    });

    actualizar.run();
    dialogo.add(cabecera, BorderLayout.NORTH);
    dialogo.add(new JScrollPane(calendario), BorderLayout.CENTER);
    dialogo.pack();
    dialogo.setLocationRelativeTo(padre);
    dialogo.setVisible(true);
    return seleccion[0];
  }
}
