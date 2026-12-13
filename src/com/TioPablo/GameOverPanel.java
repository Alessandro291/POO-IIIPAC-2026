package com.TioPablo;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/** Pantalla global de derrota. */
public class GameOverPanel {
 private final Stage stage;private final Runnable retry;private String hover="";
 public GameOverPanel(Stage stage,Runnable retry){this.stage=stage;this.retry=retry;}
 public void show(){Canvas c=new Canvas(1024,576);Pane root=new Pane(c);draw(c.getGraphicsContext2D());c.setOnMouseMoved(e->{hover=button(e.getX(),e.getY());draw(c.getGraphicsContext2D());});c.setOnMouseClicked(e->{String b=button(e.getX(),e.getY());if(b.equals("1. REINTENTAR")){GameSession.restartCheckpoint();retry.run();}else if(b.equals("2. SALIR AL MENÚ"))new MainMenu().start(stage);});stage.setScene(new Scene(root,1024,576));}
 private String button(double x,double y){if(x<382||x>642)return "";if(y>=320&&y<=365)return "1. REINTENTAR";if(y>=385&&y<=430)return "2. SALIR AL MENÚ";return "";}
 private void draw(GraphicsContext g){g.setFill(Color.BLACK);g.fillRect(0,0,1024,576);for(int y=0;y<576;y++){double t=y/576.0;g.setFill(Color.color((40*(1-t))/255.0,(5*(1-t))/255.0,(5*(1-t))/255.0));g.fillRect(0,y,1024,1);}g.setFont(Font.font("Times New Roman",FontWeight.BOLD,68));g.setFill(Color.rgb(120,10,0));g.fillText("GAME OVER",294,183);g.setFill(Color.rgb(255,160,40));g.fillText("GAME OVER",292,180);g.setFont(Font.font("Times New Roman",FontPosture.ITALIC,20));g.setFill(Color.LIGHTGRAY);g.fillText("Tío Pablo ha caído en batalla...",382,230);
  String[] labels={"1. REINTENTAR","2. SALIR AL MENÚ"};for(int i=0;i<2;i++){String s=labels[i];g.setFont(Font.font("Times New Roman",FontWeight.BOLD,22));g.setFill(s.equals(hover)?Color.rgb(255,60,0):Color.rgb(245,180,100));g.fillText(s,382,350+i*65);}}
}
