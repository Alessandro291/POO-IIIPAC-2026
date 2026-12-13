package com.TioPablo;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Los dos escenarios verticales del Capítulo 2. */
public class Chapter2Level {
    public enum Scenario { TUNNEL, CAMP }
    private static final int WIDTH=1024,HEIGHT=576,TILE=32,COLS=32,ROWS=54,WORLD_HEIGHT=ROWS*TILE,PLAYER_SIZE=48;
    private static final int CAMP_LEFT=160,CAMP_RIGHT=864,TUNNEL_LEFT=302,TUNNEL_RIGHT=722;
    private static final long PLAYER_FIRE_RATE=300,SPIKE_DELAY=800;
    private final Stage stage;
    private final Scenario scenario;
    private final List<PlacedObject> objects=new ArrayList<>();
    private final List<EnemySoldier> enemies=new ArrayList<>();
    private final List<Bullet> bullets=new ArrayList<>();
    private final Set<EnemySoldier> tunnelAwake=new HashSet<>();
    private final int[][] tileMap=new int[ROWS][COLS];
    private Canvas canvas;
    private AnimationTimer loop;
    private Image floorTunnel,floorCamp,wallTexture,wallFace,crate,barrel,spikes1,spikes2,stairs,tent,sandbags,rock,cell,carbajal;
    private Image playerI,playerD,player,akI,akD,sniperI,sniperD,heavyI,heavyD;
    private int playerX=480,playerY=WORLD_HEIGHT-72,playerHp,cameraY,maxReachedY,rescueDialogueIndex=-1;
    private boolean up,down,left,right,space,enter,advanceJustPressed,stairsDialogue,rescuePrompt,rescued,rescueComplete,transitioning,campAlerted,chapterTitleActive;
    private long lastPlayerShot,lastSpikeDamage,lastFrame,rescueCompleteAt,chapterTitleStarted;
    private double fadeAlpha;
    private Rectangle2D stairsBounds,stairsTriggerBounds,rescueTentBounds,campSafeBounds;

    private record PlacedObject(Rectangle2D bounds,Image image,int tileType,boolean solid,boolean spikes) { }

    public Chapter2Level(Stage stage,Scenario scenario){this(stage,scenario,100);}
    public Chapter2Level(Stage stage,Scenario scenario,int playerHp){this.stage=stage;this.scenario=scenario;this.playerHp=playerHp;}

    public void show(){
        GameAudio.startBattleMusic();
        floorTunnel=img("suelo_tunel.jpg");floorCamp=img("suelo_campamento.jpg");wallTexture=img("muroC.jpg");wallFace=img("muro.jpg");
        crate=img("caja_madera.png");barrel=img("barril.png");spikes1=img("pua1.png");spikes2=img("pua2.png");
        stairs=img("escaleras.png");tent=img("tienda_campana.png");sandbags=img("barricada.png");rock=img("piedra.png");
        cell=img("celda.png");carbajal=img("Carbajal.png");
        playerI=img("tio_pablo_I.png");playerD=img("tio_pablo_D.png");player=playerD;
        akI=img("soldado_ak_I.png");akD=img("soldado_ak_D.png");
        sniperI=img("soldado_sniper_I.png");sniperD=img("soldado_sniper_D.png");
        heavyI=img("soldado_pesado_I.png");heavyD=img("soldado_pesado_D.png");
        initializeMap();
        if(scenario==Scenario.TUNNEL)buildTunnel();else buildCamp();
        placeEnemies();
        maxReachedY=playerY;cameraY=Math.max(0,Math.min(WORLD_HEIGHT-HEIGHT,playerY-HEIGHT/2));
        chapterTitleActive=scenario==Scenario.TUNNEL;chapterTitleStarted=System.nanoTime();
        GameSession.setCheckpoint(scenario==Scenario.TUNNEL?GameSession.Checkpoint.CHAPTER2_TUNNEL:GameSession.Checkpoint.CHAPTER2_CAMP);
        canvas=new Canvas(WIDTH,HEIGHT);Pane root=new Pane(canvas);Scene scene=new Scene(root,WIDTH,HEIGHT);
        scene.setOnKeyPressed(e->key(e.getCode(),true));scene.setOnKeyReleased(e->key(e.getCode(),false));
        stage.setTitle("Tío Pablo: Aventuras - Capítulo 2");stage.setScene(scene);canvas.requestFocus();
        loop=new AnimationTimer(){@Override public void handle(long now){update(now,System.currentTimeMillis());render(canvas.getGraphicsContext2D());}};loop.start();
    }

    private Image img(String name){var url=getClass().getResource("/assets/"+name);return url==null?null:new Image(url.toExternalForm());}
    private void initializeMap(){
        for(int[] row:tileMap)Arrays.fill(row,2);
        for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++)if(c<TILE_COL(pathLeft())||c>=TILE_COL(pathRight()))tileMap[r][c]=0;
    }
    private int pathLeft(){return scenario==Scenario.TUNNEL?TUNNEL_LEFT:CAMP_LEFT;}
    private int pathRight(){return scenario==Scenario.TUNNEL?TUNNEL_RIGHT:CAMP_RIGHT;}
    private int TILE_COL(int px){return px/TILE;}
    private void addObject(double x,double y,double w,double h,Image image,int tileType,boolean solid,boolean spikes){
        Rectangle2D bounds=new Rectangle2D(x,y,w,h);objects.add(new PlacedObject(bounds,image,tileType,solid,spikes));
        if(solid){int c0=Math.max(0,(int)(x/TILE)),c1=Math.min(COLS-1,(int)((x+w-1)/TILE));int r0=Math.max(0,(int)(y/TILE)),r1=Math.min(ROWS-1,(int)((y+h-1)/TILE));for(int r=r0;r<=r1;r++)for(int c=c0;c<=c1;c++)tileMap[r][c]=tileType;}
    }
    private void buildTunnel(){
        // El túnel solo usa piedras y púas; muro y escalera cierran el extremo superior.
        stairsBounds=new Rectangle2D(412,-72,200,302);stairsTriggerBounds=new Rectangle2D(430,188,164,92);
        // Cierre físico transversal: la escalera marca el punto de salida y activa la transición.
        addObject(288,0,416,212,null,5,true,false);
        addObject(332,1435,64,54,rock,8,true,false);addObject(620,1260,64,54,rock,8,true,false);
        addObject(445,1030,64,54,rock,8,true,false);addObject(330,835,64,54,rock,8,true,false);
        addObject(620,650,64,54,rock,8,true,false);addObject(445,455,64,54,rock,8,true,false);
        addObject(625,270,64,54,rock,8,true,false);
        addObject(430,1515,118,28,spikes1,6,false,true);addObject(560,1160,118,28,spikes2,6,false,true);
        addObject(360,930,118,28,spikes2,6,false,true);addObject(470,750,118,28,spikes1,6,false,true);
        addObject(345,550,118,28,spikes1,6,false,true);addObject(525,350,118,28,spikes2,6,false,true);
    }
    private void buildCamp(){
        stairsBounds=null;stairsTriggerBounds=null;
        // Carpas de escala moderada; la huella de colisión solo ocupa su base.
        addObject(160,1460,154,62,sandbags,7,true,false);
        addTent(205,1370,158,132);addTent(630,1110,158,132);addTent(205,820,158,132);addTent(630,520,158,132);
        rescueTentBounds=new Rectangle2D(408,70,208,150);addTent(408,70,208,150);
        // Las coberturas quedan en los costados, fuera de los carriles verticales de tiro.
        addObject(650,1480,164,48,sandbags,7,true,false);addObject(160,1205,164,48,sandbags,7,true,false);
        addObject(650,925,164,48,sandbags,7,true,false);addObject(160,645,164,48,sandbags,7,true,false);
        addObject(286,1260,62,54,rock,8,true,false);addObject(680,1000,62,54,rock,8,true,false);
        addObject(280,700,62,54,rock,8,true,false);addObject(650,360,62,54,rock,8,true,false);
        // Cajas apiladas y barriles en los laterales, sin cerrar las rutas de combate.
        addObject(370,1360,54,50,crate,3,true,false);addObject(386,1340,54,50,crate,3,true,false);
        addObject(800,1080,54,50,crate,3,true,false);addObject(330,770,54,50,crate,3,true,false);
        addObject(710,790,54,50,crate,3,true,false);addObject(726,770,54,50,crate,3,true,false);
        addObject(330,1530,54,50,crate,3,true,false);addObject(346,1510,54,50,crate,3,true,false);
        addObject(246,1055,54,50,crate,3,true,false);addObject(262,1035,54,50,crate,3,true,false);
        addObject(370,810,54,50,crate,3,true,false);addObject(386,790,54,50,crate,3,true,false);
        addObject(800,500,54,50,crate,3,true,false);addObject(816,480,42,48,barrel,4,true,false);
        addObject(180,1320,42,48,barrel,4,true,false);addObject(800,1120,42,48,barrel,4,true,false);
        addObject(180,960,42,48,barrel,4,true,false);addObject(800,820,42,48,barrel,4,true,false);
        addObject(330,650,42,48,barrel,4,true,false);addObject(600,680,42,48,barrel,4,true,false);
        addObject(370,505,42,48,barrel,4,true,false);addObject(760,350,42,48,barrel,4,true,false);
        // Entrada por la esquina inferior izquierda; la barricada queda delante de Pablo.
        playerX=190;playerY=WORLD_HEIGHT-180;campSafeBounds=new Rectangle2D(160,WORLD_HEIGHT-280,220,280);
    }
    private void addTent(double x,double y,double w,double h){
        addObject(x,y,w,h,tent,9,false,false);
        // La colisión queda en una base angosta: permite rodear la carpa sin atascar al jugador.
        addObject(x+44,y+h-20,w-88,16,null,9,true,false);
    }

    private void placeEnemies(){
        if(scenario==Scenario.TUNNEL){
            int[][] ak={{342,1460},{642,1320},{470,1150},{342,970},{640,850},{470,690},{342,520},{640,430},{520,330},{480,220}};
            for(int i=0;i<ak.length;i++)placeFixed(ak[i][0],ak[i][1],i%2==0,EnemySoldier.Type.AK);
        }else{
            // Tres líneas de tiro despejadas: el jugador puede alinearse sin que los sacos tapen a los enemigos.
            int[][] ak={{450,1200},{450,1100},{450,1000},{450,900},{450,800},{450,700},{450,600},{450,500},{450,400},{450,300}};
            int[][] snipers={{510,1150},{510,900},{510,650},{510,400}};
            int[][] heavy={{560,1050},{560,750},{560,450}};
            for(int i=0;i<ak.length;i++)placeFixed(ak[i][0],ak[i][1],i%2==0,EnemySoldier.Type.AK);
            for(int[] p:snipers)placeFixed(p[0],p[1],false,EnemySoldier.Type.SNIPER);
            for(int[] p:heavy)placeFixed(p[0],p[1],true,EnemySoldier.Type.HEAVY);
        }
    }
    /** Si una imagen ocupa una posición propuesta, busca otra posición fija y cercana, sin usar azar. */
    private void placeFixed(int x,int y,boolean mobile,EnemySoldier.Type type){
        int enemyWidth=EnemySoldier.widthFor(type),enemyHeight=EnemySoldier.heightFor(type);
        int[] dx={0,96,-96,192,-192,0,96,-96,160,-160};
        int[] dy={0,0,0,0,0,-88,-88,-88,88,88};
        for(int i=0;i<dx.length;i++){int px=x+dx[i],py=y+dy[i];Rectangle2D bounds=new Rectangle2D(px,py,enemyWidth,enemyHeight);
            if(px<pathLeft()||px+enemyWidth>pathRight()||py<0||py+enemyHeight>WORLD_HEIGHT)continue;
            boolean blocked=false;for(PlacedObject object:objects)if(bounds.intersects(object.bounds())){blocked=true;break;}
            if(!blocked)for(EnemySoldier other:enemies)if(bounds.intersects(other.getBounds())){blocked=true;break;}
            if(!blocked){enemies.add(new EnemySoldier(px,py,mobile,type));return;}
        }
        System.err.println("No se encontró una casilla libre para un enemigo en Capítulo 2: "+x+","+y);
    }

    private void key(KeyCode code,boolean pressed){
        if(code==KeyCode.W||code==KeyCode.UP)up=pressed;if(code==KeyCode.S||code==KeyCode.DOWN)down=pressed;
        if(code==KeyCode.A||code==KeyCode.LEFT)left=pressed;if(code==KeyCode.D||code==KeyCode.RIGHT)right=pressed;
        if(code==KeyCode.SPACE){if(pressed&&!space)advanceJustPressed=true;space=pressed;}
        if(code==KeyCode.ENTER||code==KeyCode.E){if(pressed&&!enter)advanceJustPressed=true;enter=pressed;}
    }
    private void update(long frameNow,long now){
        if(transitioning){fadeAlpha=Math.min(1,fadeAlpha+0.04);if(fadeAlpha>=1){loop.stop();if(scenario==Scenario.TUNNEL){GameSession.setCheckpoint(GameSession.Checkpoint.CHAPTER2_CAMP);new Chapter2Level(stage,Scenario.CAMP,playerHp).show();}else{GameSession.setCheckpoint(GameSession.Checkpoint.CHAPTER3_PERIMETER);new Chapter3Level(stage,Chapter3Level.Scenario.PERIMETER,playerHp).show();}}return;}
        if(chapterTitleActive){if((frameNow-chapterTitleStarted)/1_000_000_000.0>=3.4)chapterTitleActive=false;advanceJustPressed=false;return;}
        double delta=lastFrame==0?1:Math.min(2,(frameNow-lastFrame)/16_666_667.0);lastFrame=frameNow;
        boolean dialogOpen=stairsDialogue||rescuePrompt||rescueDialogueIndex>=0||rescueComplete;
        if(!dialogOpen){int step=(int)Math.max(1,Math.round(3*delta));int nx=playerX,ny=playerY;
            if(up&&playerY>32)ny-=step;
            if(down&&playerY<maxReachedY+220&&playerY<WORLD_HEIGHT-PLAYER_SIZE)ny+=step;
            if(left&&playerX>pathLeft()){nx-=step;if(playerI!=null)player=playerI;}
            if(right&&playerX<pathRight()-PLAYER_SIZE){nx+=step;if(playerD!=null)player=playerD;}
            if(!collidesPlayer(nx,ny)){playerX=nx;playerY=ny;}
            if(playerY<maxReachedY)maxReachedY=playerY;
            cameraY=Math.max(0,Math.min(WORLD_HEIGHT-HEIGHT,playerY-HEIGHT/2));
            if(space&&now-lastPlayerShot>=PLAYER_FIRE_RATE){bullets.add(new Bullet(playerX+PLAYER_SIZE/2-3,playerY));GameAudio.playShot();lastPlayerShot=now;}
            if(scenario==Scenario.TUNNEL&&allEnemiesDefeated()&&new Rectangle2D(playerX,playerY,PLAYER_SIZE,PLAYER_SIZE).intersects(stairsTriggerBounds))stairsDialogue=true;
            if(scenario==Scenario.CAMP&&!campAlerted&&!safeAtCampStart())campAlerted=true;
            if(scenario==Scenario.CAMP&&allEnemiesDefeated()&&nearRescueTent())rescuePrompt=true;
        }
        if(stairsDialogue&&advanceJustPressed)transitioning=true;
        if(rescuePrompt&&!rescued&&advanceJustPressed){rescued=true;rescueDialogueIndex=0;GameSession.addScore(500);}
        else if(rescueDialogueIndex>=0&&advanceJustPressed){if(rescueDialogueIndex<2)rescueDialogueIndex++;else{rescueDialogueIndex=-1;rescueComplete=true;rescueCompleteAt=now;}}
        for(EnemySoldier enemy:enemies)if(enemy.isAlive()){
            if(scenario==Scenario.TUNNEL&&!tunnelEnemyEngaged(enemy))continue;
            if(scenario==Scenario.CAMP&&!campAlerted)continue;
            enemy.update(playerX,playerY,tileMap,TILE);
            // Igual que en el Capítulo 1: todos disparan por su cooldown, incluso sin línea de visión.
            if(enemy.canShoot(now)){
                if(enemy.isHeavy()){
                    bullets.add(new Bullet(enemy.getCenterX(),enemy.getCenterY(),playerX+24-90,playerY+24,enemy.bulletSpeed(),enemy.bulletDamage()));
                    bullets.add(new Bullet(enemy.getCenterX(),enemy.getCenterY(),playerX+24,playerY+24,enemy.bulletSpeed(),enemy.bulletDamage()));
                    bullets.add(new Bullet(enemy.getCenterX(),enemy.getCenterY(),playerX+24+90,playerY+24,enemy.bulletSpeed(),enemy.bulletDamage()));
                }else bullets.add(new Bullet(enemy.getCenterX(),enemy.getCenterY(),playerX+24,playerY+24,enemy.bulletSpeed(),enemy.bulletDamage()));
                GameAudio.playShot();
            }
        }
        for(int i=bullets.size()-1;i>=0;i--){Bullet b=bullets.get(i);b.update();
            if(b.getY()<cameraY-10||b.getY()>cameraY+HEIGHT+10||b.getX()<pathLeft()||b.getX()>pathRight()||bulletHitsObject(b.getBounds())){bullets.remove(i);continue;}
            if(b.isFromPlayer()){
                for(EnemySoldier enemy:enemies)if(enemy.isAlive()&&b.getBounds().intersects(enemy.getBounds())){enemy.takeDamage(b.getDamage());if(!enemy.isAlive())GameSession.addScore(enemy.isSniper()?250:enemy.isHeavy()?400:100);bullets.remove(i);break;}
            }else if(b.getBounds().intersects(new Rectangle2D(playerX+8,playerY+8,PLAYER_SIZE-16,PLAYER_SIZE-16))){if(now-lastSpikeDamage>=SPIKE_DELAY){playerHp=Math.max(0,playerHp-b.getDamage());lastSpikeDamage=now;}bullets.remove(i);if(playerHp<=0){gameOver();return;}}
        }
        if(scenario==Scenario.TUNNEL&&playerHp>0){for(PlacedObject object:objects)if(object.spikes()&&new Rectangle2D(playerX+8,playerY+8,PLAYER_SIZE-16,PLAYER_SIZE-16).intersects(object.bounds())&&now-lastSpikeDamage>=SPIKE_DELAY){playerHp=Math.max(0,playerHp-10);lastSpikeDamage=now;if(playerHp==0){gameOver();return;}break;}}
        if(rescueComplete&&now-rescueCompleteAt>=1600)transitioning=true;
        advanceJustPressed=false;
    }
    private boolean safeAtCampStart(){return campSafeBounds!=null&&campSafeBounds.contains(playerX+PLAYER_SIZE/2.0,playerY+PLAYER_SIZE/2.0);}
    private boolean nearRescueTent(){return rescueTentBounds!=null&&new Rectangle2D(playerX-68,playerY-68,PLAYER_SIZE+136,PLAYER_SIZE+136).intersects(rescueTentBounds);}
    private boolean tunnelEnemyEngaged(EnemySoldier enemy){
        double verticalGap=playerY-enemy.getY();
        if(verticalGap< -50||verticalGap>300)return false;
        return tunnelAwake.add(enemy)||tunnelAwake.contains(enemy);
    }
    private boolean allEnemiesDefeated(){return enemies.stream().noneMatch(EnemySoldier::isAlive);}
    private boolean collidesPlayer(int x,int y){Rectangle2D bounds=new Rectangle2D(x+8,y+12,PLAYER_SIZE-16,PLAYER_SIZE-20);if(bounds.getMinX()<pathLeft()||bounds.getMaxX()>pathRight())return true;for(PlacedObject object:objects)if(object.solid()&&bounds.intersects(object.bounds()))return true;return false;}
    private boolean bulletHitsObject(Rectangle2D bullet){for(PlacedObject object:objects)if(object.solid()&&bullet.intersects(object.bounds()))return true;return false;}
    private void gameOver(){loop.stop();GameSession.finalizeScore();new GameOverPanel(stage,()->new Chapter2Level(stage,scenario,100).show()).show();}

    private void render(GraphicsContext g){
        Image ground=scenario==Scenario.TUNNEL?floorTunnel:floorCamp;g.setFill(Color.rgb(40,38,35));g.fillRect(0,0,WIDTH,HEIGHT);
        int firstRow=Math.max(0,cameraY/TILE),lastRow=Math.min(ROWS-1,(cameraY+HEIGHT)/TILE+1);
        for(int r=firstRow;r<=lastRow;r++)for(int c=0;c<COLS;c++){double x=c*TILE,y=r*TILE-cameraY;int tile=tileMap[r][c];Image texture=(tile==0)?wallTexture:ground;if(texture!=null)g.drawImage(texture,x,y,TILE,TILE);else{g.setFill(tile==0?Color.rgb(48,45,42):Color.rgb(91,78,64));g.fillRect(x,y,TILE,TILE);}}
        for(int i=0;i<objects.size();i++){PlacedObject object=objects.get(i);double x=object.bounds().getMinX(),y=object.bounds().getMinY()-cameraY;Image image=object.image();if(object.spikes())image=(i%2==0?spikes1:spikes2);if(image!=null)g.drawImage(image,x,y,object.bounds().getWidth(),object.bounds().getHeight());}
        if(scenario==Scenario.TUNNEL){drawTunnelEndWall(g);if(stairs!=null)g.drawImage(stairs,stairsBounds.getMinX(),stairsBounds.getMinY()-cameraY,stairsBounds.getWidth(),stairsBounds.getHeight());}
        if(scenario==Scenario.CAMP&&rescued&&carbajal!=null)g.drawImage(carbajal,rescueTentBounds.getMinX()+96,rescueTentBounds.getMaxY()-cameraY,48,48);
        for(EnemySoldier enemy:enemies)if(enemy.isAlive()){
            if(scenario==Scenario.TUNNEL&&!tunnelAwake.contains(enemy))continue;
            Image eI=enemy.isSniper()?sniperI:enemy.isHeavy()?heavyI:akI;
            Image eD=enemy.isSniper()?sniperD:enemy.isHeavy()?heavyD:akD;
            enemy.draw(g,eI,eD,playerX,cameraY);
        }
        if(player!=null)g.drawImage(player,playerX,playerY-cameraY,PLAYER_SIZE,PLAYER_SIZE);
        if(scenario==Scenario.CAMP){for(PlacedObject object:objects)if(object.bounds().getMinX()==160&&object.bounds().getMinY()==1460&&object.image()!=null)g.drawImage(object.image(),object.bounds().getMinX(),object.bounds().getMinY()-cameraY,object.bounds().getWidth(),object.bounds().getHeight());}
        for(Bullet b:bullets){g.setFill(b.isFromPlayer()?Color.YELLOW:b.getDamage()>20?Color.DARKORANGE:b.getDamage()<10?Color.LIGHTGREEN:Color.RED);g.fillOval(b.getX(),b.getY()-cameraY,6,6);}
        drawHud(g);
        if(transitioning){g.setFill(Color.color(0,0,0,fadeAlpha));g.fillRect(0,0,WIDTH,HEIGHT);}
        if(stairsDialogue)dialog(g,"Tío Pablo","Estas escaleras llevan directo a su base... Es hora de sacar a Carbajal. (Presiona ESPACIO para continuar)");
        if(scenario==Scenario.CAMP&&allEnemiesDefeated()&&!rescuePrompt)dialog(g,"Carbajal","¡Hey! ¡Por aquí...");
        if(rescuePrompt&&!rescued)dialog(g,"Carbajal","Libérame, estoy esposado. (Presiona ESPACIO o ENTER para liberar)");
        if(rescueDialogueIndex==0)dialog(g,"Carbajal","Gracias, Pablo. Te extrañé. (ESPACIO o ENTER)");
        if(rescueDialogueIndex==1)dialog(g,"Tío Pablo","Reúnete con el general en el punto de encuentro. Iré por Rodríguez. (ESPACIO o ENTER)");
        if(rescueDialogueIndex==2)dialog(g,"Carbajal","Cuídate, los esperaremos hasta el final... (ESPACIO o ENTER)");
        if(rescueComplete)dialog(g,"RESCATE COMPLETADO","Fantásticos rescatados: 2/3");
        if(chapterTitleActive)drawChapterTitle(g);
    }
    private void drawChapterTitle(GraphicsContext g){
        double elapsed=(System.nanoTime()-chapterTitleStarted)/1_000_000_000.0;
        double alpha=Math.min(1,elapsed/0.65);if(elapsed>2.65)alpha=Math.max(0,(3.4-elapsed)/0.75);
        g.save();g.setGlobalAlpha(alpha);g.setFill(Color.rgb(0,0,0,0.82));g.fillRect(0,0,WIDTH,HEIGHT);
        g.setFont(Font.font("Times New Roman",javafx.scene.text.FontWeight.BOLD,50));g.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        g.setEffect(new DropShadow(24,Color.rgb(255,55,0,0.9)));g.setStroke(Color.rgb(91,32,10));g.setLineWidth(2);
        g.strokeText("CAPÍTULO 2: CARBAJAL",WIDTH/2.0,HEIGHT/2.0+12);
        g.setFill(new LinearGradient(0,0,0,1,true,CycleMethod.NO_CYCLE,new Stop(0,Color.rgb(255,230,155)),new Stop(0.48,Color.rgb(245,150,45)),new Stop(1,Color.rgb(150,35,12))));
        g.fillText("CAPÍTULO 2: CARBAJAL",WIDTH/2.0,HEIGHT/2.0+12);g.restore();
    }
    private void drawTunnelEndWall(GraphicsContext g){
        if(wallFace!=null){
            // Banda horizontal del muro real (768x1344), ajustada sin deformación al ancho del túnel.
            g.drawImage(wallFace,0,400,768,397,288,-3-cameraY,416,215);
        }
    }
    private void drawHud(GraphicsContext g){
        g.setFill(Color.rgb(0,0,0,0.78));g.fillRoundRect(10,10,460,62,12,12);g.setStroke(Color.ORANGE);g.strokeRoundRect(10,10,460,62,12,12);g.setFont(Font.font("Arial",14));g.setFill(Color.WHITE);
        g.fillText(GameSession.playerName()+" | HP: "+playerHp+"% | PUNTOS: "+GameSession.score(),22,34);
        long ak=enemies.stream().filter(e->e.isAlive()&&!e.isSniper()&&!e.isHeavy()).count();long snipers=enemies.stream().filter(e->e.isAlive()&&e.isSniper()).count();long heavy=enemies.stream().filter(e->e.isAlive()&&e.isHeavy()).count();
        g.fillText("AK: "+ak+" | Francotiradores: "+snipers+" | Pesados: "+heavy,22,57);
    }
    private void dialog(GraphicsContext g,String title,String text){double x=90,y=HEIGHT-126,w=WIDTH-180,h=104;g.setFill(Color.rgb(15,10,10,0.94));g.fillRoundRect(x,y,w,h,16,16);g.setStroke(Color.rgb(255,140,0));g.setLineWidth(2);g.strokeRoundRect(x,y,w,h,16,16);g.setFont(Font.font("Times New Roman",javafx.scene.text.FontWeight.BOLD,20));g.setFill(Color.rgb(255,180,80));g.fillText(title,x+20,y+34);g.setFont(Font.font("Arial",16));g.setFill(Color.WHITE);g.fillText(text,x+20,y+72);}
}
