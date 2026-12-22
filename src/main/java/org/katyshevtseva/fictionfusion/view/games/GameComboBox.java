package org.katyshevtseva.fictionfusion.view.games;

import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.util.StringConverter;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;

import java.util.List;

/**
 * Настройка выпадающего списка игр: в списке и в поле показывается название игры.
 */
public class GameComboBox {
    public static void fill(ComboBox<SteamGame> comboBox, List<SteamGame> games) {
        comboBox.setConverter(new StringConverter<SteamGame>() {
            @Override
            public String toString(SteamGame game) {
                return game == null ? "" : game.getTitle();
            }

            @Override
            public SteamGame fromString(String string) {
                return null;
            }
        });
        comboBox.setCellFactory(listView -> new ListCell<SteamGame>() {
            @Override
            protected void updateItem(SteamGame game, boolean empty) {
                super.updateItem(game, empty);
                setText(empty || game == null ? null : game.getTitle());
            }
        });
        comboBox.setItems(FXCollections.observableArrayList(games));
    }

    /**
     * Выбирает игру в списке; если её нет среди пунктов, добавляет и выбирает.
     */
    public static void select(ComboBox<SteamGame> comboBox, SteamGame game) {
        if (game == null) {
            return;
        }
        for (SteamGame item : comboBox.getItems()) {
            if (game.getId() != null && game.getId().equals(item.getId())) {
                comboBox.setValue(item);
                return;
            }
        }
        comboBox.setValue(game);
    }
}
