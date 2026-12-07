package proyectofinal.impresion;

import java.awt.image.BufferedImage;

/** Documento que puede convertirse en una imagen para la impresora térmica. */
public interface DocumentoImprimible {

  /** Título corto del documento (por ejemplo, "Factura FAC000001"). */
  String titulo();

  /** Dibuja el documento en blanco y negro con el ancho del cabezal. */
  BufferedImage renderizar();
}
