package com.TioPablo;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Estado de la partida y checkpoints persistentes entre pantallas. */
public final class GameSession {
    public enum Checkpoint { INTRO, BEACH, CAVE, CHAPTER2, CHAPTER2_TUNNEL, CHAPTER2_CAMP, CHAPTER3, CHAPTER3_PERIMETER, CHAPTER3_COAST, CHAPTER3_EPILOGUE, VICTORY }
    private static final Path SAVE_FILE = Path.of("checkpoint.properties");
    private static String playerName = "";
    private static int score;
    private static Checkpoint checkpoint = Checkpoint.INTRO;
    private static boolean scoreFinalized;

    private GameSession() { }

    public static void newGame(String name) {
        playerName = name == null || name.isBlank() ? "Jugador" : name.strip();
        score = 0;
        scoreFinalized = false;
        setCheckpoint(Checkpoint.INTRO);
    }

    public static boolean load() {
        if (!Files.isRegularFile(SAVE_FILE)) return false;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(SAVE_FILE)) {
            p.load(in);
            playerName = p.getProperty("player", "Jugador");
            score = Integer.parseInt(p.getProperty("score", "0"));
            checkpoint = Checkpoint.valueOf(p.getProperty("checkpoint", "INTRO"));
            scoreFinalized = Boolean.parseBoolean(p.getProperty("scoreFinalized", "false"));
            return true;
        } catch (IOException | IllegalArgumentException ex) {
            return false;
        }
    }

    public static void setCheckpoint(Checkpoint value) {
        checkpoint = value;
        save();
    }

    public static void addScore(int points) {
        score += points;
        scoreFinalized = false;
        save();
    }

    public static void finalizeScore() {
        if (scoreFinalized) return;
        ScoreBoard.record(playerName, score);
        scoreFinalized = true;
        save();
    }

    public static void restartCheckpoint() {
        score = 0;
        scoreFinalized = false;
        save();
    }

    public static void save() {
        if (playerName == null || playerName.isBlank()) return;
        Properties p = new Properties();
        p.setProperty("player", playerName);
        p.setProperty("score", Integer.toString(score));
        p.setProperty("checkpoint", checkpoint.name());
        p.setProperty("scoreFinalized", Boolean.toString(scoreFinalized));
        try (OutputStream out = Files.newOutputStream(SAVE_FILE)) {
            p.store(out, "Tio Pablo: Aventuras - ultimo checkpoint");
        } catch (IOException ex) {
            System.err.println("No se pudo guardar el checkpoint: " + ex.getMessage());
        }
    }

    public static String playerName() { return playerName; }
    public static int score() { return score; }
    public static Checkpoint checkpoint() { return checkpoint; }
}
