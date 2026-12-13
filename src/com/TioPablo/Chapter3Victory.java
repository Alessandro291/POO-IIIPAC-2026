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

/** Pantalla final de victoria y cierre de campaña. */
public final class Chapter3Victory {
    private final Stage stage;private boolean hover;
    public Chapter3Victory(Stage stage){this.stage=stage;}
    public void show(){
        Canvas canvas=new Canvas(1024,576);Pane root=new Pane(canvas);Scene scene=new Scene(root,1024,576);
        canvas.setOnMouseMoved(e->{hover=e.getX()>=340&&e.getX()<=684&&e.getY()>=390&&e.getY()<=470;draw(canvas.getGraphicsContext2D());});
        canvas.setOnMouseClicked(e->{if(e.getX()>=340&&e.getX()<=684&&e.getY()>=390&&e.getY()<=470)backToMenu();});
        scene.setOnKeyPressed(e->{if(e.getCode()==KeyCode.ENTER||e.getCode()==KeyCode.ESCAPE)backToMenu();});
        stage.setTitle("Tío Pablo: Aventuras - Victoria");stage.setScene(scene);draw(canvas.getGraphicsContext2D());
    }
    private void backToMenu(){new MainMenu().start(stage);}
    private void draw(GraphicsContext g){
        for(int y=0;y<576;y++){double t=y/575.0;g.setFill(Color.color((55*(1-t))/255.0,(8*(1-t))/255.0,(4*(1-t))/255.0));g.fillRect(0,y,1024,1);}
        g.setFill(Color.rgb(20,12,10,0.8));g.fillRoundRect(120,72,784,430,22,22);g.setStroke(Color.rgb(219,128,35));g.setLineWidth(4);g.strokeRoundRect(120,72,784,430,22,22);
        g.setFont(Font.font("Times New Roman",FontWeight.BOLD,58));g.setFill(Color.rgb(255,76,8));g.fillText("¡MISIÓN CUMPLIDA!",206,168);
        g.setFont(Font.font("Times New Roman",FontWeight.BOLD,42));g.setFill(Color.rgb(255,202,105));g.fillText("VICTORIA",394,236);
        g.setFont(Font.font("Arial",23));g.setFill(Color.WHITE);g.fillText(GameSession.playerName()+"  |  PUNTAJE: "+GameSession.score(),310,302);
        g.setFont(Font.font("Arial",17));g.setFill(Color.LIGHTGRAY);g.fillText("Rodríguez y sus compañeros lograron escapar de la isla.",253,350);
        g.setFont(Font.font("Times New Roman",FontWeight.BOLD,25));g.setFill(hover?Color.rgb(255,70,0):Color.rgb(245,180,100));g.fillText("VOLVER AL MENÚ",365,432);
        g.setFont(Font.font("Arial",13));g.setFill(Color.LIGHTGRAY);g.fillText("Tu puntuación quedó guardada en el Top 10.",350,474);
    }
}
