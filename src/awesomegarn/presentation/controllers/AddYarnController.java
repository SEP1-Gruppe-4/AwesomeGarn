package awesomegarn.presentation.controllers;

import awesomegarn.domain.Yarn;
import awesomegarn.persistence.DataManager;
import awesomegarn.presentation.core.ValidationResult;
import awesomegarn.presentation.core.YarnData;
import awesomegarn.presentation.core.YarnValidator;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller til AddYarn.fxml
 */
public class AddYarnController implements Initializable {

    /** Formularens controller  */
    @FXML private YarnFormController formController;

    private final DataManager dataManager;

    /** Oprettes af ControllerFactory. */
    public AddYarnController(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        formController.setup(
                "Tilføj garn",
                "Registrér garn i systemet. Obligatoriske felter er markeret med *.",
                "Tilføj garn",
                "Efter registrering gemmes garnet og vises straks i oversigten.",
                "Garnet kunne ikke registreres",
                "Ret de markerede felter og prøv igen.",
                null,
                this::registerYarn
        );
    }

    /**
     * Validerer med YarnValidator. Er input gyldigt: opret Yarn og kald dataManager.addYarn(yarn).
     * DataStorageException kastes videre (formularen viser den). Ugyldigt input ændrer ingenting.
     */
    private ValidationResult registerYarn(YarnData data) {
        YarnValidator validator = new YarnValidator();
        ValidationResult result = validator.validate(data);
        if (!result.isValid()) {
            return result;
        }

        Double weight = YarnValidator.parseNumber(data.weight());
        Integer skeins = YarnValidator.parseSkeins(data.skeins());
        Double needleThickness = data.needleThickness() == null
                || data.needleThickness().isBlank()
                ? null
                : YarnValidator.parseNumber(data.needleThickness());

        Yarn yarn = new Yarn(
                data.color(),
                data.material(),
                weight,
                skeins,
                optionalText(data.fiberComposition()),
                optionalText(data.manufacturer()),
                optionalText(data.dyeLotNumber()),
                needleThickness,
                data.washingInstruction()
        );

        dataManager.addYarn(yarn);
        return result;
    }

    private String optionalText(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}
