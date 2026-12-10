package awesomegarn.presentation.yarnmanagement;

import awesomegarn.domain.Yarn;
import awesomegarn.persistence.DataManager;

import java.net.URL;
import java.util.ResourceBundle;

/** Konfigurerer formularen til registrering af nyt garn og gemmer det som en ny post. */
public class AddYarnController extends YarnFormController {

    /** Opretter tilføjelsescontrolleren med den dataadgang, der skal gemme garnet. */
    public AddYarnController(DataManager dataManager) {
        super(dataManager);
    }

    /** Klargør fælles formularfelter og tekster til registrering af nyt garn. */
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

    /** Tilføjer det validerede garn til beholdningen. */
    @Override
    protected void save(Yarn yarn)
    {
        dataManager.addYarn(yarn);
    }
}
