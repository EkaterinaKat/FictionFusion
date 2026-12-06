package org.katyshevtseva.fictionfusion.view.music;

import com.katyshevtseva.fx.switchcontroller.SectionController;
import org.katyshevtseva.fictionfusion.core.music.MusicService;
import org.katyshevtseva.fictionfusion.core.music.entity.Genre;
import org.katyshevtseva.fictionfusion.core.music.entity.Singer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class SingersAndGenresController implements SectionController {
    @FXML
    private VBox singerBox;
    @FXML
    private VBox genreBox;

    @FXML
    private void initialize() {
        updateContent();
    }

    @Override
    public void update() {
        updateContent();
    }

    private void updateContent() {
        singerBox.getChildren().clear();
        genreBox.getChildren().clear();

        for (Singer singer : MusicService.getSingers()) {
            Label label = new Label(singer.getName());
            singerBox.getChildren().add(label);
        }

        for (Genre genre : MusicService.getGenres()) {
            Label label = new Label(genre.getTitle());
            genreBox.getChildren().add(label);
        }
    }
}
