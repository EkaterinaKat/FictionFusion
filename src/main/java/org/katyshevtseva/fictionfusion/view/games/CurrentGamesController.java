package org.katyshevtseva.fictionfusion.view.games;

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
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import org.katyshevtseva.fictionfusion.core.games.GameImageFileManager;
import org.katyshevtseva.fictionfusion.core.games.SteamGameService;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;

import java.util.List;

import static org.katyshevtseva.fictionfusion.view.utils.ViewConstants.CURRENT_GAME_DIALOG;
import static org.katyshevtseva.fictionfusion.view.utils.ViewConstants.LOG_DIALOG;

/**
 * Игры, в которые играю сейчас: сетка постеров без подписей, в конце — карточка добавления.
 */
public class CurrentGamesController implements SectionController {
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
        contentPane.getChildren().add(getGridNode(SteamGameService.getCurrentGames()));
    }

    private Node getGridNode(List<SteamGame> games) {
        GridPane grid = new GridPane();
        grid.setMaxWidth(GRID_WIDTH);

        for (int i = 0; i < COLUMNS; i++) {
            ColumnConstraints constraints = new ColumnConstraints();
            constraints.setPercentWidth(100.0 / COLUMNS);
            grid.getColumnConstraints().add(constraints);
        }

        int index = 0;
        for (SteamGame game : games) {
            grid.add(getGameNode(game), index % COLUMNS, index / COLUMNS);
            index++;
        }
        //кнопка добавления идёт после всех игр
        grid.add(getAddNode(), index % COLUMNS, index / COLUMNS);
        return grid;
    }

    private Node getGameNode(SteamGame game) {
        VBox card = new VBox();
        card.getStyleClass().add("black_border");
        card.setPadding(new Insets(PADDING));

        //картинка берётся из локального хранилища, сеть при показе не используется
        if (GameImageFileManager.gameHasHeaderImage(game)) {
            ImageView imageView = new ImageView(GameImageFileManager.getHeaderImage(game).getImage());
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(IMAGE_WIDTH);
            card.getChildren().add(imageView);
        } else {
            //постера нет — показываем название, чтобы карточка не была пустой
            card.getChildren().add(getWrappedLabel(game.getTitle() == null ? "—" : game.getTitle()));
        }

        card.setOnContextMenuRequested(event -> showContextMenu(card, event, game));
        return card;
    }

    private void showContextMenu(Node node, ContextMenuEvent event, SteamGame game) {
        ContextMenu menu = new ContextMenu();

        MenuItem deleteItem = new MenuItem("Удалить");
        deleteItem.setOnAction(actionEvent -> {
            SteamGameService.setCurrent(game, false);
            update();
        });
        menu.getItems().add(deleteItem);

        MenuItem logItem = new MenuItem("Записать");
        logItem.setOnAction(actionEvent -> WindowBuilder.openDialog(LOG_DIALOG,
                new LogDialogController(game, savedGame -> {
                    //лог сохранён — игра уходит из текущих
                    SteamGameService.setCurrent(savedGame, false);
                    update();
                })));
        menu.getItems().add(logItem);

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
        card.setOnMouseClicked(event -> WindowBuilder.openDialog(CURRENT_GAME_DIALOG,
                new CurrentGameDialogController(this::update)));
        return card;
    }

    private Label getWrappedLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }
}
