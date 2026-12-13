package com.TioPablo;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;

/** Interior de la cueva: cobertura, francotiradores, línea de AK y rescate. */
public class CaveLevel {
    private static final int WIDTH=1024, HEIGHT=576, PLAYER_SIZE=48, WORLD_HEIGHT=1440;
    private static final double PATH_LEFT=224,PATH_RIGHT=800,CELL_X=402,CELL_Y=36,CELL_SIZE=220;
    private static final Rectangle2D CELL_TRIGGER=new Rectangle2D(398,42,228,174);
    private final Stage stage;
    private final List<EnemySoldier> enemies=new ArrayList<>();
    private final List<Rectangle2D> cover=new ArrayList<>();
    private final List<Rectangle2D> endWall=new ArrayList<>();
    private Canvas canvas;
    private AnimationTimer loop;
    private Image playerI,playerD,player,sniperI,sniperD,akI,akD,rock,wall,wallCorner,cave,cellImage,heroImage;
    private int playerX=480,playerY=1320,playerHp=100,cameraY;
    private int playerSpeed=3;
    private boolean up,down,left,right,space,enter,rescuePrompt,rescued,rescueComplete,transitioning,advanceJustPressed;
    private int rescueDialogueIndex;
    private long rescueCompleteAt;
    private final String[][] rescueDialogues={
        {"General Ramon","Gracias, creí que moriría aquí!!"},
        {"Tío Pablo","Sabes que nunca te abandonaría, ve al punto de encuentro principal."},
        {"General Ramon","Ok. Sé dónde tienen a Carbajal..."}
    };
    private double fadeAlpha;
    private long lastShot,lastHit,lastFrame;
    private static final long FIRE_DELAY=300, DAMAGE_DELAY=800;

    public CaveLevel(Stage stage){this.stage=stage;}

    public void show(){
        GameAudio.startBattleMusic();
        playerI=img("tio_pablo_I.png");playerD=img("tio_pablo_D.png");player=playerD;
        sniperI=img("soldado_sniper_I.png");sniperD=img("soldado_sniper_D.png");
        akI=img("soldado_ak_I.png");akD=img("soldado_ak_D.png");
        rock=img("piedra.png");wall=img("muro.jpg");wallCorner=img("muroC.jpg");cave=img("cueva.png");
        cellImage=firstImage("celda.png","celda.jpg","cell.png","celda_prision.png");
        heroImage=firstImage("fantastico1.png","fantastico.png","fantástico.png","prisionero.png");
        createCoverAndEnemies();cameraY=Math.max(0,playerY-HEIGHT/2);
        canvas=new Canvas(WIDTH,HEIGHT);Pane root=new Pane(canvas);Scene scene=new Scene(root,WIDTH,HEIGHT);
        scene.setOnKeyPressed(e->key(e.getCode(),true));scene.setOnKeyReleased(e->key(e.getCode(),false));
        stage.setScene(scene);canvas.requestFocus();
        loop=new AnimationTimer(){@Override public void handle(long now){update(now,System.currentTimeMillis());render(canvas.getGraphicsContext2D());}};loop.start();
    }

    private Image img(String name){var url=getClass().getResource("/assets/"+name);return url==null?null:new Image(url.toExternalForm());}
    private Image firstImage(String... names){for(String name:names){Image image=img(name);if(image!=null)return image;}return null;}
    private void createCoverAndEnemies(){
        // Piedras de cobertura quedan fuera de los carriles verticales de tiro de los francotiradores.
        cover.add(new Rectangle2D(250,1010,70,76));
        cover.add(new Rectangle2D(400,1000,70,82));
        cover.add(new Rectangle2D(720,1010,72,76));
        cover.add(new Rectangle2D(454,625,116,100));
        // La pared final deja una abertura central para entrar a la celda.
        endWall.add(new Rectangle2D(PATH_LEFT,40,176,170));
        endWall.add(new Rectangle2D(624,40,PATH_RIGHT-624,170));
        for(int x:new int[]{500,600,700})enemies.add(new EnemySoldier(x,930,false,true));
        for(int i=0;i<10;i++)enemies.add(new EnemySoldier(230+i*58,455,false,false));
    }
    private void key(KeyCode code,boolean pressed){
        if(code==KeyCode.W||code==KeyCode.UP)up=pressed;if(code==KeyCode.S||code==KeyCode.DOWN)down=pressed;
        if(code==KeyCode.A||code==KeyCode.LEFT)left=pressed;if(code==KeyCode.D||code==KeyCode.RIGHT)right=pressed;
        if(code==KeyCode.SPACE){if(pressed&&!space)advanceJustPressed=true;space=pressed;}
        if(code==KeyCode.ENTER){if(pressed&&!enter)advanceJustPressed=true;enter=pressed;}
    }

    private void update(long frameNow,long now){
        if(transitioning){fadeAlpha=Math.min(1,fadeAlpha+0.04);if(fadeAlpha>=1){loop.stop();GameSession.setCheckpoint(GameSession.Checkpoint.CHAPTER2_TUNNEL);new Chapter2Level(stage,Chapter2Level.Scenario.TUNNEL,playerHp).show();}return;}
        double delta=lastFrame==0?1:Math.min(2,(frameNow-lastFrame)/16_666_667.0);lastFrame=frameNow;
        if(!rescuePrompt&&!rescued){int nx=playerX,ny=playerY;int step=(int)Math.max(1,Math.round(playerSpeed*delta));
            if(up&&playerY>32)ny-=step;if(down&&playerY<WORLD_HEIGHT-PLAYER_SIZE)ny+=step;
            if(left&&playerX>PATH_LEFT){nx-=step;if(playerI!=null)player=playerI;}if(right&&playerX<PATH_RIGHT-PLAYER_SIZE){nx+=step;if(playerD!=null)player=playerD;}
            if(!hitsCover(nx,ny)){playerX=nx;playerY=ny;}
            cameraY=Math.max(0,Math.min(WORLD_HEIGHT-HEIGHT,playerY-HEIGHT/2));
            if(space&&now-lastShot>=FIRE_DELAY){bullets.add(new Bullet(playerX+PLAYER_SIZE/2-3,playerY));GameAudio.playShot();lastShot=now;}
            if(allEnemiesDefeated()&&new Rectangle2D(playerX,playerY,PLAYER_SIZE,PLAYER_SIZE).intersects(CELL_TRIGGER))rescuePrompt=true;
        }
        if(rescuePrompt&&!rescued&&advanceJustPressed){rescued=true;GameSession.addScore(500);}
        else if(rescued&&!rescueComplete&&advanceJustPressed){rescueDialogueIndex++;if(rescueDialogueIndex>=rescueDialogues.length){rescueComplete=true;rescueCompleteAt=now;}}
        for(EnemySoldier enemy:enemies)if(enemy.isAlive()&&enemy.canShoot(now)){bullets.add(new Bullet(enemy.getX()+24,enemy.getY()+24,playerX+24,playerY+24,enemy.bulletSpeed(),enemy.bulletDamage()));GameAudio.playShot();}
        for(int i=bullets.size()-1;i>=0;i--){Bullet b=bullets.get(i);b.update();if(b.getY()<cameraY-10||b.getY()>cameraY+HEIGHT+10||b.getX()<0||b.getX()>WIDTH||hitsCover(b.getBounds())){bullets.remove(i);continue;}
            if(b.isFromPlayer()){for(EnemySoldier enemy:enemies)if(enemy.isAlive()&&b.getBounds().intersects(enemy.getBounds())){enemy.takeDamage(b.getDamage());if(!enemy.isAlive())GameSession.addScore(enemy.bulletSpeed()<3?250:100);bullets.remove(i);break;}}
            else if(b.getBounds().intersects(new Rectangle2D(playerX+8,playerY+8,PLAYER_SIZE-16,PLAYER_SIZE-16))){if(now-lastHit>=DAMAGE_DELAY){playerHp=Math.max(0,playerHp-b.getDamage());lastHit=now;}bullets.remove(i);if(playerHp==0){gameOver();return;}}
        }
        if(rescueComplete&&now-rescueCompleteAt>=1600)transitioning=true;
        advanceJustPressed=false;
    }
    private boolean allEnemiesDefeated(){return enemies.stream().noneMatch(EnemySoldier::isAlive);}
    private final List<Bullet> bullets=new ArrayList<>();
    private boolean hitsCover(int x,int y){return hitsCover(new Rectangle2D(x+8,y+16,PLAYER_SIZE-16,PLAYER_SIZE-16))||x<PATH_LEFT||x>PATH_RIGHT-PLAYER_SIZE;}
    private boolean hitsCover(Rectangle2D bounds){if(bounds.getMinX()<PATH_LEFT||bounds.getMaxX()>PATH_RIGHT)return true;for(Rectangle2D obstacle:cover)if(bounds.intersects(obstacle))return true;for(Rectangle2D segment:endWall)if(bounds.intersects(segment))return true;return false;}
    private void gameOver(){loop.stop();GameSession.finalizeScore();new GameOverPanel(stage,()->new CaveLevel(stage).show()).show();}

    private void render(GraphicsContext g){
        g.setFill(Color.rgb(22,20,19));g.fillRect(0,0,WIDTH,HEIGHT);
        // Piso angosto; las paredes laterales se forman con piedra repetida a lo largo del túnel.
        for(int y=0;y<WORLD_HEIGHT;y+=72){double sy=y-cameraY;g.setFill((y/72)%2==0?Color.rgb(52,46,41):Color.rgb(47,42,38));g.fillRect(PATH_LEFT,sy,PATH_RIGHT-PATH_LEFT,72);g.setStroke(Color.rgb(67,58,50,0.35));g.strokeLine(PATH_LEFT,sy+71,PATH_RIGHT,sy+71);}
        g.setFill(Color.rgb(18,17,16));g.fillRect(0,0,PATH_LEFT,HEIGHT);g.fillRect(PATH_RIGHT,0,WIDTH-PATH_RIGHT,HEIGHT);
        for(int y=0;y<WORLD_HEIGHT;y+=224){double sy=y-cameraY;if(wallCorner!=null){g.drawImage(wallCorner,0,sy,PATH_LEFT,224);g.drawImage(wallCorner,PATH_RIGHT,sy,WIDTH-PATH_RIGHT,224);}else{g.setFill(Color.rgb(57,52,49));g.fillRect(0,sy,PATH_LEFT,224);g.fillRect(PATH_RIGHT,sy,WIDTH-PATH_RIGHT,224);}}
        for(Rectangle2D r:cover){double y=r.getMinY()-cameraY;if(rock!=null)g.drawImage(rock,r.getMinX()-12,y-10,r.getWidth()+24,r.getHeight()+20);else{g.setFill(Color.DARKGRAY);g.fillRoundRect(r.getMinX(),y,r.getWidth(),r.getHeight(),22,22);}}
        // Muro terminal con entrada central; Ramón se dibuja detrás de los barrotes de la celda.
        if(wall!=null)g.drawImage(wall,PATH_LEFT,40-cameraY,PATH_RIGHT-PATH_LEFT,170);
        if(heroImage!=null)g.drawImage(heroImage,CELL_X+75,CELL_Y+74-cameraY,66,90);else drawPrisoner(g,CELL_X+75,CELL_Y+92-cameraY);
        if(cellImage!=null)g.drawImage(cellImage,CELL_X,CELL_Y-cameraY,CELL_SIZE,CELL_SIZE);else drawCell(g,CELL_X,CELL_Y-cameraY);
        for(EnemySoldier enemy:enemies){if(enemy.isAlive()){enemy.draw(g,enemy.isSniper()?sniperI:akI,enemy.isSniper()?sniperD:akD,playerX,cameraY);}}
        if(player!=null)g.drawImage(player,playerX,playerY-cameraY,PLAYER_SIZE,PLAYER_SIZE);
        for(Bullet b:bullets){g.setFill(b.isFromPlayer()?Color.YELLOW:(b.getDamage()>10?Color.DARKORANGE:Color.RED));g.fillOval(b.getX(),b.getY()-cameraY,6,6);}
        g.setFill(Color.rgb(0,0,0,0.78));g.fillRoundRect(10,10,440,58,12,12);g.setStroke(Color.ORANGE);g.strokeRoundRect(10,10,440,58,12,12);g.setFont(Font.font("Arial",14));g.setFill(Color.WHITE);g.fillText(GameSession.playerName()+" | HP: "+playerHp+"% | PUNTOS: "+GameSession.score(),22,34);
        long snipers=enemies.stream().filter(e->e.isAlive()&&e.bulletSpeed()<3).count();long ak=enemies.stream().filter(e->e.isAlive()&&e.bulletSpeed()>=3).count();g.fillText("Francotiradores: "+snipers+" | Soldados AK: "+ak,22,56);
        if(transitioning){g.setFill(Color.color(0,0,0,fadeAlpha));g.fillRect(0,0,WIDTH,HEIGHT);}
        if(rescuePrompt&&!rescued)dialog(g,"Fantástico", "¡libérame!  Presiona ESPACIO para abrir la celda.");
        else if(rescued&&!rescueComplete){String[] line=rescueDialogues[rescueDialogueIndex];dialog(g,line[0],line[1]+"  (ESPACIO o ENTER)");}
        if(rescueComplete){dialog(g,"RESCATE COMPLETADO", "fantásticos rescatados 1/3");g.setFont(Font.font("Arial",12));g.setFill(Color.LIGHTGRAY);g.fillText("Preparando el Capítulo 2...",690,HEIGHT-34);}
    }
    private void dialog(GraphicsContext g,String title,String text){double x=120,y=HEIGHT-122,w=WIDTH-240,h=100;g.setFill(Color.rgb(15,10,10,0.92));g.fillRoundRect(x,y,w,h,15,15);g.setStroke(Color.rgb(255,140,0));g.setLineWidth(2);g.strokeRoundRect(x,y,w,h,15,15);g.setFont(Font.font("Times New Roman",javafx.scene.text.FontWeight.BOLD,20));g.setFill(Color.rgb(255,180,80));g.fillText(title,x+20,y+34);g.setFont(Font.font("Arial",16));g.setFill(Color.WHITE);g.fillText(text,x+20,y+68);}
    private void drawCell(GraphicsContext g,double x,double y){g.setFill(Color.rgb(35,31,29));g.fillRect(x,y,150,100);g.setStroke(Color.rgb(150,145,130));g.setLineWidth(5);for(int i=0;i<6;i++)g.strokeLine(x+8+i*27,y,x+8+i*27,y+100);g.strokeLine(x,y+8,x+150,y+8);g.strokeLine(x,y+94,x+150,y+94);}
    private void drawPrisoner(GraphicsContext g,double x,double y){g.setFill(Color.rgb(75,135,92));g.fillOval(x+16,y,22,22);g.fillRoundRect(x+9,y+20,38,42,9,9);}
}
