package awesomegarn.presentation.shell;

import awesomegarn.presentation.core.ViewManager;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.layout.StackPane;

public class MainViewController
{
    @FXML private Tab overviewTab;
    @FXML private Tab statisticsTab;
    @FXML private StackPane overlayLayer;

    @FXML
    private void initialize()
    {
        statisticsTab.setOnSelectionChanged(event -> {
            if (statisticsTab.isSelected())
            {
                ViewManager.refreshStatistics()
;            }
        });
    }

    public void setContent(Node content, String viewName) {
        switch (viewName)
        {
            case "YarnOverview" -> overviewTab.setContent(content);
            case "Statistics" -> statisticsTab.setContent(content);
            default -> throw new IllegalArgumentException(
                "Unknown view: " + viewName);
        }
    }

    public void showOverlay(Node dialog) {
        overlayLayer.getChildren().add(dialog);
        overlayLayer.setManaged(true);
        overlayLayer.setVisible(true);
    }

    public void closeOverlay() {
        if (!overlayLayer.getChildren().isEmpty())
        {
            overlayLayer.getChildren().removeLast();
        }

        if (overlayLayer.getChildren().isEmpty())
        {
            overlayLayer.setVisible(false);
            overlayLayer.setManaged(false);
        }
    }
}
