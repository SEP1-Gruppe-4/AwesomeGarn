package awesomegarn.presentation.core;

import awesomegarn.domain.Yarn;
import awesomegarn.persistence.DataStorageException;
import awesomegarn.presentation.dialogs.ConfirmDeleteDialogController;
import awesomegarn.presentation.dialogs.ErrorDialogController;
import awesomegarn.presentation.shell.MainViewController;
import awesomegarn.presentation.statistics.StatisticsController;
import awesomegarn.presentation.yarnmanagement.AddYarnController;
import awesomegarn.presentation.yarnmanagement.EditYarnController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

/** Indlæser visninger og dialoger fra FXML og koordinerer deres visning i hovedvinduet. */
public class ViewManager {
    private static MainViewController mainViewController;
    private static StatisticsController statisticsController;
    private final static String fxmlDirectoryPath = "/fxml/";

    /** Indlæser hovedvinduet, forbereder standardfanerne og viser scenen i hovedvinduet. */
    public static void init(Stage primaryStage, String initialView) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                ViewManager.class.getResource(fxmlDirectoryPath + initialView + ".fxml")
        );
        StackPane root = loader.load();

        mainViewController = loader.getController();
        showView("Statistics");
        showView("YarnOverview");

        Scene scene = new Scene(root, 1100, 720);
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(720);
        primaryStage.setTitle("Awesome-Garn - Garn beholdningssystem");
        var applicationIcon = ViewManager.class.getResource("/icons/logo.png");
        primaryStage.getIcons().add(new Image(applicationIcon.toExternalForm()));
        primaryStage.show();
    }

    /** Indlæser og viser en af programmets understøttede faner. */
    public static void showView(String viewName) {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(ViewManager.class.getResource(fxmlDirectoryPath + viewName + ".fxml"));
        try
        {
            loader.setControllerFactory(new ControllerFactory());
            Parent root = loader.load();
            if (loader.getController() instanceof StatisticsController controller)
            {
                statisticsController = controller;
            }
            mainViewController.setContent(root, viewName);
        }
        catch (Exception e) {
            e.printStackTrace();
            showError(
                "Fejl",
                "Fanen kunne ikke åbnes.",
                List.of(),
                "OK"
            );
        }
    }

    /** Opdaterer statistikvisningen, hvis den allerede er blevet indlæst. */
    public static void refreshStatistics()
    {
        if (statisticsController != null)
        {
            statisticsController.refresh();
        }
    }

    /** Åbner formularen til nyt garn, eller redigeringsformularen hvis et garn er angivet. */
    public static void showYarnForm(Yarn yarn) {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(ViewManager.class.getResource(fxmlDirectoryPath + "YarnForm.fxml"));
        try
        {
            ControllerFactory factory = new ControllerFactory();
            Class<?> controllerType = yarn == null
                ? AddYarnController.class
                : EditYarnController.class;
            loader.setController(factory.call(controllerType));

            Parent root = loader.load();
            Object controller = loader.getController();
            if (controller instanceof AcceptsObjectArgument) {
                ((AcceptsObjectArgument) controller).setArgument(yarn);
            }

            mainViewController.showOverlay(root);
        }
        catch (DataStorageException e)
        {
            showStorageError(e);
        }
        catch (Exception e) {
            e.printStackTrace();
            showError(
                "Fejl",
                "Formularen kunne ikke åbnes.",
                List.of(),
                "OK"
            );
        }
    }

    /** Viser en bekræftelsesdialog, som udfører handlingen efter brugerens bekræftelse. */
    public static void showConfirmDelete(Yarn yarn, Runnable onConfirm) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ViewManager.class.getResource(fxmlDirectoryPath + "ConfirmDeleteDialog.fxml"));
            Parent dialog = loader.load();

            ConfirmDeleteDialogController controller = loader.getController();
            controller.setup(yarn,
                    () -> {
                        mainViewController.closeOverlay();
                        onConfirm.run();
                    },
                    () -> mainViewController.closeOverlay());

            mainViewController.showOverlay(dialog);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Viser en dialog med titel, introduktion, eventuelle beskeder og knaptekst. */
    public static void showError(String title, String intro, List<String> messages, String buttonText) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    ViewManager.class.getResource(fxmlDirectoryPath + "ErrorDialog.fxml"));
            Parent dialog = loader.load();

            ErrorDialogController controller = loader.getController();
            controller.setup(title, intro, messages, buttonText, () -> mainViewController.closeOverlay());

            mainViewController.showOverlay(dialog);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Viser en fejlmeddelelse med årsagen fra en lagringsfejl. */
    public static void showStorageError(DataStorageException e) {
        showError("Fejl ved lagring", "Der opstod en fejl med datafilen.", List.of(e.getMessage()), "OK");
    }

    /** Lukker det øverste overlay i hovedvinduet. */
    public static void closeOverlay()
    {
        mainViewController.closeOverlay();
    }
}
