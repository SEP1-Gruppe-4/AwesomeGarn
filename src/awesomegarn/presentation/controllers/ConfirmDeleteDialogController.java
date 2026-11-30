package awesomegarn.presentation.controllers;

import awesomegarn.domain.Yarn;
import awesomegarn.presentation.core.NumberText;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Controller til ConfirmDeleteDialog.fxml: "Bekræft sletning" (FK-08).
 */
public class ConfirmDeleteDialogController {

    @FXML
    private ImageView yarnIcon;
    @FXML
    private Label colorLabel;
    @FXML
    private Label materialLabel;
    @FXML
    private Label weightLabel;
    @FXML
    private Label skeinsLabel;
    @FXML
    private Button cancelButton;
    @FXML
    private Button deleteButton;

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
        weightLabel.setText("Vægt: " + NumberText.grouped(yarn.getWeight()) + " g");
        skeinsLabel.setText("Antal nøgler: " + yarn.getNumberOfSkeins());

        String iconPath = "/images/" + yarn.getColor().getIconName() + ".png";
        yarnIcon.setImage(new Image(getClass().getResource(iconPath).toExternalForm()));
    }

    @FXML
    private void onConfirm() {
        onConfirm.run();
    }

    @FXML
    private void onCancel() {
        onCancel.run();
    }
}
