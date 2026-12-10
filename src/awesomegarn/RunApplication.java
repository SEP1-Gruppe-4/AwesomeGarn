package awesomegarn;

import awesomegarn.presentation.core.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

/** Starter JavaFX-applikationen ved at indlæse og vise hovedvinduet. */
public class RunApplication extends Application {

    /** Indlæser hovedvinduet via {@link ViewManager} og viser JavaFX-scenen. */
    @Override
    public void start(Stage primaryStage) throws Exception
    {
        ViewManager.init(primaryStage, "MainView");
    }
}
