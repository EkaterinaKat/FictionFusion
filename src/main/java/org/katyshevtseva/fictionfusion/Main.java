package org.katyshevtseva.fictionfusion;

import javafx.application.Application;

/**
 * Точка входа приложения.
 * <p>
 * Main намеренно не наследует Application: JavaFX лежит на classpath, а JDK отказывается
 * запускать главный класс, который наследует Application, если модуль javafx.graphics
 * не попал в boot layer ("JavaFX runtime components are missing"). Поэтому запуск
 * делегируется отдельному классу-приложению.
 */
public class Main {

    public static void main(String[] args) {
        Application.launch(FictionFusionApp.class, args);
    }
}
