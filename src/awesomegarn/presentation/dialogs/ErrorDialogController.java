package awesomegarn.presentation.dialogs;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

/** Controller til ErrorDialog.fxml: generisk fejldialog (registreringsfejl, lagringsfejl, indlæsningsfejl). */
public class ErrorDialogController {

    @FXML private Label titleLabel;
    @FXML private Label introLabel;
    @FXML private VBox messagesBox;
    @FXML private Button okButton;

    private Runnable onClose;

    /** Sætter teksterne og fylder messagesBox med én Label pr. besked (CSS-klasse error-text). Ingen beskeder: skjul messagesBox. */
    public void setup(String title, String intro, List<String> messages, String buttonText, Runnable onClose) {
        this.onClose = onClose;

        titleLabel.setText(title);
        introLabel.setText(intro);
        okButton.setText(buttonText);

        messagesBox.getChildren().clear();
        for (String message : messages) {
            Label label = new Label(message);
            label.setWrapText(true);
            label.getStyleClass().add("error-text");
            messagesBox.getChildren().add(label);
        }

        boolean hasMessages = !messages.isEmpty();
        messagesBox.setVisible(hasMessages);
        messagesBox.setManaged(hasMessages);
    }

    /** Lukker fejldialogen ved at afvikle den handling, som blev givet til {@link #setup}. */
    @FXML
    private void onClose() {
        onClose.run();
    }
}
