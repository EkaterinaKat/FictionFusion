package org.katyshevtseva.fictionfusion.view.utils;

import javafx.animation.PauseTransition;
import javafx.util.Duration;

/**
 * Запускает действие не на каждое изменение, а после паузы: последний вызов отменяет предыдущий.
 * Нужен для поисковых полей, чтобы перезагрузка контента не запускалась на каждый введённый символ.
 */
public class Debouncer {
    private final PauseTransition pauseTransition;

    public Debouncer(Duration delay, Runnable action) {
        this.pauseTransition = new PauseTransition(delay);
        this.pauseTransition.setOnFinished(event -> action.run());
    }

    public void trigger() {
        pauseTransition.playFromStart();
    }
}
