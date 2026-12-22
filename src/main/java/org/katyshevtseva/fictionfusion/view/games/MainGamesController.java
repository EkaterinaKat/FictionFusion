package org.katyshevtseva.fictionfusion.view.games;

import com.katyshevtseva.fx.FxUtils;
import com.katyshevtseva.fx.switchcontroller.AbstractSwitchController;
import com.katyshevtseva.fx.switchcontroller.Section;
import com.katyshevtseva.fx.switchcontroller.SectionController;
import com.katyshevtseva.fx.windowbuilder.WindowBuilder;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;

import java.util.Arrays;
import java.util.List;

import static org.katyshevtseva.fictionfusion.view.utils.ViewConstants.GAMES_CURRENT_NODE;
import static org.katyshevtseva.fictionfusion.view.utils.ViewConstants.GAMES_HISTORY_NODE;
import static org.katyshevtseva.fictionfusion.view.utils.ViewConstants.GAMES_NODE;

public class MainGamesController extends AbstractSwitchController implements SectionController {
    @FXML
    private Pane mainPane;
    @FXML
    private HBox buttonBox;

    @FXML
    private void initialize() {
        init(getSections(), mainPane, this::placeButton);
    }

    private List<Section> getSections() {
        return Arrays.asList(
                new Section("Current", new CurrentGamesController(),
                        controller -> WindowBuilder.getNode(GAMES_CURRENT_NODE, controller)),
                new Section("History", new GamesHistoryController(),
                        controller -> WindowBuilder.getNode(GAMES_HISTORY_NODE, controller)),
                new Section("Steam", new GamesController(),
                        controller -> WindowBuilder.getNode(GAMES_NODE, controller))
        );
    }

    private void placeButton(Button button) {
        buttonBox.getChildren().addAll(FxUtils.getPaneWithWidth(30), button);
    }
}
