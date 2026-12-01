package awesomegarn.presentation.core;

import awesomegarn.domain.Yarn;
import awesomegarn.persistence.DataStorageException;
import awesomegarn.presentation.controllers.ConfirmDeleteDialogController;
import awesomegarn.presentation.controllers.EditYarnController;
import awesomegarn.presentation.controllers.ErrorDialogController;
import awesomegarn.presentation.controllers.MainController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class ViewManager {
    private static StackPane contentHolder;
    private static MainController mainController;
    private static final String fxmlDirectoryPath = "/fxml/";

    public static void init(Stage primaryStage, String initialView) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                ViewManager.class.getResource(fxmlDirectoryPath + initialView + ".fxml"));
        loader.setControllerFactory(new ControllerFactory());
        StackPane root = loader.load();

        contentHolder = (StackPane) loader.getNamespace().get("contentHolder");
        mainController = loader.getController();

        Scene scene = new Scene(root, 1100, 720);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(720);
        primaryStage.setTitle("Awesome Garn");
        var applicationIcon = ViewManager.class.getResource("/images/logo.png");
        if (applicationIcon == null) {
            throw new IllegalStateException("Mangler programikon: /images/logo.png");
        }
        primaryStage.getIcons().add(new Image(applicationIcon.toExternalForm()));
        primaryStage.show();
    }

    public static void showView(String viewName) {
        showView(viewName, null);
    }

    public static void showView(String viewName, String argument) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ViewManager.class.getResource(fxmlDirectoryPath + viewName + ".fxml"));
            loader.setControllerFactory(new ControllerFactory());
            Parent root = loader.load();
            Object controller = loader.getController();
            if (controller instanceof AcceptsStringArgument) {
                ((AcceptsStringArgument) controller).setArgument(argument);
            }
            if (controller instanceof awesomegarn.presentation.controllers.StatisticsController) {
                ((awesomegarn.presentation.controllers.StatisticsController) controller).refresh();
            }
            MainController.Tab activeTab = MainController.Tab.NONE;
            if ("YarnOverview".equals(viewName)) activeTab = MainController.Tab.OVERVIEW;
            if ("Statistics".equals(viewName)) activeTab = MainController.Tab.STATISTICS;
            mainController.setContent(root, activeTab);
        } catch (Exception e) {
            e.printStackTrace();
            Alert error = new Alert(Alert.AlertType.ERROR, "Cannot find view: " + viewName);
            error.show();
        }
    }

    public static void showEdit(Yarn yarn) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ViewManager.class.getResource(fxmlDirectoryPath + "EditYarn.fxml"));
            loader.setControllerFactory(new ControllerFactory());
            Parent root = loader.load();
            EditYarnController controller = loader.getController();
            controller.setYarn(yarn);
            mainController.setContent(root, MainController.Tab.NONE);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void showStorageError(DataStorageException exception) {
        showOverlay("/fxml/ErrorDialog.fxml",
                "Fejl ved lagring",
                "Ændringen kunne ikke gemmes.",
                List.of(exception.getMessage()),
                "Luk");
    }

    public static void showValidationError(String title, String intro, List<String> messages) {
        showOverlay("/fxml/ErrorDialog.fxml", title, intro, messages, "Ret oplysninger");
    }

    public static void showConfirmDelete(Yarn yarn, Runnable onConfirm) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ViewManager.class.getResource(fxmlDirectoryPath + "ConfirmDeleteDialog.fxml"));
            loader.setControllerFactory(new ControllerFactory());
            Parent root = loader.load();
            ConfirmDeleteDialogController controller = loader.getController();
            controller.setup(yarn, () -> {
                closeOverlay();
                onConfirm.run();
            }, ViewManager::closeOverlay);
            mainController.showOverlay(root);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void closeOverlay() {
        mainController.closeOverlay();
    }

    private static void showOverlay(String fxml, String title, String intro,
                                    List<String> messages, String buttonText) {
        try {
            FXMLLoader loader = new FXMLLoader(ViewManager.class.getResource(fxml));
            loader.setControllerFactory(new ControllerFactory());
            Parent root = loader.load();
            ErrorDialogController controller = loader.getController();
            controller.setup(title, intro, messages, buttonText, ViewManager::closeOverlay);
            mainController.showOverlay(root);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
