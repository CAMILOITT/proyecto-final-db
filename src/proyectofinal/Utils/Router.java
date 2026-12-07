package proyectofinal.Utils;

import java.awt.CardLayout;

import javax.swing.JPanel;

public class Router {
  private static Router instance;
  private JPanel mainContainer;
  private CardLayout cardLayout;

  private Router() {
  }

  public static Router getInstance() {
    if (instance == null) {
      instance = new Router();
    }
    return instance;
  }

  // Inicializa el enrutador con el contenedor principal
  public void init(JPanel container, CardLayout layout) {
    this.mainContainer = container;
    this.cardLayout = layout;
  }

  // Método genérico para navegar a cualquier vista por su nombre clave
  public void navigateTo(String viewName) {
    if (mainContainer != null && cardLayout != null) {
      cardLayout.show(mainContainer, viewName);
    }
  }
}