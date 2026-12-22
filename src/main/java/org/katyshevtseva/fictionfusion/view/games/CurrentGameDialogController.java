package org.katyshevtseva.fictionfusion.view.games;

import com.katyshevtseva.fx.FxUtils;
import com.katyshevtseva.fx.windowbuilder.FxController;
import com.katyshevtseva.general.NoArgsKnob;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import org.katyshevtseva.fictionfusion.core.games.SteamGameService;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;

/**
 * Добавление игры в текущие: выбирается игра, которой ещё нет среди текущих.
 */
public class CurrentGameDialogController implements FxController {
    private final NoArgsKnob onSaveKnob;

    @FXML
    private ComboBox<SteamGame> gameComboBox;
    @FXML
    private Button saveButton;

    public CurrentGameDialogController(NoArgsKnob onSaveKnob) {
        this.onSaveKnob = onSaveKnob;
    }

    @FXML
    private void initialize() {
        GameComboBox.fill(gameComboBox, SteamGameService.getGamesNotCurrentSortedByLastPlayed());
        saveButton.setOnAction(event -> save());
    }

    private void save() {
        SteamGame game = gameComboBox.getValue();
        if (game == null) {
            return;
        }

        SteamGameService.setCurrent(game, true);
        onSaveKnob.execute();
        FxUtils.closeWindowThatContains(saveButton);
    }
}
