package awesomegarn.presentation.core;

import awesomegarn.persistence.DataManager;
import awesomegarn.persistence.FileDataManager;
import awesomegarn.presentation.controllers.AddYarnController;
import awesomegarn.presentation.controllers.MainController;
import awesomegarn.presentation.controllers.ConfirmDeleteDialogController;
import awesomegarn.presentation.controllers.ErrorDialogController;
import awesomegarn.presentation.controllers.EditYarnController;
import awesomegarn.presentation.controllers.YarnOverviewController;
import awesomegarn.presentation.controllers.StatisticsController;
import awesomegarn.presentation.controllers.YarnFormController;
import javafx.util.Callback;

public class ControllerFactory implements Callback<Class<?>, Object> {
    private final DataManager dataManager = new FileDataManager();

    @Override
    public Object call(Class<?> controllerType)
    {
        if(controllerType == MainController.class) return new MainController();
        if(controllerType == AddYarnController.class) return new AddYarnController(getDataManager());
        if(controllerType == EditYarnController.class) return new EditYarnController(getDataManager());
        if(controllerType == YarnOverviewController.class) return new YarnOverviewController(getDataManager());
        if(controllerType == StatisticsController.class) return new StatisticsController(getDataManager());
        if(controllerType == YarnFormController.class) return new YarnFormController(getDataManager());
        if(controllerType == ConfirmDeleteDialogController.class) return new ConfirmDeleteDialogController();
        if(controllerType == ErrorDialogController.class) return new ErrorDialogController();

        throw new RuntimeException("Controller of type '" + controllerType.getSimpleName() + "' is not supported!");
    }

    private DataManager getDataManager()
    {
        return dataManager;
    }
}
