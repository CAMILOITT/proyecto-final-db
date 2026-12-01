package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;

import proyectofinal.Utils.Palette;
import proyectofinal.Views.MainFrame;

public class BarraAccionesPanel extends JPanel {

  private final AppTextField buscador = new AppTextField(12);
  private final JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
  private final JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

  public BarraAccionesPanel(MainFrame padre, String etiquetaBuscador, Runnable onRegresar, Runnable onBuscar) {
    setLayout(new BorderLayout(8, 0));
    setOpaque(false);
    izq.setOpaque(false);
    der.setOpaque(false);

    AppButton regresar = new AppButton("", "regresar");
    regresar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    regresar.setBorderPainted(false);
    regresar.setFocusPainted(false);
    regresar.setToolTipText("Regresar al panel de reportes");
    regresar.accion(e -> onRegresar.run());
    izq.add(regresar.build());

    izq.add(new JLabel(etiquetaBuscador));
    izq.add(buscador);

    AppButton btnBuscar = new AppButton("Buscar", "buscar");
    btnBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    btnBuscar.estiloAccion(Palette.COMPRAS);
    btnBuscar.accion(e -> onBuscar.run());
    izq.add(btnBuscar.build());

    add(izq, BorderLayout.WEST);
    add(der, BorderLayout.EAST);
  }

  public AppTextField getBuscador() {
    return buscador;
  }

  public void addBoton(String texto, String icono, Color fondo, Runnable accion) {
    AppButton b = new AppButton(texto, icono);
    b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    b.estiloAccion(fondo);
    b.accion(e -> accion.run());
    der.add(b.build());
  }
}