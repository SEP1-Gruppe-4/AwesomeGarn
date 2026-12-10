package awesomegarn.presentation.yarnmanagement;

import awesomegarn.domain.Yarn;
import awesomegarn.persistence.DataManager;

import java.net.URL;
import java.util.ResourceBundle;

public class AddYarnController extends YarnFormController {
    public AddYarnController(DataManager dataManager) {
        super(dataManager);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        super.initialize(url, resourceBundle);

        setup(
            "Tilføj garn",
            "Registrér garn i systemet. Obligatoriske felter er markeret med *.",
            "Tilføj garn",
            "Efter registrering gemmes garnet og vises straks i oversigten.",
            null
        );
    }

    @Override
    protected void save(Yarn yarn)
    {
        dataManager.addYarn(yarn);
    }
}
