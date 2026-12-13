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

/** Cierre del segundo capítulo y punto de reanudación para el Capítulo 3. */
public class Chapter3Start {
    private final Stage stage;
    private boolean hover;
    public Chapter3Start(Stage stage){this.stage=stage;}
    public void show(){
        Canvas canvas=new Canvas(1024,576);Pane root=new Pane(canvas);Scene scene=new Scene(root,1024,576);
        canvas.setOnMouseMoved(e->{hover=e.getX()>=365&&e.getX()<=660&&e.getY()>=390&&e.getY()<=455;draw(canvas.getGraphicsContext2D());});
        canvas.setOnMouseClicked(e->{if(e.getX()>=365&&e.getX()<=660&&e.getY()>=390&&e.getY()<=455)new MainMenu().start(stage);});
        scene.setOnKeyPressed(e->{if(e.getCode()==KeyCode.ENTER||e.getCode()==KeyCode.ESCAPE)new MainMenu().start(stage);});
        stage.setScene(scene);draw(canvas.getGraphicsContext2D());
    }
    private void draw(GraphicsContext g){
        g.setFill(Color.rgb(19,18,21));g.fillRect(0,0,1024,576);g.setFill(Color.rgb(64,51,39));g.fillRect(0,370,1024,206);
        g.setFill(Color.rgb(38,31,28));g.fillRoundRect(145,80,734,300,18,18);g.setStroke(Color.rgb(173,112,63));g.setLineWidth(4);g.strokeRoundRect(145,80,734,300,18,18);
        g.setFont(Font.font("Times New Roman",FontWeight.BOLD,44));g.setFill(Color.rgb(245,180,100));g.fillText("CAPÍTULO 2 COMPLETADO",205,170);
        g.setFont(Font.font("Arial",24));g.setFill(Color.WHITE);g.fillText("Fantásticos rescatados: 2/3",346,238);
        g.setFont(Font.font("Arial",19));g.fillText("Carbajal está a salvo. La búsqueda continúa.",290,292);
        g.setFont(Font.font("Times New Roman",FontWeight.BOLD,24));g.setFill(hover?Color.rgb(255,80,0):Color.rgb(245,180,100));g.fillText("VOLVER AL MENÚ",390,430);
        g.setFont(Font.font("Arial",15));g.setFill(Color.LIGHTGRAY);g.fillText("Checkpoint: Capítulo 3 | Presiona ENTER para volver al menú",280,500);
    }
}
