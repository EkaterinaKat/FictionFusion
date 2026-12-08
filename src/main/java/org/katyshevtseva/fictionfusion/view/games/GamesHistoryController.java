package org.katyshevtseva.fictionfusion.view.games;

import com.katyshevtseva.fx.FxUtils;
import com.katyshevtseva.fx.switchcontroller.SectionController;
import com.katyshevtseva.fx.windowbuilder.WindowBuilder;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.input.ContextMenuEvent;
import org.katyshevtseva.fictionfusion.core.games.GameImageFileManager;
import org.katyshevtseva.fictionfusion.core.games.LogService;
import org.katyshevtseva.fictionfusion.core.games.model.Log;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;

import java.util.List;

import static org.katyshevtseva.fictionfusion.view.utils.ViewConstants.LOG_DIALOG;

public class GamesHistoryController implements SectionController {
    private static final int COLUMNS = 3;
    private static final int GRID_WIDTH = 1200;
    private static final int PADDING = 10;
    private static final int IMAGE_WIDTH = GRID_WIDTH / COLUMNS - PADDING * 2;
    private static final int ADD_CARD_MIN_HEIGHT = 200;

    @FXML
    private VBox contentPane;

    @Override
    public void update() {
        contentPane.getChildren().clear();
        contentPane.getChildren().add(getGridNode(LogService.getAllLogsSortedByLastPlayed()));
    }

    private Node getGridNode(List<Log> logs) {
        GridPane grid = new GridPane();
        grid.setMaxWidth(GRID_WIDTH);

        for (int i = 0; i < COLUMNS; i++) {
            ColumnConstraints constraints = new ColumnConstraints();
            constraints.setPercentWidth(100.0 / COLUMNS);
            grid.getColumnConstraints().add(constraints);
        }

        grid.add(getAddNode(), 0, 0);
        int index = 1;
        for (Log log : logs) {
            grid.add(getLogNode(log), index % COLUMNS, index / COLUMNS);
            index++;
        }
        return grid;
    }

    private Node getLogNode(Log log) {
        SteamGame game = log.getGame();

        VBox card = new VBox();
        card.getStyleClass().add("black_border");
        card.setPadding(new Insets(PADDING));

        //картинка берётся из локального хранилища, сеть при показе не используется
        if (GameImageFileManager.gameHasHeaderImage(game)) {
            ImageView imageView = new ImageView(GameImageFileManager.getHeaderImage(game).getImage());
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(IMAGE_WIDTH);
            card.getChildren().add(imageView);
        }

        card.getChildren().addAll(
                getWrappedLabel(game == null ? "—" : game.getTitle()),
                getWrappedLabel("Часов игры: " + log.getPlaytimeHoursString()),
                getWrappedLabel("Последний запуск: " + log.getLastPlayedString()),
                FxUtils.getPaneWithHeight(10));

        if (log.getComment() != null && !log.getComment().isBlank()) {
            card.getChildren().add(getWrappedLabel(log.getComment()));
        }

        card.setOnContextMenuRequested(event -> showContextMenu(card, event, log));
        return card;
    }

    private void showContextMenu(Node node, ContextMenuEvent event, Log log) {
        ContextMenu menu = new ContextMenu();

        MenuItem editItem = new MenuItem("Редактировать");
        editItem.setOnAction(actionEvent -> WindowBuilder.openDialog(LOG_DIALOG,
                new LogDialogController(log, this::update)));
        menu.getItems().add(editItem);

        menu.show(node, event.getScreenX(), event.getScreenY());
    }

    private Node getAddNode() {
        Label plusLabel = new Label("+");
        plusLabel.setStyle("-fx-font-size: 60px;");

        VBox card = new VBox(plusLabel);
        card.getStyleClass().add("black_border");
        card.setPadding(new Insets(PADDING));
        card.setAlignment(Pos.CENTER);
        card.setMinHeight(ADD_CARD_MIN_HEIGHT);
        card.setCursor(Cursor.HAND);
        card.setOnMouseClicked(event -> WindowBuilder.openDialog(LOG_DIALOG,
                new LogDialogController(null, this::update)));
        return card;
    }

    private Label getWrappedLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }
}
