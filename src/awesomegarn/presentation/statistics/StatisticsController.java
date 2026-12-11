
package awesomegarn.presentation.statistics;

import javafx.scene.image.ImageView;
import javafx.scene.effect.ColorAdjust;
import awesomegarn.domain.Material;
import awesomegarn.domain.statistics.InventoryStatistics;
import awesomegarn.domain.statistics.PerMaterialStatistics;
import awesomegarn.persistence.DataManager;
import awesomegarn.persistence.DataStorageException;
import awesomegarn.presentation.core.NumberFormatter;
import awesomegarn.presentation.core.ViewManager;

import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;

/**
 * Viser samlet beholdningsstatistik fordelt på materialer.
 */
public class StatisticsController {

    @FXML private Label totalSkeinsLabel;
    @FXML private Label totalWeightLabel;
    @FXML private ImageView totalSkeinsIcon;
    @FXML private ImageView totalWeightIcon;
    @FXML private VBox fiberPanel;
    @FXML private PieChart fiberChart;
    @FXML private Label donutCountLabel;
    @FXML private Label primaryFiberLabel;
    @FXML private GridPane materialGrid;
    @FXML private VBox emptyState;

    private final DataManager dataManager;

    /*
     * Farverne bruges udelukkende til statistik.
     * De er uafhængige af garnnøglernes faktiske farver.
     */
    private static final String[] STATISTICS_COLORS = {
        "#55A9D0", // Blå
        "#8FA78A", // Grøn
        "#B49ACB", // Lilla
        "#D9A76C", // Sand
        "#8C9BA6"  // Gråblå
    };

    private static final Map<String, String> MATERIAL_COLORS =
        createMaterialColors();

    public StatisticsController(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    @FXML
    private void initialize() {
        // Gør ikonerne sorte
        ColorAdjust blackEffect = new ColorAdjust();
        blackEffect.setHue(0);
        blackEffect.setSaturation(0);
        blackEffect.setBrightness(-1);

        totalSkeinsIcon.setEffect(blackEffect);
        totalWeightIcon.setEffect(blackEffect);

        // Fjern procentetiketter fra donutdiagrammet
        fiberChart.setLabelsVisible(false);
    }

    /**
     * Opretter en fast farvetildeling til fibertyperne.
     */
    private static Map<String, String> createMaterialColors() {

        Map<String, String> colors = new HashMap<>();

        colors.put("uld", "#55A9D0");
        colors.put("polyester", "#8FA78A");
        colors.put("akryl", "#B49ACB");
        colors.put("bomuld", "#D9A76C");

        return colors;
    }

    /**
     * Henter en neutral statistikfarve til et materiale.
     */
    private String getStatisticsColor(Material material, int index) {

        String name = material.getLabel().trim().toLowerCase();

        String color = MATERIAL_COLORS.get(name);

        if (color != null) {
            return color;
        }

        return STATISTICS_COLORS[index % STATISTICS_COLORS.length];
    }

    /**
     * Opdaterer alle statistiske oplysninger.
     */
    public void refresh() {

        InventoryStatistics statistics;

        try {
            statistics = InventoryStatistics.calculate(
                dataManager.getAllYarns()
            );

        } catch (DataStorageException e) {

            ViewManager.showStorageError(e);
            return;
        }

        updateTotals(statistics);

        updateEmptyState(
            statistics.getTotalYarnTypes() == 0
        );

        updatePieChart(statistics);
        updateMaterialGrid(statistics);
    }

    /**
     * Opdaterer de to statistikbokse.
     */
    private void updateTotals(InventoryStatistics statistics) {

        totalSkeinsLabel.setText(
            String.valueOf(statistics.getTotalSkeins())
        );

        totalWeightLabel.setText(
            NumberFormatter.grouped(
                statistics.getTotalWeight()
            ) + " g"
        );
    }

    /**
     * Viser eller skjuler tom-tilstanden.
     */
    private void updateEmptyState(boolean empty) {

        fiberPanel.setVisible(!empty);
        fiberPanel.setManaged(!empty);

        emptyState.setVisible(empty);
        emptyState.setManaged(empty);
    }

    /**
     * Opdaterer donutdiagrammet.
     */
    private void updatePieChart(InventoryStatistics statistics) {

        fiberChart.getData().clear();

        int total = statistics.getTotalYarnTypes();

        if (total == 0) {
            donutCountLabel.setText("0");
            primaryFiberLabel.setText("Primær fiber: –");
            return;
        }

        int index = 0;

        for (PerMaterialStatistics materialStatistics
            : statistics.getMaterialStats()) {

            Material material = materialStatistics.getMaterial();

            int yarnTypes = materialStatistics.getYarnTypes();

            String color = getStatisticsColor(material, index);

            // Beregn procentfordelingen.
            int percentage = (int) Math.round(
                yarnTypes * 100.0 / total
            );

            // Procenten vises som diagrammets label.
            PieChart.Data slice = new PieChart.Data(
                percentage + "%",
                yarnTypes
            );

            fiberChart.getData().add(slice);

            // Tildel den neutrale statistikfarve.
            slice.nodeProperty().addListener(
                (observable, oldNode, newNode) -> {

                    if (newNode != null) {
                        newNode.setStyle(
                            "-fx-pie-color: " + color + ";"
                        );
                    }
                }
            );

            if (slice.getNode() != null) {
                slice.getNode().setStyle(
                    "-fx-pie-color: " + color + ";"
                );
            }

            index++;
        }

        donutCountLabel.setText(
            String.valueOf(total)
        );

        updatePrimaryFiber(statistics);
    }

    /**
     * Fremhæver den mest udbredte primære fiber.
     */
    private void updatePrimaryFiber(
        InventoryStatistics statistics) {

        PerMaterialStatistics mostCommon =
            statistics.getMostCommon();

        if (mostCommon != null) {

            primaryFiberLabel.setText(
                "Primær fiber: "
                    + mostCommon.getMaterial().getLabel()
                    + " ("
                    + NumberFormatter.plain(
                    mostCommon.getPercent()
                )
                    + "%)"
            );

        } else {

            primaryFiberLabel.setText("Primær fiber: –");
        }
    }

    /**
     * Genopbygger fibertabellen.
     */
    private void updateMaterialGrid(
        InventoryStatistics statistics) {

        // Fjern alle tidligere datarækker.
        materialGrid.getChildren().removeIf(node ->
            GridPane.getRowIndex(node) != null
                && GridPane.getRowIndex(node) > 0
        );

        int row = 1;
        int index = 0;

        for (PerMaterialStatistics materialStatistics
            : statistics.getMaterialStats()) {

            Material material = materialStatistics.getMaterial();

            String color = getStatisticsColor(material, index);

            // Farvet markering.
            Region colorMarker = new Region();

            colorMarker.getStyleClass().add("fiber-color-marker");

            colorMarker.setMinSize(32, 24);
            colorMarker.setPrefSize(32, 24);
            colorMarker.setMaxSize(32, 24);

            colorMarker.setStyle(
                "-fx-background-color: " + color + ";"
            );

            // Materialets navn.
            Label name = new Label(material.getLabel());

            name.setMaxWidth(Double.MAX_VALUE);

            name.getStyleClass().add("fiber-cell");

            HBox nameContainer = new HBox(
                12,
                colorMarker,
                name
            );

            nameContainer.setAlignment(
                javafx.geometry.Pos.CENTER_LEFT
            );

            // Antal garntyper.
            Label yarnTypes = new Label(
                String.valueOf(
                    materialStatistics.getYarnTypes()
                )
            );

            yarnTypes.setMaxWidth(Double.MAX_VALUE);

            yarnTypes.getStyleClass().addAll(
                "fiber-cell",
                "fiber-cell-center"
            );

            // Antal nøgler.
            Label skeins = new Label(
                String.valueOf(
                    materialStatistics.getSkeins()
                )
            );

            skeins.setMaxWidth(Double.MAX_VALUE);

            skeins.getStyleClass().addAll(
                "fiber-cell",
                "fiber-cell-center"
            );

            // Tilføj rækkerne.
            materialGrid.add(nameContainer, 0, row);
            materialGrid.add(yarnTypes, 1, row);
            materialGrid.add(skeins, 2, row);

            row++;
            index++;
        }
    }
}
