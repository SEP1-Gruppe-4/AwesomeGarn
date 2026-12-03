package awesomegarn.presentation.controllers;

import awesomegarn.domain.Material;
import awesomegarn.domain.Yarn;
import awesomegarn.domain.YarnColor;
import awesomegarn.persistence.DataManager;
import awesomegarn.persistence.DataStorageException;
import awesomegarn.presentation.core.NumberText;
import awesomegarn.presentation.core.SortOption;
import awesomegarn.presentation.core.ViewManager;
import awesomegarn.presentation.core.YarnFilter;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Controller til YarnOverview.fxml.
 * Controlleren håndterer:
 * - filtre
 * - søgning
 * - sortering
 * - tabelvisning
 * - summer
 * - tom-tilstande
 * Streams anvendes ikke i denne version.
 */
public class YarnOverviewController implements Initializable
{

  // ------------------------------------------------------------
  // Filtre og søgning
  // ------------------------------------------------------------

  private final DataManager dataManager;
  private final YarnFilter filter = new YarnFilter();
  @FXML private ComboBox<FilterChoice<YarnColor>> colorFilter;
  @FXML private ComboBox<FilterChoice<Material>> materialFilter;
  @FXML private ComboBox<FilterChoice<String>> manufacturerFilter;
  @FXML private ComboBox<FilterChoice<Double>> needleFilter;
  @FXML private Button resetFiltersButton;

  // ------------------------------------------------------------
  // Tabel
  // ------------------------------------------------------------
  @FXML private Button addYarnButton;
  @FXML private TextField searchField;
  @FXML private TableView<Yarn> yarnTable;
  @FXML private TableColumn<Yarn, Yarn> colorColumn;
  @FXML private TableColumn<Yarn, Yarn> weightColumn;
  @FXML private TableColumn<Yarn, Yarn> skeinsColumn;
  @FXML private TableColumn<Yarn, Yarn> materialColumn;
  @FXML private TableColumn<Yarn, Yarn> manufacturerColumn;
  @FXML private TableColumn<Yarn, Yarn> needleColumn;
  @FXML private TableColumn<Yarn, Yarn> washingColumn;
  @FXML private TableColumn<Yarn, Yarn> dyeLotColumn;

  // ------------------------------------------------------------
  // Tom-tilstande og bundlinje
  // ------------------------------------------------------------
  @FXML private TableColumn<Yarn, Yarn> fiberColumn;
  @FXML private TableColumn<Yarn, Yarn> actionsColumn;
  @FXML private VBox noYarnState;
  @FXML private VBox noMatchState;
  @FXML private Label weightSummaryLabel;

  // ------------------------------------------------------------
  // Controllerens data og tilstand
  // ------------------------------------------------------------
  @FXML private Label skeinsSummaryLabel;
  @FXML private Label shownCountLabel;
  private SortOption sort = SortOption.NONE;

  /**
   * Bruges til midlertidigt at deaktivere filter-listenerne,
   * når programmet selv ændrer værdierne i ComboBox-komponenterne.
   */
  private boolean updatingFilterSelections;

  /**
   * Controlleren oprettes af ControllerFactory.
   *
   * @param dataManager objektet, som giver adgang til garnbeholdningen
   */
  public YarnOverviewController(DataManager dataManager)
  {
    this.dataManager = dataManager;
  }

  /**
   * Indsætter valgmuligheder i en ComboBox og forsøger
   * at bevare den tidligere valgte værdi.
   * Metoden bruger en almindelig løkke i stedet for:
   * choices.stream()
   * .filter(...)
   * .findFirst()
   *
   * @param combo         ComboBox, som skal opdateres
   * @param choices       de nye valgmuligheder
   * @param selectedValue den tidligere valgte værdi
   * @return den værdi, som faktisk blev valgt
   */
  private static <T> T setFilterChoices(ComboBox<FilterChoice<T>> combo,
      List<FilterChoice<T>> choices, T selectedValue)
  {

    combo.setItems(FXCollections.observableArrayList(choices));

    /*
     * Første valg er altid "Alle".
     * Det bruges som standardvalg.
     */
    FilterChoice<T> selectedChoice = choices.get(0);

    /*
     * Gennemgå alle valg og find det valg,
     * hvis value svarer til selectedValue.
     */
    for (FilterChoice<T> choice : choices)
    {
      if (Objects.equals(choice.value(), selectedValue))
      {

        selectedChoice = choice;
        break;
      }
    }

    combo.setValue(selectedChoice);

    return selectedChoice.value();
  }

  /**
   * Vælger det første element i en ComboBox.
   * Første element er "Alle".
   */
  private static <T> void selectAll(ComboBox<FilterChoice<T>> combo)
  {

    if (combo.getItems().isEmpty())
    {
      return;
    }

    combo.setValue(combo.getItems().get(0));
  }

  /**
   * Kaldes automatisk af FXMLLoader, når alle @FXML-felter er sat.
   */
  @Override public void initialize(URL url, ResourceBundle resourceBundle)
  {
    setupColumns();
    setupFilterListeners();
    refresh();
  }

  // ============================================================
  // Handlere fra FXML
  // ============================================================

  /**
   * Opretter listeners til ComboBox-filtrene og søgefeltet.
   */
  private void setupFilterListeners()
  {

    // Farvefilter
    colorFilter.valueProperty()
        .addListener((observable, oldValue, newValue) -> {

          // Stop, hvis controlleren selv opdaterer ComboBoxen.
          if (updatingFilterSelections)
          {
            return;
          }

          if (newValue == null)
          {
            filter.setColor(null);
          }
          else
          {
            filter.setColor(newValue.value());
          }

          refreshTable();
        });

    // Materialefilter
    materialFilter.valueProperty()
        .addListener((observable, oldValue, newValue) -> {

          if (updatingFilterSelections)
          {
            return;
          }

          if (newValue == null)
          {
            filter.setMaterial(null);
          }
          else
          {
            filter.setMaterial(newValue.value());
          }

          refreshTable();
        });

    // Producentfilter
    manufacturerFilter.valueProperty()
        .addListener((observable, oldValue, newValue) -> {

          if (updatingFilterSelections)
          {
            return;
          }

          if (newValue == null)
          {
            filter.setManufacturer(null);
          }
          else
          {
            filter.setManufacturer(newValue.value());
          }

          refreshTable();
        });

    // Pindestørrelsesfilter
    needleFilter.valueProperty()
        .addListener((observable, oldValue, newValue) -> {

          if (updatingFilterSelections)
          {
            return;
          }

          if (newValue == null)
          {
            filter.setNeedleThickness(null);
          }
          else
          {
            filter.setNeedleThickness(newValue.value());
          }

          refreshTable();
        });

    // Søgefelt
    searchField.textProperty().addListener((observable, oldValue, newValue) -> {
      filter.setSearchText(newValue);
      refreshTable();
    });
  }

  /**
   * Kaldes, når oversigten vises, og når garnbeholdningen ændres.
   */
  public void refresh()
  {
    refreshFilterOptions();
    refreshTable();
  }

  /**
   * Åbner visningen, hvor brugeren kan tilføje nyt garn.
   */
  @FXML private void onAddYarn()
  {
    ViewManager.showView("AddYarn");
  }

  // ============================================================
  // Opsætning af TableView
  // ============================================================

  /**
   * Nulstiller de fire ComboBox-filtre.
   * Søgefeltet ryddes ikke, fordi det også var adfærden
   * i den oprindelige controller.
   */
  @FXML private void onResetFilters()
  {
    filter.reset();

    /*
     * Når setValue() kaldes på en ComboBox, aktiveres dens listener.
     * Derfor deaktiveres listenernes reaktion midlertidigt.
     */
    updatingFilterSelections = true;

    try
    {
      selectAll(colorFilter);
      selectAll(materialFilter);
      selectAll(manufacturerFilter);
      selectAll(needleFilter);
    }
    finally
    {
      updatingFilterSelections = false;
    }

    refreshTable();
  }

  /**
   * Reagerer på klik på en tabeloverskrift.
   * Overskriftens id skal være navnet på en SortField-værdi,
   * for eksempel COLOR, WEIGHT eller MATERIAL.
   */
  @FXML private void onSortHeaderClicked(MouseEvent event)
  {
    Node source = (Node) event.getSource();
    String id = source.getId();

    SortOption.SortField field = SortOption.SortField.valueOf(id);

    boolean ascending;

    if (sort.getField() == field)
    {
      // Samme kolonne: skift mellem stigende og faldende.
      ascending = !sort.isAscending();
    }
    else
    {
      // Ny kolonne: begynd med stigende sortering.
      ascending = true;
    }

    sort = new SortOption(field, ascending);

    refreshTable();
  }

  // ============================================================
  // Filtervalg
  // ============================================================

  /**
   * Opsætter cell value factories og cell factories.
   */
  private void setupColumns()
  {

    /*
     * Hver tabelcelle får hele Yarn-objektet.
     *
     * Cell factory-metoderne bestemmer derefter, hvilken del
     * af Yarn-objektet der skal vises i hver kolonne.
     */
    colorColumn.setCellValueFactory(
        cell -> new javafx.beans.property.SimpleObjectProperty<>(
            cell.getValue()));

    weightColumn.setCellValueFactory(
        cell -> new javafx.beans.property.SimpleObjectProperty<>(
            cell.getValue()));

    skeinsColumn.setCellValueFactory(
        cell -> new javafx.beans.property.SimpleObjectProperty<>(
            cell.getValue()));

    materialColumn.setCellValueFactory(
        cell -> new javafx.beans.property.SimpleObjectProperty<>(
            cell.getValue()));

    manufacturerColumn.setCellValueFactory(
        cell -> new javafx.beans.property.SimpleObjectProperty<>(
            cell.getValue()));

    needleColumn.setCellValueFactory(
        cell -> new javafx.beans.property.SimpleObjectProperty<>(
            cell.getValue()));

    washingColumn.setCellValueFactory(
        cell -> new javafx.beans.property.SimpleObjectProperty<>(
            cell.getValue()));

    dyeLotColumn.setCellValueFactory(
        cell -> new javafx.beans.property.SimpleObjectProperty<>(
            cell.getValue()));

    fiberColumn.setCellValueFactory(
        cell -> new javafx.beans.property.SimpleObjectProperty<>(
            cell.getValue()));

    actionsColumn.setCellValueFactory(
        cell -> new javafx.beans.property.SimpleObjectProperty<>(
            cell.getValue()));

    // --------------------------------------------------------
    // Farvekolonne
    // --------------------------------------------------------

    colorColumn.setCellFactory(column -> yarnCell(yarn -> {
      HBox box = new HBox(6);
      box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

      URL iconUrl = getClass().getResource(
          "/images/" + yarn.getColor().getIconName() + ".png");

      if (iconUrl == null)
      {
        throw new IllegalStateException(
            "Mangler farveikon til: " + yarn.getColor().getIconName());
      }

      Image image = new Image(iconUrl.toExternalForm());
      ImageView icon = new ImageView(image);

      icon.setFitHeight(20);
      icon.setFitWidth(20);
      icon.setPreserveRatio(true);

      Label label = new Label(yarn.getColor().getLabel());

      box.getChildren().addAll(icon, label);

      return box;
    }));

    // --------------------------------------------------------
    // Vægtkolonne
    // --------------------------------------------------------

    weightColumn.setCellFactory(column -> yarnCell(yarn -> {
      String text = NumberText.grouped(yarn.getWeight()) + " g";

      return new Label(text);
    }));

    // --------------------------------------------------------
    // Antal nøgler
    // --------------------------------------------------------

    skeinsColumn.setCellFactory(column -> yarnCell(yarn -> {
      String text = Integer.toString(yarn.getNumberOfSkeins());

      return new Label(text);
    }));

    // --------------------------------------------------------
    // Materiale
    // --------------------------------------------------------

    materialColumn.setCellFactory(column -> yarnCell(yarn -> {
      String text = yarn.getMaterial().getLabel();

      return new Label(text);
    }));

    // --------------------------------------------------------
    // Producent
    // --------------------------------------------------------

    manufacturerColumn.setCellFactory(column -> yarnCell(yarn -> {
      String manufacturer = yarn.getManufacturer();

      if (manufacturer == null)
      {
        return new Label("–");
      }

      return new Label(manufacturer);
    }));

    // --------------------------------------------------------
    // Pindestørrelse
    // --------------------------------------------------------

    needleColumn.setCellFactory(column -> yarnCell(yarn -> {
      Double needle = yarn.getRecommendedNeedleThickness();

      if (needle == null)
      {
        return new Label("–");
      }

      return new Label(NumberText.plainExact(needle));
    }));

    // --------------------------------------------------------
    // Vaskeanvisning
    // --------------------------------------------------------

    washingColumn.setCellFactory(column -> yarnCell(yarn -> {
      if (yarn.getWashingInstruction() == null)
      {
        return new Label("–");
      }

      String iconName = yarn.getWashingInstruction().getIconName();

      URL iconUrl = getClass().getResource("/images/" + iconName + ".png");

      if (iconUrl == null)
      {
        throw new IllegalStateException(
            "Mangler vaskeikon: /images/" + iconName + ".png");
      }

      Image image = new Image(iconUrl.toExternalForm());
      ImageView icon = new ImageView(image);

      icon.setFitHeight(24);
      icon.setFitWidth(24);
      icon.setPreserveRatio(true);

      return icon;
    }));

    // --------------------------------------------------------
    // Indfarvningsnummer
    // --------------------------------------------------------

    dyeLotColumn.setCellFactory(column -> yarnCell(yarn -> {
      String dyeLot = yarn.getDyeLotNumber();

      if (dyeLot == null)
      {
        return new Label("–");
      }

      return new Label(dyeLot);
    }));

    // --------------------------------------------------------
    // Fibersammensætning
    // --------------------------------------------------------

    fiberColumn.setCellFactory(column -> yarnCell(yarn -> {
      String fiberComposition = yarn.getFiberComposition();

      if (fiberComposition == null)
      {
        return new Label("–");
      }

      return new Label(fiberComposition);
    }));

    // --------------------------------------------------------
    // Handlingsknapper
    // --------------------------------------------------------

    actionsColumn.setCellFactory(column -> new TableCell<>()
    {

      @Override protected void updateItem(Yarn yarn, boolean empty)
      {
        super.updateItem(yarn, empty);

        setText(null);

        if (empty || yarn == null)
        {
          setGraphic(null);
          return;
        }

        Button editButton = createActionButton("edit.png", "Rediger garn",
            selectedYarn -> editYarn(selectedYarn), yarn);

        Button deleteButton = createActionButton("delete.png", "Slet garn",
            selectedYarn -> deleteYarn(selectedYarn), yarn);

        HBox actions = new HBox(2, editButton, deleteButton);

        actions.setAlignment(javafx.geometry.Pos.CENTER);

        setGraphic(actions);
      }
    });
  }

  /**
   * Opretter en knap med ikon til en tabelrække.
   *
   * @param iconName       filnavnet på ikonet
   * @param accessibleText tekst til skærmlæsere
   * @param action         handlingen, som skal udføres
   * @param yarn           garnobjektet fra den aktuelle række
   * @return den færdige knap
   */
  private Button createActionButton(String iconName, String accessibleText,
      Consumer<Yarn> action, Yarn yarn)
  {

    URL iconUrl = getClass().getResource("/images/" + iconName);

    if (iconUrl == null)
    {
      throw new IllegalStateException("Mangler tabelikon: /images/" + iconName);
    }

    Image image = new Image(iconUrl.toExternalForm());
    ImageView icon = new ImageView(image);

    icon.setFitWidth(16);
    icon.setFitHeight(16);
    icon.setPreserveRatio(true);
    icon.setSmooth(true);

    Button button = new Button();

    button.setGraphic(icon);
    button.setAccessibleText(accessibleText);
    button.getStyleClass().add("row-action-button");

    button.setMinSize(26, 26);
    button.setPrefSize(26, 26);
    button.setMaxSize(26, 26);

    button.setOnAction(event -> action.accept(yarn));

    return button;
  }

  /**
   * Genopbygger valgmulighederne i de fire ComboBox-filtre.
   * Der bruges almindelige løkker i stedet for Streams.
   */
  private void refreshFilterOptions()
  {
    List<Yarn> yarns = dataManager.getAllYarns();

    List<String> manufacturers = findManufacturers(yarns);

    List<Double> needles = findNeedleThicknesses(yarns);

    List<FilterChoice<YarnColor>> colors = createColorChoices();

    List<FilterChoice<Material>> materials = createMaterialChoices();

    List<FilterChoice<String>> manufacturerChoices = createManufacturerChoices(
        manufacturers);

    List<FilterChoice<Double>> needleChoices = createNeedleChoices(needles);

    /*
     * setValue() udløser ComboBox-listenerne.
     * Derfor sættes flaget under opdateringen.
     */
    updatingFilterSelections = true;

    try
    {
      YarnColor selectedColor = setFilterChoices(colorFilter, colors,
          filter.getColor());

      Material selectedMaterial = setFilterChoices(materialFilter, materials,
          filter.getMaterial());

      String selectedManufacturer = setFilterChoices(manufacturerFilter,
          manufacturerChoices, filter.getManufacturer());

      Double selectedNeedle = setFilterChoices(needleFilter, needleChoices,
          filter.getNeedleThickness());

      /*
       * Hvis en tidligere valgt værdi ikke længere findes,
       * vælger setFilterChoices() "Alle".
       *
       * Derfor opdateres YarnFilter med den værdi,
       * som faktisk endte med at blive valgt.
       */
      filter.setColor(selectedColor);
      filter.setMaterial(selectedMaterial);
      filter.setManufacturer(selectedManufacturer);
      filter.setNeedleThickness(selectedNeedle);

    }
    finally
    {
      updatingFilterSelections = false;
    }
  }

  /**
   * Finder alle forskellige producenter i garnbeholdningen.
   * Null-værdier og tomme tekster ignoreres.
   * Resultatet sorteres alfabetisk uden forskel på
   * store og små bogstaver.
   */
  private List<String> findManufacturers(List<Yarn> yarns)
  {
    List<String> manufacturers = new ArrayList<>();

    for (Yarn yarn : yarns)
    {
      String manufacturer = yarn.getManufacturer();

      if (manufacturer == null)
      {
        continue;
      }

      if (manufacturer.isBlank())
      {
        continue;
      }

      if (!containsManufacturer(manufacturers, manufacturer))
      {

        manufacturers.add(manufacturer);
      }
    }

    manufacturers.sort(String.CASE_INSENSITIVE_ORDER);

    return manufacturers;
  }

  /**
   * Undersøger, om en producent allerede findes i listen.
   * Sammenligningen ignorerer store og små bogstaver.
   */
  private boolean containsManufacturer(List<String> manufacturers,
      String manufacturerToFind)
  {

    for (String existingManufacturer : manufacturers)
    {
      if (existingManufacturer.equalsIgnoreCase(manufacturerToFind))
      {

        return true;
      }
    }

    return false;
  }

  /**
   * Finder alle forskellige pindestørrelser.
   * Null-værdier ignoreres, dubletter fjernes,
   * og resultatet sorteres stigende.
   */
  private List<Double> findNeedleThicknesses(List<Yarn> yarns)
  {

    List<Double> needles = new ArrayList<>();

    for (Yarn yarn : yarns)
    {
      Double needle = yarn.getRecommendedNeedleThickness();

      if (needle == null)
      {
        continue;
      }

      if (!needles.contains(needle))
      {
        needles.add(needle);
      }
    }

    needles.sort(Comparator.naturalOrder());

    return needles;
  }

  /**
   * Opretter valgene til farvefilteret.
   */
  private List<FilterChoice<YarnColor>> createColorChoices()
  {
    List<FilterChoice<YarnColor>> choices = new ArrayList<>();

    choices.add(new FilterChoice<>("Alle", null));

    YarnColor[] colors = YarnColor.values();

    for (YarnColor color : colors)
    {
      FilterChoice<YarnColor> choice = new FilterChoice<>(color.getLabel(),
          color);

      choices.add(choice);
    }

    return choices;
  }

  /**
   * Opretter valgene til materialefilteret.
   */
  private List<FilterChoice<Material>> createMaterialChoices()
  {
    List<FilterChoice<Material>> choices = new ArrayList<>();

    choices.add(new FilterChoice<>("Alle", null));

    Material[] materials = Material.values();

    for (Material material : materials)
    {
      FilterChoice<Material> choice = new FilterChoice<>(material.getLabel(),
          material);

      choices.add(choice);
    }

    return choices;
  }

  /**
   * Opretter valgene til producentfilteret.
   */
  private List<FilterChoice<String>> createManufacturerChoices(
      List<String> manufacturers)
  {

    List<FilterChoice<String>> choices = new ArrayList<>();

    choices.add(new FilterChoice<>("Alle", null));

    for (String manufacturer : manufacturers)
    {
      FilterChoice<String> choice = new FilterChoice<>(manufacturer,
          manufacturer);

      choices.add(choice);
    }

    return choices;
  }

  /**
   * Opretter valgene til pindestørrelsesfilteret.
   */
  private List<FilterChoice<Double>> createNeedleChoices(List<Double> needles)
  {

    List<FilterChoice<Double>> choices = new ArrayList<>();

    choices.add(new FilterChoice<>("Alle", null));

    for (Double needle : needles)
    {
      String label = NumberText.plainExact(needle);

      FilterChoice<Double> choice = new FilterChoice<>(label, needle);

      choices.add(choice);
    }

    return choices;
  }

  // ============================================================
  // Filtrering og tabelopdatering
  // ============================================================

  /**
   * Henter garn, filtrerer det, sorterer resultatet,
   * opdaterer tabellen og beregner summer.
   * Der anvendes ingen Streams.
   */
  private void refreshTable()
  {
    List<Yarn> all = dataManager.getAllYarns();

    List<Yarn> visible = new ArrayList<>();

    /*
     * Erstatning for:
     *
     * all.stream()
     *    .filter(filter::matches)
     *    .collect(Collectors.toList());
     */
    for (Yarn yarn : all)
    {
      boolean matches = filter.matches(yarn);

      if (matches)
      {
        visible.add(yarn);
      }
    }

    /*
     * Sorteringen bruger stadig en Comparator,
     * men den anvender ikke Streams.
     */
    visible.sort(sort.comparator());

    yarnTable.setItems(FXCollections.observableArrayList(visible));

    updateEmptyStates(all, visible);
    updateSummary(all, visible);
  }

  /**
   * Viser enten:
   * 1. tabellen,
   * 2. beskeden om tom beholdning eller
   * 3. beskeden om ingen matchende resultater.
   */
  private void updateEmptyStates(List<Yarn> all, List<Yarn> visible)
  {

    boolean emptyInventory = all.isEmpty();

    boolean noMatches = !emptyInventory && visible.isEmpty();

    boolean showTable = !emptyInventory && !noMatches;

    yarnTable.setVisible(showTable);
    yarnTable.setManaged(showTable);

    noYarnState.setVisible(emptyInventory);
    noYarnState.setManaged(emptyInventory);

    noMatchState.setVisible(noMatches);
    noMatchState.setManaged(noMatches);
  }

  /**
   * Beregner samlet vægt og samlet antal nøgler
   * med en almindelig løkke.
   */
  private void updateSummary(List<Yarn> all, List<Yarn> visible)
  {

    double totalWeight = 0.0;
    int totalSkeins = 0;

    /*
     * Erstatning for:
     *
     * visible.stream()
     *        .mapToDouble(Yarn::getWeight)
     *        .sum();
     *
     * og:
     *
     * visible.stream()
     *        .mapToInt(Yarn::getNumberOfSkeins)
     *        .sum();
     */
    for (Yarn yarn : visible)
    {
      totalWeight += yarn.getWeight();
      totalSkeins += yarn.getNumberOfSkeins();
    }

    weightSummaryLabel.setText(
        "Samlet vægt: " + NumberText.grouped(totalWeight) + " g");

    skeinsSummaryLabel.setText("Antal nøgler: " + totalSkeins);

    if (filter.isNarrowing())
    {
      shownCountLabel.setText(
          "Viser " + visible.size() + " af " + all.size() + " garn");
    }
    else
    {
      shownCountLabel.setText(all.size() + " garn");
    }
  }

  // ============================================================
  // Redigering og sletning
  // ============================================================

  /**
   * Åbner redigeringsvisningen for det valgte garn.
   */
  private void editYarn(Yarn yarn)
  {
    ViewManager.showEdit(yarn);
  }

  /**
   * Viser en bekræftelsesdialog før sletning.
   */
  private void deleteYarn(Yarn yarn)
  {
    ViewManager.showConfirmDelete(yarn, () -> {
      try
      {
        dataManager.deleteYarn(yarn);
        refresh();
      }
      catch (DataStorageException exception)
      {
        ViewManager.showStorageError(exception);
      }
    });
  }

  // ============================================================
  // Generel TableCell-hjælpemetode
  // ============================================================

  /**
   * Opretter en TableCell, som kan vise et JavaFX Node-objekt.
   * Eksempler på Node:
   * - Label
   * - ImageView
   * - HBox
   */
  private TableCell<Yarn, Yarn> yarnCell(Function<Yarn, Node> renderer)
  {

    return new TableCell<>()
    {

      @Override protected void updateItem(Yarn yarn, boolean empty)
      {

        super.updateItem(yarn, empty);

        if (empty || yarn == null)
        {
          setGraphic(null);
        }
        else
        {
          Node graphic = renderer.apply(yarn);

          setGraphic(graphic);
        }
      }
    };
  }

  // ============================================================
  // FilterChoice
  // ============================================================

  /**
   * Forbinder den tekst, som brugeren ser,
   * med den værdi, programmet bruger.
   * Eksempel:
   * label = "Rød"
   * value = YarnColor.RED
   * Valget "Alle" har value = null.
   */
  private record FilterChoice<T>(String label, T value)
  {

    /**
     * JavaFX ComboBox bruger som standard toString()
     * til at bestemme, hvilken tekst der vises.
     */
    @Override public String toString()
    {
      return label;
    }
  }
}