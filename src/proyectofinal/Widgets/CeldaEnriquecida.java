package proyectofinal.Widgets;

public class CeldaEnriquecida {

  public final String titulo;
  public final String subtitulo;
  public final String icono;

  public CeldaEnriquecida(String titulo, String subtitulo) {
    this(titulo, subtitulo, null);
  }

  public CeldaEnriquecida(String titulo, String subtitulo, String icono) {
    this.titulo = titulo == null ? "" : titulo;
    this.subtitulo = subtitulo == null ? "" : subtitulo;
    this.icono = icono;
  }

  @Override
  public String toString() {
    return (titulo + " " + subtitulo).trim();
  }
}