package awesomegarn.presentation.core;

import awesomegarn.domain.Yarn;
import awesomegarn.persistence.DataStorageException;
import awesomegarn.presentation.controllers.ConfirmDeleteDialogController;
import awesomegarn.presentation.controllers.ErrorDialogController;
import awesomegarn.presentation.controllers.MainController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class ViewManager {
    private static StackPane contentHolder;
    private static MainController mainController;
    private final static String fxmlDirectoryPath = "/fxml/";

    public static void init(Stage primaryStage, String initialView) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                ViewManager.class.getResource(fxmlDirectoryPath + initialView + ".fxml")
        );
        StackPane root = loader.load();

        contentHolder = (StackPane) loader.getNamespace().get("contentHolder");
        mainController = loader.getController();

        Scene scene = new Scene(root, 1100, 720);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(720);
        primaryStage.setTitle("Awesome-Garn - Garn beholdningssystem");
        primaryStage.show();
    }

    public static void showView(String viewName) {
        showView(viewName, null);
    }

    public static void showView(String viewName, Object argument) {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(ViewManager.class.getResource(fxmlDirectoryPath + viewName + ".fxml"));
        try {
            loader.setControllerFactory(new ControllerFactory());
            Parent root = loader.load();
            Object controller = loader.getController();
            if (controller instanceof AcceptsObjectArgument) {
                ((AcceptsObjectArgument) controller).setArgument(argument);
            }
            MainController.Tab activeTab = MainController.Tab.NONE;
            if ("YarnOverview".equals(viewName)) {
                activeTab = MainController.Tab.OVERVIEW;
            }
            else if ("Statistics".equals(viewName)) {
                activeTab = MainController.Tab.STATISTICS;
            }
            mainController.setContent(root, activeTab);
        }
        catch (Exception e) {
            e.printStackTrace();
            Alert error = new Alert(Alert.AlertType.ERROR, "Cannot find view: " + viewName);
            error.show();
        }
    }

    public static void showConfirmDelete(Yarn yarn, Runnable onConfirm) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ViewManager.class.getResource(fxmlDirectoryPath + "ConfirmDeleteDialog.fxml"));
            Parent dialog = loader.load();

            ConfirmDeleteDialogController controller = loader.getController();
            controller.setup(yarn,
                    () -> {
                        mainController.closeOverlay();
                        onConfirm.run();
                    },
                    () -> mainController.closeOverlay());

            mainController.showOverlay(dialog);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void showError(String title, String intro, List<String> messages, String buttonText) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ViewManager.class.getResource(fxmlDirectoryPath + "ErrorDialog.fxml"));
            Parent dialog = loader.load();

            ErrorDialogController controller = loader.getController();
            controller.setup(title, intro, messages, buttonText, () -> mainController.closeOverlay());

            mainController.showOverlay(dialog);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void showStorageError(DataStorageException e) {
        showError("Fejl ved lagring", "Der opstod en fejl med datafilen.", List.of(e.getMessage()), "OK");
    }

  public static void showValidationError(String errorTitle, String errorIntro,
      List<String> messages)
  {

  }
}
