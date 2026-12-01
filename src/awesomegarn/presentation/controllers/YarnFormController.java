package awesomegarn.presentation.controllers;

import awesomegarn.domain.Material;
import awesomegarn.domain.WashingInstruction;
import awesomegarn.domain.Yarn;
import awesomegarn.domain.YarnColor;
import awesomegarn.persistence.DataManager;
import awesomegarn.presentation.core.ValidationResult;
import awesomegarn.presentation.core.ViewManager;
import awesomegarn.presentation.core.YarnData;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Function;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import awesomegarn.presentation.core.NumberText;
import java.util.stream.Collectors;
import awesomegarn.persistence.DataStorageException;

/**
 * Controller til YarnForm.fxml: den fælles formular, som både Tilføj og Rediger bruger (FK-01, FK-02, FK-03, FK-07).
 * Formularen kender ikke forskel på tilføj/rediger: den samler et YarnData og sender det til submitAction.
 */
public class YarnFormController implements Initializable {

    // ----- overskrift og knapper -----
    @FXML private Button backButton;
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private Label noteLabel;
    @FXML private Button cancelButton;
    @FXML private Button submitButton;

    // ----- obligatoriske felter -----
    @FXML private ComboBox<YarnColor> colorBox;
    @FXML private ComboBox<Material> materialBox;
    @FXML private TextField weightField;
    @FXML private Spinner<Integer> skeinsSpinner;

    // ----- valgfrie felter -----
    @FXML private TextField fiberField;
    @FXML private TextField manufacturerField;
    @FXML private TextField dyeLotField;
    @FXML private TextField needleField;
    @FXML private ComboBox<WashingInstruction> washingBox;

    // ----- fejltekster under felterne (skjult som standard) -----
    @FXML private Label colorError;
    @FXML private Label materialError;
    @FXML private Label weightError;
    @FXML private Label skeinsError;
    @FXML private Label needleError;
    @FXML private Label fiberError;

    private final DataManager dataManager;
    private Function<YarnData, ValidationResult> submitAction;
    private String errorTitle, errorIntro;

    /** Oprettes af ControllerFactory (også når formularen inkluderes i Add/Edit). */
    public YarnFormController(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    /** Kaldes af FXMLLoader, når @FXML-felterne er sat. Engangsopsætning, der er ens for Tilføj og Rediger. */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colorBox.getItems().setAll(YarnColor.values());
        materialBox.getItems().setAll(Material.values());
        washingBox.getItems().setAll(WashingInstruction.values());
        skeinsSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 9999, 1));
        colorBox.setButtonCell(colorCell());
        colorBox.setCellFactory(combo -> colorCell());
        washingBox.setButtonCell(washingCell());
        washingBox.setCellFactory(combo -> washingCell());
    }

    /** Kaldes af Add/Edit-controlleren. initial er null ved "Tilføj". */
    public void setup(String title, String subtitle, String submitText, String note,
                      String errorTitle, String errorIntro, Yarn initial,
                      Function<YarnData, ValidationResult> submitAction) {
        this.submitAction = submitAction;
        this.errorTitle = errorTitle;
        this.errorIntro = errorIntro;
        titleLabel.setText(title);
        subtitleLabel.setText(subtitle);
        submitButton.setText(submitText);
        noteLabel.setText(note);
        clearErrors();
        if (initial != null) fill(initial);
    }

    @FXML
    private void onBack() {
        ViewManager.showView("YarnOverview");
    }

    @FXML
    private void onCancel() {
        ViewManager.showView("YarnOverview");
    }

    /**
     * Rydder gamle fejl, samler YarnData (skeins læses fra spinnerens editor-tekst, så "abc" kan fanges)
     * og kalder submitAction. Gyldigt: gå til oversigten. Ugyldigt: showErrors(...).
     * DataStorageException: viewManager.showStorageError(e).
     */
    @FXML
    private void onSubmit() {
        clearErrors();
        YarnData data = collect();
        try {
            ValidationResult result = submitAction.apply(data);
            if (result.isValid()) {
                ViewManager.showView("YarnOverview");
            } else {
                showErrors(result);
            }
        } catch (DataStorageException exception) {
            ViewManager.showStorageError(exception);
        }
    }

    // ---------- hjælpemetoder (forslag) ----------

    private YarnData collect() {
        String skeinsText;
        Object editorValue = skeinsSpinner.getEditor().getText();
        skeinsText = editorValue == null ? null : editorValue.toString();
        return new YarnData(
                colorBox.getValue(),
                materialBox.getValue(),
                weightField.getText(),
                skeinsText,
                fiberField.getText(),
                manufacturerField.getText(),
                dyeLotField.getText(),
                needleField.getText(),
                washingBox.getValue());
    }

    /** Viser fejlteksterne under felterne, markerer felterne (CSS-klassen field-error) og åbner fejldialogen. */
    private void showErrors(ValidationResult result) {
        for (ValidationResult.FieldError error : result.getErrors()) {
            Label label = switch (error.getField()) {
                case COLOR -> colorError;
                case MATERIAL -> materialError;
                case WEIGHT -> weightError;
                case SKEINS -> skeinsError;
                case NEEDLE -> needleError;
                case FIBER_COMPOSITION -> fiberError;
            };
            label.setText(error.getMessage());
            label.setVisible(true);
            label.setManaged(true);
        }
        java.util.List<String> messages = result.getErrors().stream()
                .map(ValidationResult.FieldError::getMessage)
                .collect(Collectors.toList());
        ViewManager.showValidationError(errorTitle, errorIntro, messages);
    }

    private void clearErrors() {
        Label[] labels = {colorError, materialError, weightError, skeinsError,
                needleError, fiberError};
        for (Label label : labels) {
            label.setText("");
            label.setVisible(false);
            label.setManaged(false);
        }
    }

    private void fill(Yarn yarn) {
        colorBox.setValue(yarn.getColor());
        materialBox.setValue(yarn.getMaterial());
        weightField.setText(NumberText.plain(yarn.getWeight()));
        skeinsSpinner.getValueFactory().setValue(yarn.getNumberOfSkeins());
        fiberField.setText(yarn.getFiberComposition());
        manufacturerField.setText(yarn.getManufacturer());
        dyeLotField.setText(yarn.getDyeLotNumber());
        needleField.setText(yarn.getRecommendedNeedleThickness() == null
                ? "" : NumberText.plain(yarn.getRecommendedNeedleThickness()));
        washingBox.setValue(yarn.getWashingInstruction());
    }

    private javafx.scene.control.ListCell<YarnColor> colorCell() {
        return new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(YarnColor item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item.getLabel());
                    ImageView icon = new ImageView(getClass().getResource(
                            "/images/" + item.getIconName() + ".png").toExternalForm());
                    icon.setFitHeight(18);
                    icon.setFitWidth(18);
                    icon.setPreserveRatio(true);
                    setGraphic(icon);
                }
            }
        };
    }

    private javafx.scene.control.ListCell<WashingInstruction> washingCell() {
        return new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(WashingInstruction item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item.getLabel());
                    ImageView icon = new ImageView(getClass().getResource(
                            "/images/" + item.getIconName() + ".png").toExternalForm());
                    icon.setFitHeight(18);
                    icon.setFitWidth(18);
                    icon.setPreserveRatio(true);
                    setGraphic(icon);
                }
            }
        };
    }
}
