package proyectofinal.Views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import proyectofinal.Utils.Iconos;
import proyectofinal.Utils.Palette;
import proyectofinal.Utils.Tema;
import proyectofinal.Widgets.AppButton;
import proyectofinal.Widgets.BordeRedondeado;

public class HomePanel extends JPanel {

  private static final int MAX_W = 1280;
  private static final Locale LOCALE_ES = Locale.forLanguageTag("es-EC");
  private static final DateTimeFormatter HORA_FMT = DateTimeFormatter.ofPattern("hh:mm:ss a", LOCALE_ES);
  private static final DateTimeFormatter FECHA_FMT = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", LOCALE_ES);

  private final MainFrame padre;
  private final JLabel lblHora = new JLabel();
  private final JLabel lblFecha = new JLabel();
  private final JPanel gridAcciones = new JPanel(new GridLayout(0, 4, 16, 16));
  private final JPanel gridModulos = new JPanel(new GridLayout(0, 5, 16, 16));
  private final JPanel bannerCard = tarjeta();
  private final JPanel bannerIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
  private final JPanel bannerDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
  private final JScrollPane scroll;
  private boolean bannerApilado = false;

  public HomePanel(MainFrame padre) {
    this.padre = padre;
    setLayout(new BorderLayout());
    setBackground(Palette.HOME_FONDO);

    JPanel contenido = new JPanel();
    contenido.setOpaque(false);
    contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
    contenido.setBorder(new EmptyBorder(24, 24, 24, 24));

    JPanel wrap = new JPanel(new GridBagLayout());
    wrap.setOpaque(false);
    GridBagConstraints gc = new GridBagConstraints();
    gc.gridx = 0;
    gc.gridy = 0;
    gc.weightx = 1;
    gc.fill = GridBagConstraints.HORIZONTAL;
    gc.anchor = GridBagConstraints.NORTH;
    contenido.setMaximumSize(new Dimension(MAX_W, Integer.MAX_VALUE));
    contenido.setAlignmentX(Component.CENTER_ALIGNMENT);
    wrap.add(contenido, gc);
    gc.gridy = 1;
    gc.weighty = 1;
    gc.fill = GridBagConstraints.BOTH;
    wrap.add(Box.createGlue(), gc);

    scroll = new JScrollPane(wrap);
    scroll.setBorder(null);
    scroll.getViewport().setBackground(Palette.HOME_FONDO);
    scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.getVerticalScrollBar().setUnitIncrement(16);
    add(scroll, BorderLayout.CENTER);

    contenido.add(crearBanner());
    contenido.add(Box.createVerticalStrut(24));
    contenido.add(crearAccionesRapidas());
    contenido.add(Box.createVerticalStrut(24));
    contenido.add(crearModulos());
    contenido.add(Box.createVerticalGlue());

    scroll.getViewport().addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        actualizarResponsive();
      }
    });
    iniciarReloj();
    SwingUtilities.invokeLater(this::actualizarResponsive);
  }

  private JPanel crearBanner() {
    bannerCard.setLayout(new BorderLayout(20, 0));
    bannerCard.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createCompoundBorder(
            new BordeRedondeado(16, Palette.HOME_BORDE),
            BorderFactory.createMatteBorder(3, 0, 0, 0, Palette.HOME_AZUL)),
        new EmptyBorder(20, 24, 20, 24)));
    bannerCard.setAlignmentX(Component.LEFT_ALIGNMENT);
    bannerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

    bannerIzq.setOpaque(false);
    bannerIzq.add(crearAvatar("CT"));

    JPanel info = new JPanel();
    info.setOpaque(false);
    info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

    JLabel titulo = new JLabel("Buenos días, Camilo Torres");
    titulo.setFont(fuente(Font.BOLD, 28f));
    titulo.setForeground(Palette.HOME_TITULO);
    titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
    info.add(titulo);
    info.add(Box.createVerticalStrut(6));

    JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    badgeRow.setOpaque(false);
    badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
    badgeRow.add(crearBadge("Administrador / Cajero Principal", "escudo"));
    info.add(badgeRow);
    info.add(Box.createVerticalStrut(6));

    JLabel sub = new JLabel("<html>Sucursal Matriz • Terminal POS-01 • Listo para operar el turno actual.</html>");
    sub.setFont(fuente(Font.PLAIN, 13f));
    sub.setForeground(Palette.HOME_TEXTO);
    sub.setAlignmentX(Component.LEFT_ALIGNMENT);
    info.add(sub);

    bannerIzq.add(info);

    bannerDer.setOpaque(false);
    bannerDer.add(crearWidgetHora());
    bannerDer.add(crearWidgetCaja());

    aplicarLayoutBanner();
    return bannerCard;
  }

  private void aplicarLayoutBanner() {
    bannerCard.removeAll();
    if (bannerApilado) {
      bannerCard.setLayout(new BoxLayout(bannerCard, BoxLayout.Y_AXIS));
      bannerIzq.setAlignmentX(Component.LEFT_ALIGNMENT);
      bannerDer.setAlignmentX(Component.LEFT_ALIGNMENT);
      bannerDer.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));
      bannerCard.add(bannerIzq);
      bannerCard.add(Box.createVerticalStrut(12));
      bannerCard.add(bannerDer);
    } else {
      bannerCard.setLayout(new BorderLayout(20, 0));
      bannerDer.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 0));
      bannerCard.add(bannerIzq, BorderLayout.WEST);
      bannerCard.add(bannerDer, BorderLayout.EAST);
    }
    bannerCard.revalidate();
    bannerCard.repaint();
  }

  private JComponent crearAvatar(String iniciales) {
    JLabel lbl = new JLabel(iniciales, SwingConstants.CENTER) {
      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Palette.HOME_AZUL_SUAVE);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.dispose();
        super.paintComponent(g);
      }
    };
    lbl.setOpaque(false);
    lbl.setPreferredSize(new Dimension(56, 56));
    lbl.setMinimumSize(new Dimension(56, 56));
    lbl.setFont(fuente(Font.BOLD, 20f));
    lbl.setForeground(Palette.HOME_AZUL);
    return lbl;
  }

  private JComponent crearBadge(String texto, String icono) {
    JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4)) {
      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Palette.HOME_AZUL_SUAVE);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        g2.dispose();
        super.paintComponent(g);
      }
    };
    p.setOpaque(false);
    p.setBorder(new EmptyBorder(2, 8, 2, 10));
    JLabel ic = new JLabel(Iconos.imagen(icono, 14));
    ic.setToolTipText(texto);
    p.add(ic);
    JLabel lbl = new JLabel(texto);
    lbl.setFont(fuente(Font.BOLD, 12f));
    lbl.setForeground(Palette.HOME_AZUL);
    p.add(lbl);
    return p;
  }

  private JPanel crearWidgetHora() {
    JPanel p = tarjeta();
    p.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
    p.setBorder(BorderFactory.createCompoundBorder(new BordeRedondeado(12, Palette.HOME_BORDE), new EmptyBorder(8, 12, 8, 12)));
    JLabel ic = new JLabel(Iconos.imagen("reloj", 20));
    ic.setToolTipText("Fecha y hora actual");
    p.add(ic);

    JPanel txt = new JPanel();
    txt.setOpaque(false);
    txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
    lblHora.setFont(fuente(Font.BOLD, 14f));
    lblHora.setForeground(Palette.HOME_TITULO);
    lblFecha.setFont(fuente(Font.PLAIN, 11f));
    lblFecha.setForeground(Palette.HOME_TEXTO);
    txt.add(lblHora);
    txt.add(lblFecha);
    p.add(txt);
    return p;
  }

  private JPanel crearWidgetCaja() {
    JPanel p = new JPanel(new BorderLayout(10, 0)) {
      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Palette.HOME_VERDE_SUAVE);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
      }
    };
    p.setOpaque(false);
    p.setBorder(BorderFactory.createCompoundBorder(new BordeRedondeado(12, Palette.HOME_VERDE_BORDE), new EmptyBorder(10, 14, 10, 14)));

    JPanel txt = new JPanel();
    txt.setOpaque(false);
    txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
    JPanel estado = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    estado.setOpaque(false);
    estado.setAlignmentX(Component.LEFT_ALIGNMENT);
    JLabel dot = new JLabel(Iconos.imagen("punto-verde", 10));
    dot.setToolTipText("Caja abierta");
    estado.add(dot);
    JLabel lblEstado = new JLabel("Caja #01 • Abierta");
    lblEstado.setFont(fuente(Font.BOLD, 13f));
    lblEstado.setForeground(new Color(0x065F46));
    estado.add(lblEstado);
    txt.add(estado);
    txt.add(Box.createVerticalStrut(2));
    JLabel apertura = new JLabel("Apertura: 08:00 a. m.");
    apertura.setFont(fuente(Font.PLAIN, 11f));
    apertura.setForeground(new Color(0x047857));
    apertura.setBorder(new EmptyBorder(0, 16, 0, 0));
    apertura.setAlignmentX(Component.LEFT_ALIGNMENT);
    txt.add(apertura);
    p.add(txt, BorderLayout.CENTER);

    AppButton gestionar = new AppButton("Gestionar", "mas", 14);
    gestionar.setFont(fuente(Font.BOLD, 12f));
    gestionar.setBackground(Color.WHITE);
    gestionar.setForeground(Palette.HOME_TITULO);
    gestionar.setFocusPainted(false);
    gestionar.setBorder(BorderFactory.createCompoundBorder(new BordeRedondeado(8, Palette.HOME_BORDE), new EmptyBorder(6, 12, 6, 12)));
    gestionar.setContentAreaFilled(true);
    gestionar.setOpaque(true);
    gestionar.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
    gestionar.setToolTipText("Gestión de caja no disponible");
    gestionar.setEnabled(false);
    p.add(gestionar, BorderLayout.EAST);
    return p;
  }

  private JPanel crearAccionesRapidas() {
    JPanel sec = seccion();
    sec.add(crearEncabezado("rayo", "ACCIONES RÁPIDAS", "Atajos operativos frecuentes"));
    sec.add(Box.createVerticalStrut(12));

    gridAcciones.setOpaque(false);
    gridAcciones.setAlignmentX(Component.LEFT_ALIGNMENT);
    gridAcciones.add(tarjetaAccion("nueva-factura", Palette.HOME_AZUL_SUAVE, "Nueva Factura", "Registrar venta POS", "F2",
        () -> padre.mostrar("facturas")));
    gridAcciones.add(tarjetaAccion("nueva-compra", Palette.HOME_VERDE_SUAVE, "Registrar Compra", "Ingreso de mercadería", "F4",
        () -> padre.mostrar("compras")));
    gridAcciones.add(tarjetaAccion("nuevo-producto", Palette.HOME_AMBAR_SUAVE, "Nuevo Producto", "Añadir al catálogo", "F6",
        () -> {
          padre.mostrar("productos");
          SwingUtilities.invokeLater(padre::abrirNuevoProducto);
        }));
    gridAcciones.add(tarjetaAccion("nuevo-cliente", Palette.HOME_PURPURA_SUAVE, "Registrar Cliente", "Ficha y datos fiscales", "F8",
        () -> {
          padre.mostrar("clientes");
          SwingUtilities.invokeLater(padre::abrirNuevoCliente);
        }));
    sec.add(gridAcciones);
    return sec;
  }

  private JPanel tarjetaAccion(String icono, Color fondoIcono, String titulo, String subtitulo, String tecla, Runnable accion) {
    JPanel card = tarjetaInteractiva(accion);
    card.setLayout(new BorderLayout(12, 0));
    card.setBorder(BorderFactory.createCompoundBorder(new BordeRedondeado(14, Palette.HOME_BORDE), new EmptyBorder(14, 14, 14, 14)));

    JLabel ic = new JLabel(Iconos.imagen(icono, 24), SwingConstants.CENTER) {
      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fondoIcono);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);
      }
    };
    ic.setOpaque(false);
    ic.setPreferredSize(new Dimension(44, 44));
    ic.setMinimumSize(new Dimension(44, 44));
    ic.setToolTipText(titulo);
    card.add(ic, BorderLayout.WEST);

    JPanel txt = new JPanel();
    txt.setOpaque(false);
    txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
    JLabel t = new JLabel(titulo);
    t.setFont(fuente(Font.BOLD, 14f));
    t.setForeground(Palette.HOME_TITULO);
    JLabel s = new JLabel(subtitulo);
    s.setFont(fuente(Font.PLAIN, 12f));
    s.setForeground(Palette.HOME_TEXTO);
    txt.add(Box.createVerticalGlue());
    txt.add(t);
    txt.add(Box.createVerticalStrut(2));
    txt.add(s);
    txt.add(Box.createVerticalGlue());
    card.add(txt, BorderLayout.CENTER);

    JLabel kbd = new JLabel(tecla);
    kbd.setFont(fuente(Font.BOLD, 11f));
    kbd.setForeground(Palette.HOME_TEXTO);
    kbd.setBorder(BorderFactory.createCompoundBorder(new BordeRedondeado(6, Palette.HOME_BORDE), new EmptyBorder(2, 8, 2, 8)));
    kbd.setToolTipText("Atajo " + tecla);
    JPanel east = new JPanel(new GridBagLayout());
    east.setOpaque(false);
    east.add(kbd);
    card.add(east, BorderLayout.EAST);

    card.setToolTipText(titulo + " (" + tecla + ")");
    return card;
  }

  private JPanel crearModulos() {
    JPanel sec = seccion();
    sec.add(crearEncabezado("cuadricula", "MÓDULOS DEL SISTEMA", null));
    sec.add(Box.createVerticalStrut(12));

    gridModulos.setOpaque(false);
    gridModulos.setAlignmentX(Component.LEFT_ALIGNMENT);
    gridModulos.add(tarjetaModulo("mod-compras", Palette.HOME_GRIS_SUAVE, "Compras", "Órdenes de compra y directorio de proveedores.", "compras"));
    gridModulos.add(tarjetaModulo("mod-inventarios", Palette.HOME_AMBAR_SUAVE, "Inventarios", "Control de stock, productos y ajustes manuales.", "productos"));
    gridModulos.add(tarjetaModulo("mod-ventas", Palette.HOME_AZUL_SUAVE, "Ventas", "Facturación electrónica y cartera de clientes.", "facturas"));
    gridModulos.add(tarjetaModulo("mod-talento", Palette.HOME_PURPURA_SUAVE, "Talento Humano", "Gestión de empleados y emisión de roles de pago.", "empleados"));
    gridModulos.add(tarjetaModulo("mod-contabilidad", Palette.HOME_ROJO_SUAVE, "Contabilidad", "Plan de cuentas y registro de asientos contables.", "cuentas"));
    sec.add(gridModulos);
    return sec;
  }

  private JPanel tarjetaModulo(String icono, Color fondoIcono, String titulo, String descripcion, String clave) {
    JPanel card = tarjetaInteractiva(() -> padre.mostrar(clave));
    card.setLayout(new BorderLayout(0, 10));
    card.setBorder(BorderFactory.createCompoundBorder(new BordeRedondeado(14, Palette.HOME_BORDE), new EmptyBorder(18, 18, 18, 18)));

    JLabel ic = new JLabel(Iconos.imagen(icono, 28), SwingConstants.CENTER) {
      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fondoIcono);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);
      }
    };
    ic.setOpaque(false);
    ic.setPreferredSize(new Dimension(48, 48));
    ic.setMinimumSize(new Dimension(48, 48));
    ic.setToolTipText(titulo);
    JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    top.setOpaque(false);
    top.add(ic);
    card.add(top, BorderLayout.NORTH);

    JPanel body = new JPanel();
    body.setOpaque(false);
    body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
    JLabel t = new JLabel(titulo);
    t.setFont(fuente(Font.BOLD, 16f));
    t.setForeground(Palette.HOME_TITULO);
    t.setAlignmentX(Component.LEFT_ALIGNMENT);
    body.add(t);
    body.add(Box.createVerticalStrut(8));
    JTextArea d = new JTextArea(descripcion);
    d.setFont(fuente(Font.PLAIN, 12f));
    d.setForeground(Palette.HOME_TEXTO);
    d.setOpaque(false);
    d.setEditable(false);
    d.setFocusable(false);
    d.setLineWrap(true);
    d.setWrapStyleWord(true);
    d.setBorder(null);
    d.setAlignmentX(Component.LEFT_ALIGNMENT);
    body.add(d);
    card.add(body, BorderLayout.CENTER);

    JLabel ingresar = new JLabel("Ingresar →");
    ingresar.setFont(fuente(Font.BOLD, 12f));
    ingresar.setForeground(Palette.HOME_AZUL);
    ingresar.setToolTipText("Ingresar a " + titulo);
    JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    south.setOpaque(false);
    south.add(ingresar);
    card.add(south, BorderLayout.SOUTH);

    card.setToolTipText("Ingresar a " + titulo);
    return card;
  }

  private JPanel crearEncabezado(String icono, String titulo, String derecha) {
    JPanel p = new JPanel(new BorderLayout(8, 0));
    p.setOpaque(false);
    p.setAlignmentX(Component.LEFT_ALIGNMENT);
    p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

    JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    izq.setOpaque(false);
    JLabel ic = new JLabel(Iconos.imagen(icono, 18));
    ic.setToolTipText(titulo);
    izq.add(ic);
    JLabel t = new JLabel(titulo);
    t.setFont(fuente(Font.BOLD, 13f));
    t.setForeground(Palette.HOME_TITULO);
    izq.add(t);
    p.add(izq, BorderLayout.WEST);

    if (derecha != null) {
      JLabel d = new JLabel(derecha);
      d.setFont(fuente(Font.PLAIN, 12f));
      d.setForeground(Palette.HOME_TEXTO);
      p.add(d, BorderLayout.EAST);
    }
    return p;
  }

  private void actualizarResponsive() {
    int w = scroll.getViewport().getWidth();
    if (w <= 0) {
      w = getWidth();
    }
    int contenidoW = Math.max(320, w - 48);

    int colsAcc = contenidoW >= 1100 ? 4 : contenidoW >= 820 ? 3 : contenidoW >= 560 ? 2 : 1;
    int colsMod = contenidoW >= 1200 ? 5 : contenidoW >= 900 ? 3 : contenidoW >= 560 ? 2 : 1;
    GridLayout lAcc = (GridLayout) gridAcciones.getLayout();
    GridLayout lMod = (GridLayout) gridModulos.getLayout();
    if (lAcc.getColumns() != colsAcc) {
      lAcc.setColumns(colsAcc);
    }
    if (lMod.getColumns() != colsMod) {
      lMod.setColumns(colsMod);
    }

    boolean apilar = contenidoW < 980;
    if (apilar != bannerApilado) {
      bannerApilado = apilar;
      aplicarLayoutBanner();
    }

    gridAcciones.revalidate();
    gridModulos.revalidate();
    revalidate();
    repaint();
  }

  private JPanel tarjeta() {
    JPanel p = new JPanel();
    p.setBackground(Palette.HOME_CARD);
    p.setOpaque(true);
    p.setAlignmentX(Component.LEFT_ALIGNMENT);
    return p;
  }

  private JPanel seccion() {
    JPanel p = new JPanel();
    p.setOpaque(false);
    p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
    p.setAlignmentX(Component.LEFT_ALIGNMENT);
    p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
    return p;
  }

  private JPanel tarjetaInteractiva(Runnable accion) {
    JPanel card = tarjeta();
    card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    MouseAdapter ma = new MouseAdapter() {
      @Override
      public void mouseEntered(MouseEvent e) {
        aplicarHover(card, new Color(0xFBFDFF), new Color(0xCBD5E1));
      }

      @Override
      public void mouseExited(MouseEvent e) {
        aplicarHover(card, Palette.HOME_CARD, Palette.HOME_BORDE);
      }

      @Override
      public void mouseClicked(MouseEvent e) {
        if (accion != null) {
          accion.run();
        }
      }
    };
    card.addMouseListener(ma);
    instalarHoverRecursivo(card, ma);
    return card;
  }

  private void instalarHoverRecursivo(Component c, MouseAdapter ma) {
    if (!(c instanceof Container)) {
      return;
    }
    for (Component child : ((Container) c).getComponents()) {
      child.addMouseListener(ma);
      if (child instanceof Container) {
        instalarHoverRecursivo(child, ma);
      }
    }
  }

  private void aplicarHover(JPanel card, Color fondo, Color borde) {
    javax.swing.border.Border b = card.getBorder();
    if (b instanceof javax.swing.border.CompoundBorder) {
      javax.swing.border.CompoundBorder cb = (javax.swing.border.CompoundBorder) b;
      javax.swing.border.Border inside = cb.getInsideBorder();
      int top = 14, left = 14, bottom = 14, right = 14;
      if (inside instanceof EmptyBorder) {
        Insets i = ((EmptyBorder) inside).getBorderInsets();
        top = i.top;
        left = i.left;
        bottom = i.bottom;
        right = i.right;
      }
      card.setBorder(BorderFactory.createCompoundBorder(new BordeRedondeado(14, borde), new EmptyBorder(top, left, bottom, right)));
    }
    card.setBackground(fondo);
    card.repaint();
  }

  private void iniciarReloj() {
    actualizarReloj();
    Timer timer = new Timer(1000, e -> actualizarReloj());
    timer.start();
  }

  private void actualizarReloj() {
    LocalDateTime ahora = LocalDateTime.now();
    String hora = HORA_FMT.format(ahora).replace("AM", "a. m.").replace("PM", "p. m.").replace("a. m.", "a. m.").replace("p. m.", "p. m.");
    lblHora.setText(hora);
    String fecha = FECHA_FMT.format(ahora);
    if (!fecha.isEmpty()) {
      fecha = Character.toUpperCase(fecha.charAt(0)) + fecha.substring(1);
    }
    lblFecha.setText(fecha);
  }

  private Font fuente(int estilo, float tam) {
    Font base = Tema.fuente();
    String[] preferidas = { "Plus Jakarta Sans", "Inter", "Segoe UI", "SansSerif" };
    for (String nombre : preferidas) {
      Font f = new Font(nombre, estilo, Math.round(tam));
      if (!"Dialog".equalsIgnoreCase(f.getFamily()) || "SansSerif".equalsIgnoreCase(nombre)) {
        return f.deriveFont(estilo, tam);
      }
    }
    return base.deriveFont(estilo, tam);
  }
}
