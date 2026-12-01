package awesomegarn.presentation.controllers;

import awesomegarn.persistence.DataManager;
import awesomegarn.domain.Yarn;
import awesomegarn.presentation.core.YarnValidator;
import awesomegarn.presentation.core.NumberText;
import awesomegarn.presentation.core.ValidationResult;
import awesomegarn.presentation.core.YarnData;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller til AddYarn.fxml ("Tilføj garn"). Logikken for registrering ligger her (FK-01 til FK-04).
 */
public class AddYarnController implements Initializable {

    /** Formularens controller. Injiceres automatisk: fx:id="form" i FXML + "Controller". */
    @FXML private YarnFormController formController;

    private DataManager dataManager;

    /** Oprettes af ControllerFactory. */
    public AddYarnController(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    /** Kaldes af FXMLLoader. Her er formController allerede injiceret. */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        formController.setup(
                "Tilføj garn",
                "Registrér garn i systemet. Obligatoriske felter er markeret med *.",
                "Gem garn",
                "",
                "Fejl ved registrering",
                "Garnet kunne ikke registreres, fordi der er fejl i dine oplysninger.",
                null,
                this::registerYarn);
    }

    /**
     * Validerer med YarnValidator. Er input gyldigt: opret Yarn og kald dataManager.addYarn(yarn).
     * DataStorageException kastes videre (formularen viser den). Ugyldigt input ændrer ingenting.
     */
    private ValidationResult registerYarn(YarnData data) {
        YarnValidator validator = new YarnValidator();
        ValidationResult result = validator.validate(data);
        if (!result.isValid()) return result;
        Double weight = YarnValidator.parseNumber(data.weight());
        Integer skeins = YarnValidator.parseSkeins(data.skeins());
        Double needle = data.needleThickness() == null || data.needleThickness().isBlank()
                ? null : YarnValidator.parseNumber(data.needleThickness());
        Yarn yarn = new Yarn(
                data.color(),
                data.material(),
                weight,
                skeins,
                normalize(data.fiberComposition()),
                normalize(data.manufacturer()),
                normalize(data.dyeLotNumber()),
                needle,
                data.washingInstruction());
        dataManager.addYarn(yarn);
        return result;
    }

    private static String normalize(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
