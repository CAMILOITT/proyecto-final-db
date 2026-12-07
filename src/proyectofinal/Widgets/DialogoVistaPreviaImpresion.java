package proyectofinal.Widgets;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import proyectofinal.Utils.Mensajes;
import proyectofinal.impresion.ConfiguracionImpresion;
import proyectofinal.impresion.ResultadoImpresion;
import proyectofinal.impresion.ServicioImpresionTermica;

public class DialogoVistaPreviaImpresion extends JDialog {

  private static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 12);
  private static final int ANCHO_VISTA = 420;
  private static final int ALTO_VISTA = 640;

  private final BufferedImage imagen;
  private final AppButton btnImprimir;
  private final AppButton btnCancelar;
  private boolean enviado = false;
  private boolean enviando = false;

  public DialogoVistaPreviaImpresion(Window owner, String titulo, BufferedImage imagen) {
    super(owner, "Vista previa - " + (titulo == null ? "" : titulo), ModalityType.APPLICATION_MODAL);
    this.imagen = imagen;

    getContentPane().setBackground(Color.WHITE);
    getContentPane().setLayout(new BorderLayout(0, 8));
    ((JComponent) getContentPane()).setBorder(new EmptyBorder(10, 12, 10, 12));

    getContentPane().add(crearEncabezado(), BorderLayout.NORTH);
    getContentPane().add(crearCentro(), BorderLayout.CENTER);

    JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    sur.setOpaque(false);
    btnCancelar = new AppButton("Cancelar", "equis");
    btnCancelar.setFont(FUENTE);
    btnCancelar.tooltip("Cerrar la vista previa sin imprimir");
    btnCancelar.accion(e -> cancelar());
    sur.add(btnCancelar);

    btnImprimir = new AppButton("Imprimir", "imprimir").primario();
    btnImprimir.setToolTipText("Enviar el documento a la impresora térmica");
    btnImprimir.accion(e -> imprimir());
    sur.add(btnImprimir);
    getContentPane().add(sur, BorderLayout.SOUTH);

    getRootPane().setDefaultButton(btnImprimir);
    InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
    getRootPane().getActionMap().put("cerrar", new javax.swing.AbstractAction() {
      @Override
      public void actionPerformed(java.awt.event.ActionEvent e) {
        cancelar();
      }
    });
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cerrar");

    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    setResizable(false);
    pack();
    setLocationRelativeTo(owner);
  }

  public boolean abrir() {
    setVisible(true);
    return enviado;
  }

  private JPanel crearEncabezado() {
    JPanel norte = new JPanel(new BorderLayout(0, 4));
    norte.setOpaque(false);

    String ancho = "Ancho: " + ConfiguracionImpresion.ANCHO_PX + " px (~"
        + String.format(Locale.US, "%.1f", ConfiguracionImpresion.ANCHO_PAPEL_CM) + " cm)";
    String alto = "Alto: " + (imagen == null ? 0 : imagen.getHeight()) + " px";
    JLabel info = new JLabel(ancho + " · " + alto);
    info.setFont(FUENTE);
    info.setForeground(new Color(90, 98, 110));
    norte.add(info, BorderLayout.WEST);

    return norte;
  }

  private JScrollPane crearCentro() {
    JLabel lblImagen = new JLabel();
    if (imagen != null) {
      lblImagen.setIcon(new ImageIcon(imagen));
    }
    lblImagen.setOpaque(true);
    lblImagen.setBackground(Color.WHITE);
    lblImagen.setHorizontalAlignment(JLabel.CENTER);
    lblImagen.setBorder(BorderFactory.createLineBorder(new Color(214, 217, 223)));

    JPanel contenedor = new JPanel(new BorderLayout());
    contenedor.setBackground(Color.WHITE);
    contenedor.setBorder(new EmptyBorder(0, 0, 0, 0));
    contenedor.add(lblImagen, BorderLayout.CENTER);

    JScrollPane scroll = new JScrollPane(contenedor);
    scroll.setBackground(Color.WHITE);
    scroll.getViewport().setBackground(Color.WHITE);
    scroll.setBorder(BorderFactory.createLineBorder(new Color(214, 217, 223)));
    scroll.getVerticalScrollBar().setUnitIncrement(24);
    scroll.setPreferredSize(new Dimension(ANCHO_VISTA, ALTO_VISTA));
    return scroll;
  }

  private void cancelar() {
    if (enviando) {
      return;
    }
    dispose();
  }

  private void imprimir() {
    if (enviando) {
      return;
    }
    enviando = true;
    btnImprimir.setEnabled(false);
    btnImprimir.setText("Imprimiendo...");
    btnCancelar.setEnabled(false);

    SwingWorker<ResultadoImpresion, Void> worker = new SwingWorker<>() {
      @Override
      protected ResultadoImpresion doInBackground() {
        return new ServicioImpresionTermica().enviar(imagen);
      }

      @Override
      protected void done() {
        enviando = false;
        btnImprimir.setEnabled(true);
        btnImprimir.setText("Imprimir");
        btnCancelar.setEnabled(true);
        try {
          ResultadoImpresion resultado = get();
          if (resultado != null && resultado.exito()) {
            enviado = true;
            String mensaje = resultado.mensaje() == null || resultado.mensaje().isBlank()
                ? "Documento enviado a la impresora."
                : resultado.mensaje();
            Mensajes.info(DialogoVistaPreviaImpresion.this, mensaje);
            dispose();
          } else {
            String mensaje = resultado == null || resultado.mensaje() == null
                ? "No se pudo imprimir el documento."
                : resultado.mensaje();
            Mensajes.error(DialogoVistaPreviaImpresion.this, mensaje);
          }
        } catch (InterruptedException e) {
          Mensajes.error(DialogoVistaPreviaImpresion.this, "La impresión fue interrumpida.");
        } catch (ExecutionException e) {
          Throwable causa = e.getCause() == null ? e : e.getCause();
          String detalle = causa.getMessage() == null ? causa.toString() : causa.getMessage();
          Mensajes.error(DialogoVistaPreviaImpresion.this, "No se pudo imprimir: " + detalle);
        }
      }
    };
    worker.execute();
  }
}
