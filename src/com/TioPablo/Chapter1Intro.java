package com.TioPablo;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/** Introducción narrativa del capítulo 1. */
public class Chapter1Intro {
    private final Stage stage;
    private int dialogueIndex;
    private double alpha;
    private boolean fading;
    private final Image gif = new Image(getClass().getResourceAsStream("/assets/gift_intro.gif"));
    private final String[][] dialogues = {
        {"Nieto", "Abuelo... ¿es verdad que tú solo te enfrentaste al Cartel de Santa?"},
        {"Tío Pablo", "Ah, hijo... eran otros tiempos. La selva no perdona a nadie, pero a ellos los impulsaba la ambición."},
        {"Nieto", "¿Y qué pasó con los 3 Fantásticos? Los periódicos decían que era una misión suicida."},
        {"Tío Pablo", "Lo era. Estaban atrapados en lo profundo del territorio enemigo. Nadie daba un peso por ellos... salvo yo."},
        {"Tío Pablo", "Todo comenzó esa noche en la costa. El agua estaba helada y el ruido de las olas cubría nuestros pasos..."}
    };
    public Chapter1Intro(Stage stage) { this.stage = stage; }
    public void show() {
        Canvas canvas = new Canvas(1024,576); Pane root = new Pane(canvas); Scene scene = new Scene(root,1024,576);
        scene.setOnKeyPressed(e -> { if(!fading && (e.getCode()==KeyCode.SPACE || e.getCode()==KeyCode.ENTER)) { if(dialogueIndex<dialogues.length-1) dialogueIndex++; else fading=true; } });
        stage.setScene(scene); canvas.requestFocus();
        new AnimationTimer() { long last; public void handle(long now) { if(fading && (last==0 || now-last>=30_000_000L)) { alpha=Math.min(1,alpha+0.04); last=now; if(alpha>=1) { stop(); GameSession.setCheckpoint(GameSession.Checkpoint.BEACH); new BeachLevel(stage).show(); } } draw(canvas.getGraphicsContext2D()); } }.start();
    }
    private void draw(GraphicsContext g) {
        g.drawImage(gif,0,0,1024,576); int x=60,y=416,w=904,h=120;
        g.setFill(Color.rgb(15,10,10,220/255.0)); g.fillRoundRect(x,y,w,h,15,15); g.setStroke(Color.rgb(255,140,0)); g.setLineWidth(2); g.strokeRoundRect(x,y,w,h,15,15);
        g.setFont(Font.font("Times New Roman", javafx.scene.text.FontWeight.BOLD,20)); g.setFill(dialogues[dialogueIndex][0].equals("Tío Pablo")?Color.rgb(255,180,80):Color.rgb(100,200,255)); g.fillText(dialogues[dialogueIndex][0]+":",x+20,y+35);
        g.setFont(Font.font("Arial",16)); g.setFill(Color.WHITE); g.fillText(dialogues[dialogueIndex][1],x+20,y+70);
        g.setFont(Font.font("Arial",12)); g.setFill(Color.LIGHTGRAY); g.fillText("Presiona ESPACIO o ENTER para continuar ▶",w+x-310,y+h-15);
        if(fading) { g.setFill(Color.color(0,0,0,alpha)); g.fillRect(0,0,1024,576); }
    }
}
