package awesomegarn.presentation.yarnform;

import awesomegarn.domain.Material;
import awesomegarn.domain.WashingInstruction;
import awesomegarn.domain.Yarn;
import awesomegarn.domain.YarnColor;
import awesomegarn.presentation.core.NumberText;
import awesomegarn.presentation.core.ValidationResult;
import awesomegarn.presentation.core.ViewManager;
import awesomegarn.presentation.core.YarnData;
import awesomegarn.presentation.core.YarnValidator;
import awesomegarn.persistence.DataStorageException;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.ListCell;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Function;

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

    private final ViewManager viewManager;
    private Function<YarnData, ValidationResult> submitAction;
    private String errorTitle;
    private String errorIntro;

    /** Oprettes af ControllerFactory (også når formularen inkluderes i Add/Edit). */
    public YarnFormController(ViewManager viewManager) {
        this.viewManager = viewManager;
    }

    /** Kaldes af FXMLLoader, når @FXML-felterne er sat. Engangsopsætning, der er ens for Tilføj og Rediger. */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colorBox.getItems().setAll(YarnColor.values());
        materialBox.getItems().setAll(Material.values());
        washingBox.getItems().setAll(WashingInstruction.values());
        colorBox.setCellFactory(list -> enumCell(YarnColor::getLabel, YarnColor::getIconName));
        colorBox.setButtonCell(enumCell(YarnColor::getLabel, YarnColor::getIconName));
        materialBox.setCellFactory(list -> enumCell(Material::getLabel, null));
        materialBox.setButtonCell(enumCell(Material::getLabel, null));
        washingBox.setCellFactory(list -> enumCell(WashingInstruction::getLabel, WashingInstruction::getIconName));
        washingBox.setButtonCell(enumCell(WashingInstruction::getLabel, WashingInstruction::getIconName));
        skeinsSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 9999, 1));
    }

    private <T> ListCell<T> enumCell(java.util.function.Function<T, String> label,
        java.util.function.Function<T, String> iconName) {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                setText(label.apply(item));
                if (iconName != null) {
                    URL icon = getClass().getResource("/images/" + iconName.apply(item) + ".png");
                    if (icon != null) {
                        ImageView image = new ImageView(new Image(icon.toExternalForm()));
                        image.setFitWidth(20);
                        image.setFitHeight(20);
                        image.setPreserveRatio(true);
                        setGraphic(image);
                    } else {
                        setGraphic(null);
                    }
                } else {
                    setGraphic(null);
                }
            }
        };
    }

    /** Kaldes af Add/Edit-controlleren. Initial er null ved "Tilføj". */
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
        if (initial != null) fill(initial);
        clearErrors();
    }

    @FXML
    private void onBack() {
        viewManager.showOverview();
    }

    @FXML
    private void onCancel() {
        viewManager.showOverview();
    }

    /**
     * Rydder gamle fejl, samler YarnData (skeins læses fra spinnerens editor-tekst, så "abc" kan fanges)
     * og kalder submitAction. Gyldigt: gå til oversigten. Ugyldigt: showErrors(...).
     * DataStorageException: viewManager.showStorageError(e).
     */
    @FXML
    private void onSubmit() {
        clearErrors();
        try {
            ValidationResult result = submitAction.apply(collect());
            if (result.isValid()) {
                viewManager.showOverview();
            } else {
                showErrors(result);
            }
        } catch (DataStorageException e) {
            viewManager.showStorageError(e);
        }
    }

    // ---------- hjælpemetoder (forslag) ----------

    private YarnData collect() {
        String skeins = skeinsSpinner.getEditor().getText();
        return new YarnData(colorBox.getValue(), materialBox.getValue(), weightField.getText(), skeins,
            fiberField.getText(), manufacturerField.getText(), dyeLotField.getText(),
            needleField.getText(), washingBox.getValue());
    }

    /** Viser fejlteksterne under felterne, markerer felterne (CSS-klassen field-error) og åbner fejldialogen. */
    private void showErrors(ValidationResult result) {
        for (ValidationResult.FieldError error : result.getErrors()) {
            Label message = switch (error.getField()) {
                case COLOR -> colorError;
                case MATERIAL -> materialError;
                case WEIGHT -> weightError;
                case SKEINS -> skeinsError;
                case NEEDLE -> needleError;
                case FIBER_COMPOSITION -> fiberError;
            };
            Node input = switch (error.getField()) {
                case COLOR -> colorBox;
                case MATERIAL -> materialBox;
                case WEIGHT -> weightField;
                case SKEINS -> skeinsSpinner;
                case NEEDLE -> needleField;
                case FIBER_COMPOSITION -> fiberField;
            };
            message.setText(error.getMessage());
            message.setManaged(true);
            message.setVisible(true);
            if (!input.getStyleClass().contains("field-error")) input.getStyleClass().add("field-error");
        }
        viewManager.showError(errorTitle, errorIntro,
            result.getErrors().stream().map(ValidationResult.FieldError::getMessage).toList(), "Ret oplysninger");
    }

    private void clearErrors() {
        for (Label error : List.of(colorError, materialError, weightError, skeinsError, needleError, fiberError)) {
            error.setText("");
            error.setVisible(false);
            error.setManaged(false);
        }
        for (Node input : List.of(colorBox, materialBox, weightField, skeinsSpinner, needleField, fiberField)) {
            input.getStyleClass().remove("field-error");
        }
    }

    private void fill(Yarn yarn) {
        colorBox.setValue(yarn.getColor());
        materialBox.setValue(yarn.getMaterial());
        weightField.setText(NumberText.plain(yarn.getWeight()));
        skeinsSpinner.getValueFactory().setValue(yarn.getNumberOfSkeins());
        fiberField.setText(yarn.getFiberComposition() == null ? "" : yarn.getFiberComposition());
        manufacturerField.setText(yarn.getManufacturer() == null ? "" : yarn.getManufacturer());
        dyeLotField.setText(yarn.getDyeLotNumber() == null ? "" : yarn.getDyeLotNumber());
        needleField.setText(yarn.getRecommendedNeedleThickness() == null
            ? "" : NumberText.plain(yarn.getRecommendedNeedleThickness()));
        washingBox.setValue(yarn.getWashingInstruction());
    }
}
