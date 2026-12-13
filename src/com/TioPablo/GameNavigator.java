package com.TioPablo;

import javafx.scene.control.Alert;
import javafx.stage.Stage;

/** Enrutamiento del menú y restauración del último checkpoint. */
public final class GameNavigator {
    private GameNavigator() { }

    public static void resume(Stage stage) {
        switch (GameSession.checkpoint()) {
            case INTRO -> new Chapter1Intro(stage).show();
            case BEACH -> new BeachLevel(stage).show();
            case CAVE -> new CaveLevel(stage).show();
            case CHAPTER2, CHAPTER2_TUNNEL -> new Chapter2Level(stage,Chapter2Level.Scenario.TUNNEL).show();
            case CHAPTER2_CAMP -> new Chapter2Level(stage,Chapter2Level.Scenario.CAMP).show();
            case CHAPTER3, CHAPTER3_PERIMETER -> new Chapter3Level(stage,Chapter3Level.Scenario.PERIMETER).show();
            case CHAPTER3_COAST -> new Chapter3Level(stage,Chapter3Level.Scenario.COAST).show();
            case CHAPTER3_EPILOGUE -> new Chapter3Epilogue(stage).show();
            case VICTORY -> new Chapter3Victory(stage).show();
        }
    }

    public static void noSave(Stage stage) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(stage);
        alert.setTitle("Cargar juego");
        alert.setHeaderText("No hay un checkpoint guardado");
        alert.setContentText("Elige NUEVO JUEGO para comenzar la aventura.");
        alert.showAndWait();
    }
}
