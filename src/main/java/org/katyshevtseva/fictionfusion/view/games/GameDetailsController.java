package org.katyshevtseva.fictionfusion.view.games;

import com.katyshevtseva.fx.windowbuilder.FxController;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import org.katyshevtseva.fictionfusion.core.Dao;
import org.katyshevtseva.fictionfusion.core.NbLogger;
import org.katyshevtseva.fictionfusion.core.games.GameImageFileManager;
import org.katyshevtseva.fictionfusion.core.games.SteamGameService;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;
import org.katyshevtseva.fictionfusion.core.games.web.model.SteamAppDetailsData;

import java.util.List;

public class GameDetailsController implements FxController {
    private static final double TEXT_WIDTH = 800;

    private SteamGame game;

    @FXML
    private Label titleLabel;
    @FXML
    private ImageView headerImageView;
    @FXML
    private Label infoLabel;
    @FXML
    private Label genresLabel;
    @FXML
    private Label tagsLabel;
    @FXML
    private Label shortDescriptionLabel;
    @FXML
    private Label detailedDescriptionLabel;
    @FXML
    private Button refreshButton;
    @FXML
    private Label statusLabel;

    public GameDetailsController(SteamGame game) {
        this.game = game;
    }

    @FXML
    private void initialize() {
        showGame();

        for (Label label : new Label[]{infoLabel, genresLabel, tagsLabel, shortDescriptionLabel,
                detailedDescriptionLabel, statusLabel}) {
            label.setWrapText(true);
            label.setMaxWidth(TEXT_WIDTH);
        }

        refreshButton.setOnAction(event -> refreshFromSteam());
    }

    private void showGame() {
        titleLabel.setText(game.getTitle());
        infoLabel.setText("Всего: " + game.getPlaytimeString()
                + "   |   За 2 недели: " + game.getPlaytimeTwoWeeksString()
                + "   |   Последний запуск: " + game.getLastPlayedString());
        genresLabel.setText("Жанры: " + game.getGenresString());
        tagsLabel.setText("Теги: " + game.getTagsString());
        showHeaderImage();

        shortDescriptionLabel.setText(orStub(game.getShortDescriptionPlain()));
        detailedDescriptionLabel.setText(orStub(game.getDetailedDescriptionPlain()));
    }

    /**
     * Принудительно перезапрашивает теги и описания этой игры, даже если они уже загружались.
     */
    private void refreshFromSteam() {
        Long appId = game.getAppId();
        if (appId == null) {
            return;
        }

        refreshButton.setDisable(true);
        statusLabel.setText("Загрузка из Steam Store...");

        //сеть — в фоновом потоке, запись в бд — в потоке интерфейса
        Task<SteamGameService.DetailsLoadResult> task = new Task<>() {
            @Override
            protected SteamGameService.DetailsLoadResult call() throws Exception {
                return SteamGameService.fetchDetails(List.of(appId), message -> {
                });
            }
        };

        task.setOnSucceeded(event -> {
            try {
                SteamGameService.DetailsLoadResult result = task.getValue();
                SteamGameService.applyDetails(result);

                SteamGame freshGame = Dao.findGameByAppId(appId);
                if (freshGame != null) {
                    game = freshGame;
                }
                showGame();

                refreshButton.setDisable(false);
                statusLabel.setText(getResultMessage(result, appId));
            } catch (Exception e) {
                refreshButton.setDisable(false);
                showError(e);
            }
        });

        task.setOnFailed(event -> {
            refreshButton.setDisable(false);
            showError(task.getException());
        });

        new Thread(task, "steam-details-refresh").start();
    }

    private String getResultMessage(SteamGameService.DetailsLoadResult result, Long appId) {
        if (result.stopReason() != null) {
            return "Ошибка: " + result.stopReason();
        }
        SteamAppDetailsData data = result.details().get(appId);
        if (data == null) {
            return "Steam не отдал данные для этой игры";
        }
        return "Теги и описания обновлены";
    }

    private void showError(Throwable throwable) {
        NbLogger.log("Ошибка обновления данных игры из Steam: " + throwable);
        statusLabel.setText("Ошибка: " + throwable.getMessage());
    }

    private void showHeaderImage() {
        //картинка берётся из локального хранилища, сеть при показе не используется
        boolean hasImage = GameImageFileManager.gameHasHeaderImage(game);
        headerImageView.setVisible(hasImage);
        headerImageView.setManaged(hasImage);
        headerImageView.setImage(hasImage ? GameImageFileManager.getHeaderImage(game).getImage() : null);
    }

    private String orStub(String text) {
        return text == null || text.isBlank() ? "—" : text;
    }
}
