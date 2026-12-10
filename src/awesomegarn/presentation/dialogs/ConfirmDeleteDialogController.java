package awesomegarn.presentation.dialogs;

import awesomegarn.domain.Yarn;
import awesomegarn.presentation.core.NumberFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Controller til ConfirmDeleteDialog.fxml: "Bekræft sletning" (FK-08).
 */
public class ConfirmDeleteDialogController {

    @FXML private ImageView yarnIcon;
    @FXML private Label colorLabel;
    @FXML private Label materialLabel;
    @FXML private Label weightLabel;
    @FXML private Label skeinsLabel;

    private Runnable onConfirm;
    private Runnable onCancel;

    /**
     * Udfylder garnets oplysninger (farve, materiale, vægt, antal nøgler) og vælger ikon ud fra farven.
     */
    public void setup(Yarn yarn, Runnable onConfirm, Runnable onCancel) {
        this.onConfirm = onConfirm;
        this.onCancel = onCancel;

        colorLabel.setText("Farve: " + yarn.getColor().getLabel());
        materialLabel.setText("Materiale: " + yarn.getMaterial().getLabel());
        weightLabel.setText("Vægt: " + NumberFormatter.grouped(yarn.getWeight()) + " g");
        skeinsLabel.setText("Antal nøgler: " + yarn.getNumberOfSkeins());

        String iconPath = "/icons/" + yarn.getColor().getIconName() + ".png";
        yarnIcon.setImage(new Image(getClass().getResource(iconPath).toExternalForm()));
    }

    /** Lukker dialogen via bekræftelseshandlingen, som blev givet til {@link #setup}. */
    @FXML
    private void onConfirm() {
        onConfirm.run();
    }

    /** Afslutter dialogen via annulleringshandlingen, som blev givet til {@link #setup}. */
    @FXML
    private void onCancel() {
        onCancel.run();
    }
}
