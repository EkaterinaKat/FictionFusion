package org.katyshevtseva.fictionfusion.view.games;

import com.katyshevtseva.fx.switchcontroller.SectionController;
import com.katyshevtseva.fx.windowbuilder.WindowBuilder;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.katyshevtseva.fictionfusion.core.NbLogger;
import org.katyshevtseva.fictionfusion.core.games.SteamGameService;
import org.katyshevtseva.fictionfusion.core.games.SteamConfig;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;

import java.util.List;
import java.util.function.Function;

import static org.katyshevtseva.fictionfusion.view.utils.ViewConstants.GAME_DETAILS_DIALOG;

public class GamesController implements SectionController {
    private static final String FAMILY_PARAMETER_LOST_MESSAGE =
            "Steam перестал отдавать семейные игры: параметр include_family_licenses больше не поддерживается. "
                    + "Уже сохранённые семейные игры оставлены как есть.";

    @FXML
    private TableView<SteamGame> table;
    @FXML
    private Button syncButton;
    @FXML
    private Button detailsButton;
    @FXML
    private Label lastSyncLabel;
    @FXML
    private Label statusLabel;
    //отдельная метка: сообщение о пропаже параметра не должно затираться статусом загрузки описаний
    @FXML
    private Label familyWarningLabel;

    private boolean initialized;

    @FXML
    private void initialize() {
        ensureInitialized();
        updateStatus();
        refreshLastSyncLabel();
    }

    @Override
    public void update() {
        ensureInitialized();
        fillTable();
        updateStatus();
        refreshLastSyncLabel();
    }

    private void ensureInitialized() {
        if (initialized) {
            return;
        }
        initialized = true;

        table.getColumns().addAll(
                column("Игра", SteamGame::getTitle, 320),
                column("Всего", SteamGame::getPlaytimeString, 120),
                column("За 2 недели", SteamGame::getPlaytimeTwoWeeksString, 120),
                column("Последний запуск", SteamGame::getLastPlayedString, 160),
                column("Жанры", SteamGame::getGenresString, 200),
                column("Теги", SteamGame::getTagsString, 320));

        statusLabel.setWrapText(true);
        syncButton.setOnAction(event -> sync());
        detailsButton.setOnAction(event -> openDetails());
        detailsButton.setDisable(true);

        table.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> detailsButton.setDisable(newValue == null));
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                openDetails();
            }
        });
    }

    private TableColumn<SteamGame, String> column(String title, Function<SteamGame, String> valueExtractor, double width) {
        TableColumn<SteamGame, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cellData ->
                new SimpleStringProperty(valueExtractor.apply(cellData.getValue())));
        column.setPrefWidth(width);
        return column;
    }

    private void fillTable() {
        table.setItems(FXCollections.observableArrayList(SteamGameService.getAllGamesSortedByPlaytime()));
    }

    private void updateStatus() {
        if (!SteamConfig.isConfigured()) {
            statusLabel.setText("Не настроено: заполни " + SteamConfig.getConfigFile());
        } else if (table.getItems() == null || table.getItems().isEmpty()) {
            statusLabel.setText("Нажми «Обновить из Steam», чтобы загрузить игры");
        }
    }

    private void refreshLastSyncLabel() {
        lastSyncLabel.setText("Последнее обновление: " + SteamGameService.getLastSyncString());
    }

    private void openDetails() {
        SteamGame game = table.getSelectionModel().getSelectedItem();
        if (game != null) {
            WindowBuilder.openDialog(GAME_DETAILS_DIALOG, new GameDetailsController(game));
        }
    }

    private void sync() {
        setBusy(true);
        statusLabel.setText("Загрузка игр из Steam...");

        //сеть — в фоновом потоке, запись в бд — в потоке интерфейса
        Task<SteamGameService.SteamLoadResult> gamesTask = new Task<>() {
            @Override
            protected SteamGameService.SteamLoadResult call() throws Exception {
                return SteamGameService.loadFromSteam();
            }
        };

        gamesTask.setOnSucceeded(event -> {
            try {
                SteamGameService.SyncResult result = SteamGameService.saveGames(gamesTask.getValue());
                fillTable();
                statusLabel.setText("Игр получено: " + result.total()
                        + " (новых: " + result.created() + ", обновлено: " + result.updated()
                        + "), семейных: " + result.familyShared());
                showFamilyWarning(result.familyParameterLost());
                loadDetails();
            } catch (Exception e) {
                setBusy(false);
                showError(e);
            }
        });

        gamesTask.setOnFailed(event -> {
            setBusy(false);
            showError(gamesTask.getException());
        });

        new Thread(gamesTask, "steam-sync").start();
    }

    private void loadDetails() {
        List<Long> appIds = SteamGameService.getAppIdsWithoutDetails();
        if (appIds.isEmpty()) {
            SteamGameService.markSyncCompleted();
            setBusy(false);
            statusLabel.setText("Игры, теги и описания актуальны");
            refreshLastSyncLabel();
            return;
        }

        Task<SteamGameService.DetailsLoadResult> detailsTask = new Task<>() {
            @Override
            protected SteamGameService.DetailsLoadResult call() throws Exception {
                return SteamGameService.fetchDetails(appIds,
                        message -> Platform.runLater(() -> statusLabel.setText(message)));
            }
        };

        detailsTask.setOnSucceeded(event -> {
            try {
                SteamGameService.DetailsLoadResult result = detailsTask.getValue();
                int updated = SteamGameService.applyDetails(result);
                fillTable();
                setBusy(false);

                String stopReason = result.stopReason();
                if (stopReason == null) {
                    //обновление прошло полностью, только тогда фиксируем время
                    SteamGameService.markSyncCompleted();
                }
                statusLabel.setText("Теги и описания загружены: " + updated + " из " + result.requested()
                        + (stopReason == null ? "" : ". " + stopReason));
                refreshLastSyncLabel();
            } catch (Exception e) {
                setBusy(false);
                showError(e);
            }
        });

        detailsTask.setOnFailed(event -> {
            setBusy(false);
            showError(detailsTask.getException());
        });

        new Thread(detailsTask, "steam-details").start();
    }

    private void showFamilyWarning(boolean parameterLost) {
        familyWarningLabel.setVisible(parameterLost);
        familyWarningLabel.setManaged(parameterLost);
        if (parameterLost) {
            familyWarningLabel.setText(FAMILY_PARAMETER_LOST_MESSAGE);
            NbLogger.log("Steam не вернул поле family_shared: " + FAMILY_PARAMETER_LOST_MESSAGE);
        }
    }

    private void setBusy(boolean busy) {
        syncButton.setDisable(busy);
    }

    private void showError(Throwable throwable) {
        NbLogger.log("Ошибка синхронизации со Steam: " + throwable);
        statusLabel.setText("Ошибка: " + throwable.getMessage());
    }
}
