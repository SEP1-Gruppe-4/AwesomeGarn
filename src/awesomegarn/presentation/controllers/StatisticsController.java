package awesomegarn.presentation.controllers;

import awesomegarn.domain.Material;
import awesomegarn.domain.Statistics;
import awesomegarn.presentation.core.NumberText;
import awesomegarn.presentation.core.StatisticsCalculator;
import awesomegarn.persistence.DataManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller til Statistics.fxml (FK-12, US-09): samlet antal nøgler, samlet vægt og garntyper pr. primær fiber.
 * Der er to kort ("Antal nøgler brugt" er udeladt).
 */
public class StatisticsController implements Initializable {

    @FXML private Label totalSkeinsLabel;
    @FXML private Label totalWeightLabel;
    @FXML private VBox fiberPanel;
    @FXML private PieChart fiberChart;
    @FXML private Label donutCountLabel;
    @FXML private Label primaryFiberLabel;
    @FXML private GridPane materialGrid;
    @FXML private VBox emptyState;

    private final DataManager dataManager;
    private final StatisticsCalculator statisticsCalculator = new StatisticsCalculator();

    /** Oprettes af ControllerFactory. */
    public StatisticsController(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    /** Opdaterer statistikken, når FXML'en er indlæst. */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        refresh();
    }

    /**
     * Henter dataManager.getAllYarns(), beregner statistikken (StatisticsCalculator) og opdaterer visningen:
     * tallene i kortene, cirkeldiagrammet (farve pr. materiale: Material.getChartColor()), "Primær fiber: X (n%)"
     * og én række pr. materiale i materialGrid. Tom beholdning: skjul fiberPanel og vis emptyState.
     */
    public void refresh() {
        // Hent de seneste data og beregn statistikken på ny, hver gang siden vises.
        Statistics statistics = statisticsCalculator.calculate(dataManager.getAllYarns());

        totalSkeinsLabel.setText(String.valueOf(statistics.getTotalSkeins()));
        totalWeightLabel.setText(NumberText.grouped(statistics.getTotalWeight()) + " g");

        boolean empty = statistics.getTotalYarnTypes() == 0;
        fiberPanel.setVisible(!empty);
        fiberPanel.setManaged(!empty);
        emptyState.setVisible(empty);
        emptyState.setManaged(empty);

        if (empty) {
            fiberChart.getData().clear();
            materialGrid.getChildren().removeIf(node ->
                GridPane.getRowIndex(node) != null && GridPane.getRowIndex(node) > 0);
            primaryFiberLabel.setText("Primær fiber: -");
            donutCountLabel.setText("0");
            return;
        }

        // Fyld cirkeldiagrammet og tilføj materiale-farven på hver slice.
        fiberChart.getData().clear();
        for (Statistics.MaterialStat materialStat : statistics.getMaterialStats()) {
            PieChart.Data slice = new PieChart.Data(
                materialStat.getMaterial().getLabel(),
                materialStat.getYarnTypes());
            fiberChart.getData().add(slice);

            String chartColor = materialStat.getMaterial().getChartColor();
            Runnable applySliceColor = () -> {
                if (slice.getNode() != null) {
                    slice.getNode().setStyle("-fx-pie-color: " + chartColor + ";");
                }
            };
            slice.nodeProperty().addListener((observable, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-pie-color: " + chartColor + ";");
                }
            });
            applySliceColor.run();
        }

        donutCountLabel.setText(String.valueOf(statistics.getTotalYarnTypes()));

        Statistics.MaterialStat mostCommon = statistics.getMostCommon();
        if (mostCommon != null) {
            primaryFiberLabel.setText("Primær fiber: "
                + mostCommon.getMaterial().getLabel()
                + " (" + NumberText.plain(mostCommon.getPercent()) + "%)");
        }

        // Behold overskriftens række og opret en ny række for hvert materiale.
        materialGrid.getChildren().removeIf(node ->
            GridPane.getRowIndex(node) != null && GridPane.getRowIndex(node) > 0);

        int row = 1;
        for (Statistics.MaterialStat materialStat : statistics.getMaterialStats()) {
            Material material = materialStat.getMaterial();

            Label name = new Label(material.getLabel());
            name.setMaxWidth(Double.MAX_VALUE);
            name.getStyleClass().add("fiber-cell");

            Label yarnTypes = new Label(String.valueOf(materialStat.getYarnTypes()));
            yarnTypes.setMaxWidth(Double.MAX_VALUE);
            yarnTypes.getStyleClass().addAll("fiber-cell", "fiber-cell-center");

            Label skeins = new Label(String.valueOf(materialStat.getSkeins()));
            skeins.setMaxWidth(Double.MAX_VALUE);
            skeins.getStyleClass().addAll("fiber-cell", "fiber-cell-center");

            materialGrid.add(name, 0, row);
            materialGrid.add(yarnTypes, 1, row);
            materialGrid.add(skeins, 2, row);
            row++;
        }
    }
}
