package awesomegarn.presentation.statistics;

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
import javafx.scene.layout.VBox;

/** Viser samlet beholdningsstatistik fordelt på materialer. */
public class StatisticsController
{
    @FXML private Label totalSkeinsLabel;
    @FXML private Label totalWeightLabel;
    @FXML private VBox fiberPanel;
    @FXML private PieChart fiberChart;
    @FXML private Label donutCountLabel;
    @FXML private Label primaryFiberLabel;
    @FXML private GridPane materialGrid;
    @FXML private VBox emptyState;

    private final DataManager dataManager;

    /** Opretter controlleren med den dataadgang, der bruges til at hente beholdningen. */
    public StatisticsController(DataManager dataManager)
    {
        this.dataManager = dataManager;
    }

    /** Beregner statistik på ny og opdaterer alle tal, diagrammer og tom-tilstande. */
    public void refresh()
    {
        InventoryStatistics statistics;

        try
        {
            statistics = InventoryStatistics.calculate(
                dataManager.getAllYarns());
        }
        catch (DataStorageException e)
        {
            ViewManager.showStorageError(e);
            return;
        }

        updateTotals(statistics);
        updateEmptyState(statistics.getTotalYarnTypes() == 0);
        updatePieChart(statistics);
        updateMaterialGrid(statistics);
    }

    /** Viser samlet antal nøgler og vægt fra den beregnede statistik. */
    private void updateTotals(InventoryStatistics statistics)
    {
        totalSkeinsLabel.setText(
            String.valueOf(statistics.getTotalSkeins()));

        totalWeightLabel.setText(
            NumberFormatter.grouped(statistics.getTotalWeight()) + " g");
    }

    /** Skifter mellem materialepanelet og tom-tilstanden afhængigt af beholdningen. */
    private void updateEmptyState(boolean empty)
    {
        fiberPanel.setVisible(!empty);
        fiberPanel.setManaged(!empty);

        emptyState.setVisible(empty);
        emptyState.setManaged(empty);
    }

    /** Opdaterer cirkeldiagrammet og fremhæver det mest udbredte materiale. */
    private void updatePieChart(InventoryStatistics statistics)
    {
        fiberChart.getData().clear();

        for (PerMaterialStatistics materialStatistics : statistics.getMaterialStats())
        {
            PieChart.Data slice = new PieChart.Data(
                materialStatistics.getMaterial().getLabel(),
                materialStatistics.getYarnTypes());

            fiberChart.getData().add(slice);

            String chartColor = materialStatistics.getMaterial().getChartColor();

            if (slice.getNode() != null)
            {
                slice.getNode().setStyle("-fx-pie-color: " + chartColor + ";");
            }

            slice.nodeProperty().addListener((observable, oldNode, newNode) -> {
                if (newNode != null)
                {
                    newNode.setStyle("-fx-pie-color: " + chartColor + ";");
                }
            });
        }

        donutCountLabel.setText(
            String.valueOf(statistics.getTotalYarnTypes()));

        PerMaterialStatistics mostCommon = statistics.getMostCommon();

        if (mostCommon != null)
        {
            primaryFiberLabel.setText("Primær fiber: "
                + mostCommon.getMaterial().getLabel()
                + " (" + NumberFormatter.plain(mostCommon.getPercent()) + "%)");
        }
        else
        {
            primaryFiberLabel.setText("Primær fiber: -");
        }
    }

    /** Genopbygger materialetabellens datarækker uden at fjerne dens overskrift. */
    private void updateMaterialGrid(InventoryStatistics statistics)
    {
        // Fjern tidligere rækker, men behold overskriften.
        materialGrid.getChildren().removeIf(node ->
            GridPane.getRowIndex(node) != null
                && GridPane.getRowIndex(node) > 0);

        int row = 1;

        for (PerMaterialStatistics materialStatistics : statistics.getMaterialStats())
        {
            Material material = materialStatistics.getMaterial();

            Label name = new Label(material.getLabel());
            name.setMaxWidth(Double.MAX_VALUE);
            name.getStyleClass().add("fiber-cell");

            Label yarnTypes = new Label(
                String.valueOf(materialStatistics.getYarnTypes()));
            yarnTypes.setMaxWidth(Double.MAX_VALUE);
            yarnTypes.getStyleClass().addAll("fiber-cell", "fiber-cell-center");

            Label skeins = new Label(
                String.valueOf(materialStatistics.getSkeins()));
            skeins.setMaxWidth(Double.MAX_VALUE);
            skeins.getStyleClass().addAll("fiber-cell", "fiber-cell-center");

            materialGrid.add(name, 0, row);
            materialGrid.add(yarnTypes, 1, row);
            materialGrid.add(skeins, 2, row);

            row++;
        }
    }
}