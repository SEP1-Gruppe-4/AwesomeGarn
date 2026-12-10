package awesomegarn.presentation.yarnmanagement;

import awesomegarn.domain.Yarn;
import awesomegarn.persistence.DataManager;
import awesomegarn.presentation.core.AcceptsObjectArgument;

public class EditYarnController extends YarnFormController implements AcceptsObjectArgument
{
    private Yarn originalYarn;

    public EditYarnController(DataManager dataManager)
    {
        super(dataManager);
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
            throw new IllegalArgumentException("Der skal angives et gyldigt garnobjekt til redigering.");
        }
    }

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

    @Override
    protected void save(Yarn yarn)
    {
        yarn.setId(originalYarn.getId());
        dataManager.updateYarn(yarn);
    }
}