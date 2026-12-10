package awesomegarn.presentation.yarnmanagement;

import awesomegarn.domain.Yarn;
import awesomegarn.persistence.DataManager;
import awesomegarn.presentation.core.AcceptsObjectArgument;

/** Konfigurerer formularen til redigering af et eksisterende garn. */
public class EditYarnController extends YarnFormController implements AcceptsObjectArgument
{
    private Yarn originalYarn;

    /** Opretter redigeringscontrolleren med den dataadgang, der skal gemme ændringerne. */
    public EditYarnController(DataManager dataManager)
    {
        super(dataManager);
    }

    /** Kontrollerer argumentets type og indlæser garnet i formularen. */
    @Override
    public void setArgument(Object argument)
    {
        if (argument instanceof Yarn yarn)
        {
            setYarn(yarn);
        }
        else
        {
            throw new IllegalArgumentException("Der skal angives et gyldigt garnobjekt til redigering.");
        }
    }

    /** Gemmer garnet som reference til originalposten og udfylder redigeringsformularen. */
    private void setYarn(Yarn yarn)
    {
        this.originalYarn = yarn;

        setup(
            "Rediger garn",
            "Rediger oplysninger om garnet.",
            "Gem ændringer",
            "Efter redigering vises ændringerne i oversigten.",
            yarn
        );
    }

    /** Bevarer originalpostens id og opdaterer den med formularens værdier. */
    @Override
    protected void save(Yarn yarn)
    {
        yarn.setId(originalYarn.getId());
        dataManager.updateYarn(yarn);
    }
}