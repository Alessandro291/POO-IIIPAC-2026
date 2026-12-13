package com.TioPablo;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/** Epílogo narrado en la cabaña. */
public final class Chapter3Epilogue {
    private final Stage stage;private int line;
    private final String[][] dialogue={
            {"Tío Pablo","Y así fue como los tres salieron con vida de ese infierno. El Cartel de Santa nunca volvió a meterse con nosotros."},
            {"Nieto","¡Increíble, abuelo! Eres una leyenda."}
    };
    public Chapter3Epilogue(Stage stage){this.stage=stage;}
    public void show(){
        GameSession.setCheckpoint(GameSession.Checkpoint.CHAPTER3_EPILOGUE);
        Image cabin=new Image(getClass().getResource("/assets/gift_intro.gif").toExternalForm());
        ImageView background=new ImageView(cabin);background.setFitWidth(1024);background.setFitHeight(576);background.setPreserveRatio(false);
        Canvas canvas=new Canvas(1024,576);Pane root=new Pane(background,canvas);Scene scene=new Scene(root,1024,576);
        scene.setOnKeyPressed(e->{if(e.getCode()==KeyCode.SPACE||e.getCode()==KeyCode.ENTER){if(line<dialogue.length-1){line++;draw(canvas.getGraphicsContext2D());}else{GameSession.finalizeScore();GameSession.setCheckpoint(GameSession.Checkpoint.VICTORY);new Chapter3Victory(stage).show();}}});
        stage.setTitle("Tío Pablo: Aventuras - Epílogo");stage.setScene(scene);draw(canvas.getGraphicsContext2D());
    }
    private void draw(GraphicsContext g){
        g.setFill(Color.rgb(0,0,0,0.18));g.fillRect(0,0,1024,576);
        g.setFill(Color.rgb(12,8,8,0.92));g.fillRoundRect(76,398,872,144,16,16);g.setStroke(Color.rgb(241,139,32));g.setLineWidth(3);g.strokeRoundRect(76,398,872,144,16,16);
        g.setFont(Font.font("Times New Roman",FontWeight.BOLD,25));g.setFill(Color.rgb(255,180,80));g.fillText(dialogue[line][0],104,440);
        Font body=Font.font("Arial",18);g.setFont(body);g.setFill(Color.WHITE);int baseline=478;
        for(String row:wrap(dialogue[line][1],body,810)){g.fillText(row,104,baseline);baseline+=25;}
        g.setFont(Font.font("Arial",13));g.setFill(Color.LIGHTGRAY);g.fillText("Presiona ESPACIO para continuar",690,528);
    }
    private String[] wrap(String value,Font font,double width){
        java.util.List<String> lines=new java.util.ArrayList<>();StringBuilder row=new StringBuilder();
        for(String word:value.split(" ")){String candidate=row.length()==0?word:row+" "+word;Text measure=new Text(candidate);measure.setFont(font);
            if(measure.getLayoutBounds().getWidth()>width&&row.length()>0){lines.add(row.toString());row=new StringBuilder(word);}else{if(row.length()>0)row.append(' ');row.append(word);}}
        if(row.length()>0)lines.add(row.toString());return lines.toArray(String[]::new);
    }
}
