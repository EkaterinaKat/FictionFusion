package org.katyshevtseva.fictionfusion;

import com.katyshevtseva.fx.windowbuilder.WindowBuilder;
import javafx.application.Application;
import javafx.stage.Stage;
import org.katyshevtseva.fictionfusion.view.MainController;

import static org.katyshevtseva.fictionfusion.view.utils.ViewConstants.MAIN_DIALOG;

public class FictionFusionApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        WindowBuilder.openDialog(MAIN_DIALOG, new MainController());
    }
}
