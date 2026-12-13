package com.TioPablo;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.control.TextInputDialog;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.Optional;

public class MainMenu extends Application {
    static final int WIDTH = 1024, HEIGHT = 576;
    private Stage stage;
    private AudioClip music;
    private boolean muted;
    private String hover = "";
    private final String[] options = {"1. NUEVO JUEGO", "2. CARGAR JUEGO", "3. MEJOR PUNTAJE", "4. SONIDO: ON", "5. SALIR Y GUARDAR"};
    private Image background;

    @Override public void start(Stage stage) {
        GameAudio.stopBattleMusic();
        this.stage = stage;
        stage.setTitle("Tío Pablo: Aventuras");
        stage.setResizable(false);
        background = new Image(getClass().getResourceAsStream("/assets/menu_bg.jpg"));
        var audio = getClass().getResource("/assets/musica_aura.wav");
        if (audio != null) { music = new AudioClip(audio.toExternalForm()); music.setCycleCount(AudioClip.INDEFINITE); music.play(); }
        showMenu();
        stage.setOnCloseRequest(e -> GameSession.save());
        stage.show();
    }

    private void showMenu() {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        drawMenu(canvas.getGraphicsContext2D());
        Pane root = new Pane(canvas);
        canvas.setOnMouseMoved(e -> { int i = menuIndex(e); hover = i < 0 ? "" : menuLabel(i); drawMenu(canvas.getGraphicsContext2D()); });
        canvas.setOnMouseClicked(e -> { int i = menuIndex(e); if (i >= 0) select(i); });
        stage.setScene(new Scene(root, WIDTH, HEIGHT));
    }

    private int menuIndex(MouseEvent e) {
        if (e.getX() < 70 || e.getX() > 530 || e.getY() < 175 || e.getY() >= 175 + options.length * 55) return -1;
        return (int)((e.getY()-175)/55);
    }

    private String menuLabel(int index) { return index == 3 ? "4. SONIDO: " + (muted ? "OFF" : "ON") : options[index]; }

    private void drawMenu(GraphicsContext g) {
        g.drawImage(background, 0, 0, WIDTH, HEIGHT);
        for (int i=0;i<options.length;i++) { String text = menuLabel(i); g.setFont(Font.font("Times New Roman", FontWeight.BOLD, 24)); g.setFill(text.equals(hover)?Color.rgb(255,80,0):Color.rgb(245,180,100)); g.fillText(text,80,205+i*55); }
    }
    private void select(int i) {
        if (i==0) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.initOwner(stage); dialog.setTitle("Nueva partida");
            dialog.setHeaderText("¿Cómo se llama el jugador?"); dialog.setContentText("Nombre:");
            Optional<String> result = dialog.showAndWait();
            if (result.isPresent() && !result.get().isBlank()) {
                GameSession.newGame(result.get());
                if (music!=null) music.stop();
                GameNavigator.resume(stage);
            }
        }
        if (i==1) {
            if (GameSession.load()) { if (music!=null) music.stop(); GameNavigator.resume(stage); }
            else GameNavigator.noSave(stage);
        }
        if (i==2) showScores();
        if (i==3) { muted=!muted; if(music!=null) { if(muted) music.stop(); else music.play(); } showMenu(); }
        if (i==4) { GameSession.save(); if(music!=null) music.stop(); stage.close(); }
    }

    private void showScores() {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.drawImage(background,0,0,WIDTH,HEIGHT);
        g.setFill(Color.rgb(10,8,7,0.9));g.fillRoundRect(185,55,654,466,20,20);
        g.setStroke(Color.rgb(245,180,100));g.setLineWidth(2);g.strokeRoundRect(185,55,654,466,20,20);
        g.setFont(Font.font("Times New Roman",FontWeight.BOLD,36));g.setFill(Color.rgb(245,180,100));g.fillText("MEJOR PUNTAJE",365,105);
        g.setFont(Font.font("Arial",18));g.setFill(Color.WHITE);
        int y=150,rank=1;
        for(ScoreBoard.Entry entry:ScoreBoard.topTen()){
            g.fillText(rank+".",235,y);g.fillText(entry.name(),285,y);g.fillText(Integer.toString(entry.score()),730,y);rank++;y+=31;
        }
        g.setFont(Font.font("Times New Roman",FontWeight.BOLD,20));g.setFill(Color.rgb(245,180,100));g.fillText("VOLVER",465,490);
        canvas.setOnMouseClicked(e->{if(e.getX()>=420&&e.getX()<=610&&e.getY()>=455&&e.getY()<=520)showMenu();});
        canvas.setOnKeyPressed(e->{if(e.getCode()==KeyCode.ESCAPE||e.getCode()==KeyCode.ENTER)showMenu();});
        canvas.setFocusTraversable(true);stage.setScene(new Scene(new Pane(canvas),WIDTH,HEIGHT));canvas.requestFocus();
    }
    public static void main(String[] args) { launch(args); }
}
