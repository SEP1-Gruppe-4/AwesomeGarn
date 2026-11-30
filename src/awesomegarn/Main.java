package awesomegarn;

import awesomegarn.presentation.core.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception
    {
        ViewManager.init(primaryStage, "Main");
        ViewManager.showView("YarnOverview");
    }
}
