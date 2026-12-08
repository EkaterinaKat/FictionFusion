package org.katyshevtseva.fictionfusion.view.games;

import com.katyshevtseva.fx.FxUtils;
import com.katyshevtseva.fx.windowbuilder.FxController;
import com.katyshevtseva.general.NoArgsKnob;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import org.katyshevtseva.fictionfusion.core.games.LogService;
import org.katyshevtseva.fictionfusion.core.games.model.Log;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;

import java.util.Date;

public class LogDialogController implements FxController {
    private final Log existing;
    private final NoArgsKnob onSaveKnob;

    @FXML
    private ComboBox<SteamGame> gameComboBox;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextField minutesTextField;
    @FXML
    private TextArea commentTextArea;
    @FXML
    private Button steamMinutesButton;
    @FXML
    private Button steamDateButton;
    @FXML
    private Button saveButton;

    public LogDialogController(Log existing, NoArgsKnob onSaveKnob) {
        this.existing = existing;
        this.onSaveKnob = onSaveKnob;
    }

    @FXML
    private void initialize() {
        gameComboBox.setConverter(new StringConverter<SteamGame>() {
            @Override
            public String toString(SteamGame game) {
                return game == null ? "" : game.getTitle();
            }

            @Override
            public SteamGame fromString(String string) {
                return null;
            }
        });
        gameComboBox.setCellFactory(listView -> new ListCell<SteamGame>() {
            @Override
            protected void updateItem(SteamGame game, boolean empty) {
                super.updateItem(game, empty);
                setText(empty || game == null ? null : game.getTitle());
            }
        });
        gameComboBox.setItems(FXCollections.observableArrayList(LogService.getGamesSortedByTitle()));
        gameComboBox.valueProperty().addListener((observable, oldValue, newValue) -> updateSteamButtons());

        FxUtils.disableNonNumericChars(minutesTextField);
        steamMinutesButton.setOnAction(event -> takeMinutesFromSteam());
        steamDateButton.setOnAction(event -> takeDateFromSteam());
        saveButton.setOnAction(event -> save());

        setExistingValues();
        updateSteamButtons();
    }

    private void setExistingValues() {
        if (existing == null) {
            FxUtils.setCurrentDate(datePicker);
            return;
        }

        selectGame(existing.getGame());
        if (existing.getLastPlayed() == null) {
            datePicker.setValue(null);
        } else {
            FxUtils.setDate(datePicker, existing.getLastPlayed());
        }
        minutesTextField.setText(existing.getPlaytimeMinutes() == null
                ? "" : String.valueOf(existing.getPlaytimeMinutes()));
        commentTextArea.setText(existing.getComment());
    }

    private void selectGame(SteamGame game) {
        if (game == null) {
            return;
        }
        for (SteamGame item : gameComboBox.getItems()) {
            if (game.getId() != null && game.getId().equals(item.getId())) {
                gameComboBox.setValue(item);
                return;
            }
        }
        gameComboBox.setValue(game);
    }

    private void updateSteamButtons() {
        boolean gameSelected = gameComboBox.getValue() != null;
        steamMinutesButton.setDisable(!gameSelected);
        steamDateButton.setDisable(!gameSelected);
    }

    private void takeMinutesFromSteam() {
        SteamGame game = gameComboBox.getValue();
        Integer minutes = game == null ? null : game.getPlaytimeMinutes();
        minutesTextField.setText(minutes == null ? "" : String.valueOf(minutes));
    }

    private void takeDateFromSteam() {
        SteamGame game = gameComboBox.getValue();
        Date lastPlayed = game == null ? null : game.getLastPlayed();
        if (lastPlayed == null) {
            datePicker.setValue(null);
        } else {
            FxUtils.setDate(datePicker, lastPlayed);
        }
    }

    private void save() {
        SteamGame game = gameComboBox.getValue();
        Date lastPlayed = FxUtils.getDate(datePicker);
        if (game == null || lastPlayed == null) {
            return;
        }

        String minutes = minutesTextField.getText();
        Integer playtimeMinutes = minutes == null || minutes.isBlank() ? null : Integer.parseInt(minutes);
        String comment = commentTextArea.getText();

        if (existing == null) {
            LogService.saveNewLog(game, lastPlayed, playtimeMinutes, comment);
        } else {
            LogService.saveEditedLog(existing, game, lastPlayed, playtimeMinutes, comment);
        }

        onSaveKnob.execute();
        FxUtils.closeWindowThatContains(saveButton);
    }
}
