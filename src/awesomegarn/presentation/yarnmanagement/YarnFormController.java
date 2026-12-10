package awesomegarn.presentation.yarnmanagement;

import awesomegarn.domain.*;
import awesomegarn.persistence.DataManager;
import awesomegarn.persistence.DataStorageException;
import awesomegarn.presentation.core.NumberFormatter;
import awesomegarn.presentation.core.ViewManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.ResourceBundle;
import java.util.regex.Pattern;

import javafx.scene.image.ImageView;

/**
 * Fælles controller til tilføjelse og redigering af garn.
 * Håndterer formularinput, konvertering og fejlvisning.
 * Lagring håndteres af subklassernes save()-metode.
 */
public abstract class YarnFormController implements Initializable {

  // ----- overskrift og knapper -----
  @FXML private Label titleLabel;
  @FXML private Label subtitleLabel;
  @FXML private Label noteLabel;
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

  private static final Pattern DECIMAL = Pattern.compile("[+-]?(?:[0-9]+(?:[.,][0-9]*)?|[.,][0-9]+)");
  private static final Pattern INTEGER = Pattern.compile("[+]?[0-9]+");

  protected final DataManager dataManager;

  /** Modtager DataManager gennem subklassernes konstruktører. */
  protected YarnFormController(DataManager dataManager) {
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

  protected abstract void save(Yarn yarn);

  /** Kaldes af Add/Edit-controlleren. Initial er null ved "Tilføj". */
  protected void setup(String title, String subtitle, String submitText, String note, Yarn initial) {
    titleLabel.setText(title);
    subtitleLabel.setText(subtitle);
    submitButton.setText(submitText);
    noteLabel.setText(note);

    if (initial != null) fill(initial);

    colorBox.setDisable(initial != null);
    materialBox.setDisable(initial != null);
  }

  @FXML
  private void onCancel() {
    ViewManager.closeOverlay();
  }

  @FXML
  private void onSubmit() {
    clearInvalidFields();

    try {
      Yarn yarn = createYarn();
      save(yarn);
      ViewManager.closeOverlay();
      ViewManager.showView("YarnOverview");
    } catch (YarnValidationException e) {
      markInvalidField(e.getField());
      showValidationError(e.getMessage());

    } catch (IllegalArgumentException e) {
      showValidationError(e.getMessage());

    } catch (DataStorageException e) {
      ViewManager.showStorageError(e);
    } catch (NoSuchElementException e) {
      ViewManager.showError(
          "Garnet blev ikke fundet",
          "Garnet kunne ikke opdateres.",
          List.of(e.getMessage()),
          "OK"
      );
    }
  }

  private Yarn createYarn()
  {
    if (colorBox.getValue() == null) {
      colorBox.getStyleClass().add("invalid-field");
      throw new IllegalArgumentException("Vælg en farve.");
    }

    if (materialBox.getValue() == null) {
      materialBox.getStyleClass().add("invalid-field");
      throw new IllegalArgumentException("Vælg et primært materiale.");
    }

    Double weight = parseNumber(weightField.getText());
    if (weight == null) {
      markInvalidField(YarnValidationException.Field.WEIGHT);
      throw new IllegalArgumentException("Indtast en vægt større end 0 gram, fx 250 eller 125,5.");
    }

    Integer skeins = parseSkeins(skeinsSpinner.getEditor().getText());
    if (skeins == null) {
      markInvalidField(YarnValidationException.Field.SKEINS);
      throw new IllegalArgumentException("Indtast et helt antal nøgler på mindst 1.");
    }

    Double needleThickness = null;
    if (!needleField.getText().isBlank()) {
      needleThickness = parseNumber(needleField.getText());

      if (needleThickness == null) {
        markInvalidField(YarnValidationException.Field.NEEDLE);
        throw new IllegalArgumentException("Pindetykkelsen skal være et tal større end 0.");
      }
    }

    return new Yarn(
        colorBox.getValue(),
        materialBox.getValue(),
        weight,
        skeins,
        optionalText(fiberField.getText()),
        optionalText(manufacturerField.getText()),
        optionalText(dyeLotField.getText()),
        needleThickness,
        washingBox.getValue()
    );
  }

  private String optionalText(String text) {
    return text == null || text.isBlank() ? null : text.trim();
  }


  private void clearInvalidFields()
  {
    colorBox.getStyleClass().remove("invalid-field");
    materialBox.getStyleClass().remove("invalid-field");
    weightField.getStyleClass().remove("invalid-field");
    skeinsSpinner.getEditor().getStyleClass().remove("invalid-field");
    needleField.getStyleClass().remove("invalid-field");
    fiberField.getStyleClass().remove("invalid-field");
  }

  private void showValidationError(String message)
  {
    ViewManager.showError(
        "Ugyldige oplysninger",
        "Ret de markerede felter og prøv igen.",
        List.of(message),
        "OK"
    );
  }

  private void markInvalidField(YarnValidationException.Field field)
  {
    switch (field) {
      case WEIGHT ->
          weightField.getStyleClass().add("invalid-field");

      case SKEINS ->
          skeinsSpinner.getEditor().getStyleClass().add("invalid-field");

      case NEEDLE ->
          needleField.getStyleClass().add("invalid-field");

      case FIBER_COMPOSITION ->
          fiberField.getStyleClass().add("invalid-field");
    }
  }

  private void fill(Yarn yarn) {
    colorBox.setValue(yarn.getColor());
    materialBox.setValue(yarn.getMaterial());
    weightField.setText(NumberFormatter.plain(yarn.getWeight()));
    skeinsSpinner.getValueFactory().setValue(yarn.getNumberOfSkeins());
    fiberField.setText(yarn.getFiberComposition());
    manufacturerField.setText(yarn.getManufacturer());
    dyeLotField.setText(yarn.getDyeLotNumber());
    needleField.setText(yarn.getRecommendedNeedleThickness() == null
        ? "" : NumberFormatter.plain(yarn.getRecommendedNeedleThickness()));
    washingBox.setValue(yarn.getWashingInstruction());
  }

  private ListCell<YarnColor> colorCell() {
    return new ListCell<>() {
      @Override
      protected void updateItem(YarnColor item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
          setText(null);
          setGraphic(null);
        } else {
          setText(item.getLabel());
          ImageView icon = new ImageView(getClass().getResource(
              "/icons/" + item.getIconName() + ".png").toExternalForm());
          icon.setFitHeight(18);
          icon.setFitWidth(18);
          icon.setPreserveRatio(true);
          setGraphic(icon);
        }
      }
    };
  }

  private ListCell<WashingInstruction> washingCell() {
    return new ListCell<>() {
      @Override
      protected void updateItem(WashingInstruction item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
          setText(null);
          setGraphic(null);
        } else {
          setText(item.getLabel());
          ImageView icon = new ImageView(getClass().getResource(
              "/icons/" + item.getIconName() + ".png").toExternalForm());
          icon.setFitHeight(18);
          icon.setFitWidth(18);
          icon.setPreserveRatio(true);
          setGraphic(icon);
        }
      }
    };
  }

  /** Læser et tal med komma eller punktum. Returnerer null, hvis teksten ikke er et tal (afvis fx "abc", "NaN", "5d"). */
  private static Double parseNumber(String text) {
    if (text == null) return null;
    String normalized = text.trim();
    if (!DECIMAL.matcher(normalized).matches()) return null;
    try {
      double value = Double.parseDouble(normalized.replace(',', '.'));
      return Double.isFinite(value) ? value : null;
    } catch (NumberFormatException e) {
      return null;
    }
  }

  /** Læser et helt tal. Returnerer null, hvis teksten ikke er et helt tal. */
  private static Integer parseSkeins(String text) {
    if (text == null) return null;
    String normalized = text.trim();
    if (!INTEGER.matcher(normalized).matches()) return null;
    try {
      return Integer.valueOf(normalized);
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
