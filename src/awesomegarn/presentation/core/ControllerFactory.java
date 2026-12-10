package awesomegarn.presentation.core;

import awesomegarn.persistence.DataManager;
import awesomegarn.persistence.FileDataManager;
import awesomegarn.presentation.yarnmanagement.AddYarnController;
import awesomegarn.presentation.dialogs.ConfirmDeleteDialogController;
import awesomegarn.presentation.dialogs.ErrorDialogController;
import awesomegarn.presentation.yarnmanagement.EditYarnController;
import awesomegarn.presentation.yarnmanagement.YarnOverviewController;
import awesomegarn.presentation.statistics.StatisticsController;
import javafx.util.Callback;

/** Opretter FXML-controllere og forsyner dataafhængige controllere med en {@link DataManager}. */
public class ControllerFactory implements Callback<Class<?>, Object> {

    /** Opretter en understøttet controller ud fra dens type. */
    @Override
    public Object call(Class<?> controllerType)
    {
        if(controllerType == AddYarnController.class) return new AddYarnController(getDataManager());
        if(controllerType == EditYarnController.class) return new EditYarnController(getDataManager());
        if(controllerType == YarnOverviewController.class) return new YarnOverviewController(getDataManager());
        if(controllerType == StatisticsController.class) return new StatisticsController(getDataManager());
        if(controllerType == ConfirmDeleteDialogController.class) return new ConfirmDeleteDialogController();
        if(controllerType == ErrorDialogController.class) return new ErrorDialogController();

        throw new RuntimeException("Controller of type '" + controllerType.getSimpleName() + "' is not supported!");
    }

    /** Opretter dataadgangslaget, som benyttes af controllerne. */
    private DataManager getDataManager()
    {
        return new FileDataManager();
    }
}
