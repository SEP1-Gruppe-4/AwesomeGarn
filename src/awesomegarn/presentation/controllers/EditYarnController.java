package awesomegarn.presentation.controllers;

import awesomegarn.domain.Yarn;
import awesomegarn.persistence.DataManager;
import awesomegarn.presentation.core.AcceptsObjectArgument;
import awesomegarn.presentation.core.ValidationResult;
import awesomegarn.presentation.core.YarnData;
import awesomegarn.presentation.core.YarnValidator;
import javafx.fxml.FXML;

public class EditYarnController implements AcceptsObjectArgument
{
    @FXML private YarnFormController formController;

    private final DataManager dataManager;

    private Yarn originalYarn;

    public EditYarnController(DataManager dataManager)
    {
        this.dataManager = dataManager;
    }

    @Override
    public void setArgument(Object argument)
    {
        if (argument instanceof Yarn yarn)
        {
            setYarn(yarn);
        }
        else
        {
            throw new IllegalArgumentException("Expected a Yarn object");
        }
    }

    private void setYarn(Yarn yarn)
    {
        this.originalYarn = yarn;

        formController.setup(
            "Rediger garn",
            "Rediger oplysninger om garnet.",
            "Gem ændringer",
            "Efter redigering vises ændringerne i oversigten.",
            "Garnet kunne ikke opdateres",
            "Ret de markerede felter og prøv igen.",
            yarn,
            this::updateYarn
        );
    }

    private ValidationResult updateYarn(YarnData data)
    {
        YarnValidator validator = new YarnValidator();
        ValidationResult result = validator.validate(data);

        if (!result.isValid())
        {
            return result;
        }

        Yarn updatedYarn = new Yarn(
            originalYarn.getColor(),
            originalYarn.getMaterial(),
            YarnValidator.parseNumber(data.weight()),
            YarnValidator.parseSkeins(data.skeins()),
            optionalText(data.fiberComposition()),
            optionalText(data.manufacturer()),
            optionalText(data.dyeLotNumber()),
            YarnValidator.parseNumber(data.needleThickness()),
            data.washingInstruction()
        );

        updatedYarn.setId(originalYarn.getId());

        dataManager.updateYarn(updatedYarn);

        return result;
    }

    private String optionalText(String text)
    {
        return text == null || text.isBlank()
            ? null
            : text.trim();
    }
}