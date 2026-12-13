package com.TioPablo;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/** Puente de cierre del primer capítulo y checkpoint del Capítulo 2. */
public class Chapter2Start {
    private final Stage stage;
    private boolean hover;
    public Chapter2Start(Stage stage){this.stage=stage;}
    public void show(){
        Canvas canvas=new Canvas(1024,576);Pane root=new Pane(canvas);Scene scene=new Scene(root,1024,576);
        canvas.setOnMouseMoved(e->{hover=e.getX()>=360&&e.getX()<=660&&e.getY()>=390&&e.getY()<=455;draw(canvas.getGraphicsContext2D());});
        canvas.setOnMouseClicked(e->{if(e.getX()>=360&&e.getX()<=660&&e.getY()>=390&&e.getY()<=455)new MainMenu().start(stage);});
        scene.setOnKeyPressed(e->{if(e.getCode()==KeyCode.ENTER||e.getCode()==KeyCode.ESCAPE)new MainMenu().start(stage);});
        stage.setScene(scene);draw(canvas.getGraphicsContext2D());
    }
    private void draw(GraphicsContext g){
        g.setFill(Color.rgb(19,18,21));g.fillRect(0,0,1024,576);
        g.setFill(Color.rgb(70,43,30));g.fillRect(0,360,1024,216);
        g.setFill(Color.rgb(38,31,28));g.fillRect(160,70,704,310);g.setStroke(Color.rgb(173,112,63));g.setLineWidth(4);g.strokeRect(160,70,704,310);
        g.setFont(Font.font("Times New Roman",FontWeight.BOLD,48));g.setFill(Color.rgb(245,180,100));g.fillText("CAPÍTULO 1 COMPLETADO",220,160);
        g.setFont(Font.font("Arial",24));g.setFill(Color.WHITE);g.fillText("Fantásticos rescatados: 1/3",340,235);
        g.setFont(Font.font("Arial",19));g.fillText("El primer Fantástico está a salvo. La misión continúa...",236,290);
        g.setFont(Font.font("Times New Roman",FontWeight.BOLD,25));g.setFill(hover?Color.rgb(255,80,0):Color.rgb(245,180,100));g.fillText("VOLVER AL MENÚ",382,430);
        g.setFont(Font.font("Arial",15));g.setFill(Color.LIGHTGRAY);g.fillText("Checkpoint: Capítulo 2 | Presiona ENTER para volver al menú",285,500);
    }
}
