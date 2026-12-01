package awesomegarn.presentation.controllers;

import awesomegarn.domain.Yarn;
import awesomegarn.persistence.DataManager;
import awesomegarn.presentation.core.ValidationResult;
import awesomegarn.presentation.core.YarnData;
import awesomegarn.presentation.core.YarnValidator;
import javafx.fxml.FXML;

/**
 * Controller til EditYarn.fxml ("Rediger garn"). Vises som en side i samme vindue (FK-07, US-04).
 * Samme valideringsregler som ved registrering. Ingen bekræftelsesdialog ved gem (mockuppen har ingen).
 */
public class EditYarnController {

    @FXML private YarnFormController formController;

    private DataManager dataManager;
    private Yarn original;

    /** Oprettes af ControllerFactory. */
    public EditYarnController(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    /**
     * Kaldes af ViewManager lige efter indlæsning, med det garn der skal redigeres (det kendes først nu,
     * så det kan ikke gives i konstruktøren). Gemmer original og kalder formController.setup(...) med yarn som initial.
     */
    public void setYarn(Yarn yarn) {
        this.original = yarn;
        formController.setup(
                "Rediger garn",
                "Rediger garnets oplysninger.",
                "Gem ændringer",
                "",
                "Fejl ved redigering",
                "Garnet kunne ikke gemmes, fordi der er fejl i dine oplysninger.",
                yarn,
                this::updateYarn);
    }

    /**
     * Validerer. Er input gyldigt: opret nyt Yarn og kald dataManager.updateYarn(original, nyt) (bevarer positionen).
     * DataStorageException kastes videre (formularen viser den). Ugyldigt input ændrer ingenting.
     */
    private ValidationResult updateYarn(YarnData data) {
        YarnValidator validator = new YarnValidator();
        ValidationResult result = validator.validate(data);
        if (!result.isValid()) return result;
        Double needle = data.needleThickness() == null || data.needleThickness().isBlank()
                ? null : YarnValidator.parseNumber(data.needleThickness());
        Yarn updated = new Yarn(
                data.color(),
                data.material(),
                YarnValidator.parseNumber(data.weight()),
                YarnValidator.parseSkeins(data.skeins()),
                normalize(data.fiberComposition()),
                normalize(data.manufacturer()),
                normalize(data.dyeLotNumber()),
                needle,
                data.washingInstruction());
        dataManager.updateYarn(original, updated);
        return result;
    }

    private static String normalize(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
