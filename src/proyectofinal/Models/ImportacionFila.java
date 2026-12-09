package proyectofinal.Models;

import java.util.LinkedHashMap;
import java.util.Map;

public class ImportacionFila {

  public enum Estado {
    PENDIENTE,
    VALIDA,
    ERROR,
    CONFLICTO_ID,
    IMPORTADA
  }

  private int numeroFila;
  private Map<String, String> valoresOriginales;
  private Map<String, String> valoresFinales;
  private String idFinal;
  private Estado estado;
  private String mensaje;

  public ImportacionFila() {
    this.valoresOriginales = new LinkedHashMap<>();
    this.valoresFinales = new LinkedHashMap<>();
    this.estado = Estado.PENDIENTE;
  }

  public ImportacionFila(int numeroFila, Map<String, String> valoresOriginales) {
    this.numeroFila = numeroFila;
    this.valoresOriginales = valoresOriginales == null ? new LinkedHashMap<>() : new LinkedHashMap<>(valoresOriginales);
    this.valoresFinales = new LinkedHashMap<>();
    this.estado = Estado.PENDIENTE;
  }

  public int getNumeroFila() {
    return numeroFila;
  }

  public void setNumeroFila(int numeroFila) {
    this.numeroFila = numeroFila;
  }

  public Map<String, String> getValoresOriginales() {
    return valoresOriginales;
  }

  public void setValoresOriginales(Map<String, String> valoresOriginales) {
    this.valoresOriginales = valoresOriginales == null ? new LinkedHashMap<>() : new LinkedHashMap<>(valoresOriginales);
  }

  public Map<String, String> getValoresFinales() {
    return valoresFinales;
  }

  public void setValoresFinales(Map<String, String> valoresFinales) {
    this.valoresFinales = valoresFinales == null ? new LinkedHashMap<>() : new LinkedHashMap<>(valoresFinales);
  }

  public String getIdFinal() {
    return idFinal;
  }

  public void setIdFinal(String idFinal) {
    this.idFinal = idFinal;
  }

  public Estado getEstado() {
    return estado;
  }

  public void setEstado(Estado estado) {
    this.estado = estado;
  }

  public String getMensaje() {
    return mensaje;
  }

  public void setMensaje(String mensaje) {
    this.mensaje = mensaje;
  }
}
