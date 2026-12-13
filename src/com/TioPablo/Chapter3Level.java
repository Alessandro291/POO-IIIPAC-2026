package com.TioPablo;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Capítulo final: perímetro militar, costa, rescate de Rodríguez y escape. */
public final class Chapter3Level {
    public enum Scenario { PERIMETER, COAST }
    private static final int WIDTH=1024,HEIGHT=576,TILE=32,COLS=32,ROWS=54,WORLD=ROWS*TILE,PLAYER=48;
    private static final int LEFT=160,RIGHT=864;
    private final Stage stage;private final Scenario scenario;private final int[][] map=new int[ROWS][COLS];
    private final List<EnemySoldier> enemies=new ArrayList<>();private final List<Bullet> bullets=new ArrayList<>();private final List<Obj> objects=new ArrayList<>();
    private Canvas canvas;private AnimationTimer loop;
    private Image floor,sea,sand,shore,wall,crate,barrel,tent,barricade,rock,palm,spike1,spike2,gate,cell,rodriguez,boat,ramon,carbajal;
    private Image playerI,playerD,player,akI,akD,sniperI,sniperD,heavyI,heavyD;
    private int playerX=480,playerY=1650,hp,cameraY,maxY,allyX=470,allyY=1350,rescueState;
    private boolean up,down,left,right,space,enter,advance,gatePrompt,escapePrompt,boatEscaping,transitioning,chapterTitleActive;
    private long lastFrame,lastPlayerShot,lastSpikeDamage,lastAllyShot,stateAt,chapterTitleStarted,combatStartsAt;
    private double fade;
    private double boatX=430,boatY=10;
    private Rectangle2D gateTrigger,cellTrigger,boatTrigger;
    private record Obj(Rectangle2D bounds,Image image,boolean solid,boolean spikes) { }

    public Chapter3Level(Stage stage,Scenario scenario){this(stage,scenario,100);}
    public Chapter3Level(Stage stage,Scenario scenario,int hp){this.stage=stage;this.scenario=scenario;this.hp=hp;}

    public void show(){
        GameAudio.startBattleMusic();
        floor=img("suelo_campamento.jpg");sea=null;sand=null;shore=null;wall=img("muro.jpg");
        crate=img("caja_madera.png");barrel=img("barril.png");tent=img("tienda_campana.png");barricade=img("barricada.png");rock=img("piedra.png");palm=img("palmera.png");
        spike1=img("pua1.png");spike2=img("pua2.png");gate=img("porton.png");cell=img("celda.png");rodriguez=img("Rodriguez.png");boat=img("lancha.png");ramon=img("fantastico1.png");carbajal=img("Carbajal.png");
        playerI=img("tio_pablo_I.png");playerD=img("tio_pablo_D.png");player=playerD;akI=img("soldado_ak_I.png");akD=img("soldado_ak_D.png");
        sniperI=img("soldado_sniper_I.png");sniperD=img("soldado_sniper_D.png");heavyI=img("soldado_pesado_I.png");heavyD=img("soldado_pesado_D.png");
        for(int[] row:map)Arrays.fill(row,2);for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++)if(c<LEFT/TILE||c>=RIGHT/TILE)map[r][c]=0;
        if(scenario==Scenario.PERIMETER){buildPerimeter();playerX=480;playerY=WORLD-78;GameSession.setCheckpoint(GameSession.Checkpoint.CHAPTER3_PERIMETER);}
        else{buildCoast();playerX=480;playerY=WORLD-78;allyX=348;allyY=1580;GameSession.setCheckpoint(GameSession.Checkpoint.CHAPTER3_COAST);}
        placeEnemies();maxY=playerY;cameraY=Math.max(0,Math.min(WORLD-HEIGHT,playerY-HEIGHT/2));
        chapterTitleActive=scenario==Scenario.PERIMETER;chapterTitleStarted=System.nanoTime();
        // En el perímetro, la espera inicia al terminar el título; la costa espera desde su entrada.
        combatStartsAt=chapterTitleActive?Long.MAX_VALUE:System.currentTimeMillis()+5000;
        canvas=new Canvas(WIDTH,HEIGHT);Scene scene=new Scene(new Pane(canvas),WIDTH,HEIGHT);scene.setOnKeyPressed(e->key(e.getCode(),true));scene.setOnKeyReleased(e->key(e.getCode(),false));
        stage.setTitle("Tío Pablo: Aventuras - Capítulo 3");stage.setResizable(false);stage.setScene(scene);canvas.requestFocus();
        loop=new AnimationTimer(){@Override public void handle(long now){update(now,System.currentTimeMillis());render(canvas.getGraphicsContext2D());}};loop.start();
    }
    private Image img(String file){var url=getClass().getResource("/assets/"+file);return url==null?null:new Image(url.toExternalForm());}
    private void obj(double x,double y,double w,double h,Image image,boolean solid,boolean spikes){Rectangle2D b=new Rectangle2D(x,y,w,h);objects.add(new Obj(b,image,solid,spikes));if(solid){int c0=Math.max(0,(int)(x/TILE)),c1=Math.min(COLS-1,(int)((x+w-1)/TILE)),r0=Math.max(0,(int)(y/TILE)),r1=Math.min(ROWS-1,(int)((y+h-1)/TILE));for(int r=r0;r<=r1;r++)for(int c=c0;c<=c1;c++)map[r][c]=3;}}
    private void buildPerimeter(){
        // El portón ocupa todo el ancho del sendero y cierra visualmente sus bordes.
        // El área de interacción queda justo delante para que no se solape con el muro.
        gateTrigger=new Rectangle2D(300,260,424,100);obj(LEFT,32,RIGHT-LEFT,228,gate,true,false);
        // Puestos laterales, con el eje central despejado hasta el portón.
        obj(180,1420,150,54,barricade,true,false);obj(684,1230,150,54,barricade,true,false);obj(180,1010,150,54,barricade,true,false);obj(684,790,150,54,barricade,true,false);obj(180,570,150,54,barricade,true,false);
        addTent(600,1370,150,122);addTent(222,880,150,122);addTent(600,480,150,122);
        obj(800,1370,48,52,crate,true,false);obj(816,1350,48,52,crate,true,false);obj(230,1190,42,48,barrel,true,false);obj(760,970,42,48,barrel,true,false);
        obj(772,750,42,48,barrel,true,false);obj(240,520,42,48,barrel,true,false);obj(520,1120,116,26,spike1,false,true);obj(370,690,116,26,spike2,false,true);
        // Palmeras ornamentales pegadas a los márgenes; el carril central queda libre.
        obj(166,1280,72,92,palm,false,false);obj(786,1160,72,92,palm,false,false);
        obj(166,930,72,92,palm,false,false);obj(786,720,72,92,palm,false,false);
        obj(166,430,72,92,palm,false,false);obj(786,340,72,92,palm,false,false);
    }
    private void addTent(double x,double y,double w,double h){
        // La huella de la carpa debe impedir que Pablo se meta dentro de su imagen.
        obj(x,y,w,h,tent,false,false);
        obj(x+10,y+8,w-20,h-8,null,true,false);
    }
    private void buildCoast(){
        // La celda queda junto al punto de llegada (Pablo aparece en x=480, y=1650), a su derecha.
        cellTrigger=new Rectangle2D(220,1510,245,180);obj(280,1530,184,150,cell,true,false);
        // Cobertura escalonada en ambos flancos; se mantienen libres el spawn y varios pasos entre grupos.
        obj(180,1470,148,52,barricade,true,false);obj(696,1190,148,52,barricade,true,false);obj(180,900,148,52,barricade,true,false);obj(696,660,148,52,barricade,true,false);
        obj(350,1350,148,52,barricade,true,false);obj(696,980,148,52,barricade,true,false);obj(350,560,148,52,barricade,true,false);
        obj(180,1250,148,52,barricade,true,false);obj(696,820,148,52,barricade,true,false);obj(180,430,148,52,barricade,true,false);
        obj(230,1150,42,48,barrel,true,false);obj(750,1030,42,48,barrel,true,false);obj(760,820,54,50,crate,true,false);obj(776,800,54,50,crate,true,false);
        obj(250,1260,54,50,crate,true,false);obj(266,1240,54,50,crate,true,false);obj(800,1390,54,50,crate,true,false);obj(230,640,54,50,crate,true,false);obj(246,620,54,50,crate,true,false);
        obj(780,1250,54,50,crate,true,false);obj(796,1230,54,50,crate,true,false);obj(330,1060,54,50,crate,true,false);obj(346,1040,54,50,crate,true,false);obj(770,580,54,50,crate,true,false);obj(786,560,54,50,crate,true,false);
        obj(230,720,42,48,barrel,true,false);obj(780,720,42,48,barrel,true,false);obj(700,480,62,54,rock,true,false);obj(260,460,62,54,rock,true,false);obj(510,1080,62,54,rock,true,false);
        obj(360,1450,62,54,rock,true,false);obj(790,1100,62,54,rock,true,false);obj(430,900,62,54,rock,true,false);obj(280,800,62,54,rock,true,false);obj(590,640,62,54,rock,true,false);obj(490,300,62,54,rock,true,false);
        // Palmeras a lo largo de las orillas y alrededor de la celda, como vegetación decorativa.
        obj(180,1515,72,92,palm,false,false);obj(470,1515,72,92,palm,false,false);
        obj(182,1370,72,92,palm,false,false);obj(780,1320,72,92,palm,false,false);obj(182,1080,72,92,palm,false,false);obj(780,920,72,92,palm,false,false);
        obj(182,760,72,92,palm,false,false);obj(780,680,72,92,palm,false,false);obj(182,500,72,92,palm,false,false);obj(780,390,72,92,palm,false,false);
        // Mar, orilla y arena; la llegada a la lancha queda centrada y despejada.
        boatTrigger=new Rectangle2D(390,205,244,105);
    }
    private void placeEnemies(){
        int[][] ak,sn,heavy;
        if(scenario==Scenario.PERIMETER){
            // Carriles verticales de tiro accesibles desde abajo; alturas alternadas para romper las filas.
            ak=new int[][]{{380,1120},{650,1010},{480,875},{350,720},{670,585},{500,390}};
            sn=new int[][]{{620,1130},{400,805},{620,520}};heavy=new int[][]{{510,945},{350,445}};
        }else{
            // Varios carriles de tiro, alternando izquierda, centro y derecha a distintas alturas.
            ak=new int[][]{{380,1380},{600,1250},{500,1100},{350,960},{620,820},{470,700},{650,580},{370,460},{650,330},{460,220}};
            sn=new int[][]{{650,1320},{420,1050},{680,900},{350,560},{560,420}};heavy=new int[][]{{500,1160},{350,760},{630,500}};
        }
        for(int i=0;i<ak.length;i++){int[] p=ak[i];boolean mobile=i%2==0;int before=enemies.size();addEnemy(p[0],p[1],mobile,EnemySoldier.Type.AK);if(!mobile&&enemies.size()>before)addFlankCover(enemies.get(enemies.size()-1));}
        for(int[] p:sn){int before=enemies.size();addEnemy(p[0],p[1],false,EnemySoldier.Type.SNIPER);if(enemies.size()>before)addFlankCover(enemies.get(enemies.size()-1));}
        for(int[] p:heavy){int before=enemies.size();addEnemy(p[0],p[1],false,EnemySoldier.Type.HEAVY);if(enemies.size()>before)addFlankCover(enemies.get(enemies.size()-1));}
    }
    /** Cobertura al costado del soldado: lo ambienta sin interponerse en los disparos verticales de Pablo. */
    private void addFlankCover(EnemySoldier enemy){
        double y=enemy.getY()+8;double[][] candidates={{enemy.getX()+enemy.getBounds().getWidth()+6,y},{enemy.getX()-42,y}};
        for(double[] p:candidates){double x=p[0];if(x<LEFT||x+36>RIGHT)continue;Rectangle2D cover=new Rectangle2D(x,p[1],36,32);boolean blocked=false;
            for(Obj o:objects)if(cover.intersects(o.bounds())){blocked=true;break;}
            if(!blocked)for(EnemySoldier e:enemies)if(e!=enemy&&e.isAlive()&&cover.intersects(e.getBounds())){blocked=true;break;}
            if(!blocked){obj(x,p[1],36,32,rock,true,false);return;}
        }
    }
    private void addEnemy(int x,int y,boolean mobile,EnemySoldier.Type type){
        int w=EnemySoldier.widthFor(type),h=EnemySoldier.heightFor(type);int[] dx={0,100,-100,180,-180,0,80,-80},dy={0,0,0,0,0,-100,100,100};
        for(int i=0;i<dx.length;i++){int px=x+dx[i],py=y+dy[i];Rectangle2D b=new Rectangle2D(px,py,w,h);if(px<LEFT||px+w>RIGHT||py<0||py+h>WORLD)continue;
            boolean occupied=false;for(Obj o:objects)if(b.intersects(o.bounds())){occupied=true;break;}if(!occupied)for(EnemySoldier e:enemies)if(e.getBounds().intersects(b)){occupied=true;break;}
            if(!occupied){enemies.add(new EnemySoldier(px,py,mobile,type));return;}}
    }
    private void key(KeyCode c,boolean pressed){
        if(c==KeyCode.W||c==KeyCode.UP)up=pressed;if(c==KeyCode.S||c==KeyCode.DOWN)down=pressed;if(c==KeyCode.A||c==KeyCode.LEFT)left=pressed;if(c==KeyCode.D||c==KeyCode.RIGHT)right=pressed;
        if(c==KeyCode.SPACE){if(pressed&&!space)advance=true;space=pressed;}if(c==KeyCode.ENTER){if(pressed&&!enter)advance=true;enter=pressed;}
    }
    private void update(long frame,long now){
        if(transitioning){fade=Math.min(1,fade+0.035);if(fade>=1){loop.stop();if(scenario==Scenario.PERIMETER)new Chapter3Level(stage,Scenario.COAST,hp).show();else{GameSession.setCheckpoint(GameSession.Checkpoint.CHAPTER3_EPILOGUE);new Chapter3Epilogue(stage).show();}}advance=false;return;}
        if(boatEscaping){boatY-=2.8;if(boatY<110)fade=Math.min(1,fade+0.025);if(boatY<-100){transitioning=true;GameSession.setCheckpoint(GameSession.Checkpoint.CHAPTER3_EPILOGUE);}advance=false;return;}
        double dt=lastFrame==0?1:Math.min(2,(frame-lastFrame)/16_666_667.0);lastFrame=frame;
        boolean rescuedBanner=rescueState==2&&now-stateAt<2200;if(rescueState==2&&!rescuedBanner)rescueState=3;
        boolean dialog=gatePrompt||escapePrompt||rescueState==1||rescuedBanner;
        if(!dialog){int step=(int)Math.max(1,Math.round(3*dt)),nx=playerX,ny=playerY;
            if(up&&playerY>0)ny-=step;if(down&&playerY<maxY+220&&playerY<WORLD-PLAYER)ny+=step;if(left&&playerX>LEFT){nx-=step;if(playerI!=null)player=playerI;}if(right&&playerX<RIGHT-PLAYER){nx+=step;if(playerD!=null)player=playerD;}
            if(!collides(nx,ny)){playerX=nx;playerY=ny;}if(playerY<maxY)maxY=playerY;cameraY=Math.max(0,Math.min(WORLD-HEIGHT,playerY-HEIGHT/2));
            if(space&&now-lastPlayerShot>=300){bullets.add(new Bullet(playerX+21,playerY));GameAudio.playShot();lastPlayerShot=now;}
            if(scenario==Scenario.PERIMETER&&allDead()&&new Rectangle2D(playerX,playerY,PLAYER,PLAYER).intersects(gateTrigger))gatePrompt=true;
            if(scenario==Scenario.COAST&&rescueState==0&&new Rectangle2D(playerX,playerY,PLAYER,PLAYER).intersects(cellTrigger))rescueState=1;
            if(scenario==Scenario.COAST&&rescueState>=3&&allDead()&&new Rectangle2D(playerX,playerY,PLAYER,PLAYER).intersects(boatTrigger))escapePrompt=true;
        }
        if(gatePrompt&&advance)transitioning=true;
        if(rescueState==1&&advance){rescueState=2;stateAt=now;allyX=348;allyY=1680;GameSession.addScore(500);}
        if(escapePrompt&&advance){escapePrompt=false;boatEscaping=true;playerX=(int)boatX+95;playerY=(int)boatY+65;allyX=playerX-30;allyY=playerY+8;}
        if(!dialog&&!boatEscaping){
            if(scenario==Scenario.COAST&&rescueState>=3)updateAlly(dt);
            if((space||hasEnemiesNearAlly())&&now-lastAllyShot>=650&&scenario==Scenario.COAST&&rescueState>=3){bullets.add(new Bullet(allyX+21,allyY));lastAllyShot=now;}
        }
        boolean combatReady=now>=combatStartsAt&&!chapterTitleActive&&!dialog&&!boatEscaping&&!transitioning;
        for(EnemySoldier e:enemies)if(e.isAlive()){
            if(!chapterTitleActive&&!dialog&&!boatEscaping&&!transitioning)e.update(playerX,playerY,map,TILE);
            if(combatReady&&e.canShoot(now)){bullets.add(new Bullet(e.getCenterX(),e.getCenterY(),playerX+24,playerY+24,e.bulletSpeed(),e.bulletDamage()));GameAudio.playShot();}
        }
        if(!combatReady)bullets.removeIf(b->!b.isFromPlayer());
        for(int i=bullets.size()-1;i>=0;i--){Bullet b=bullets.get(i);b.update();if(b.getY()<cameraY-16||b.getY()>cameraY+HEIGHT+16||b.getX()<LEFT||b.getX()>RIGHT||bulletHitsObject(b.getBounds())){bullets.remove(i);continue;}
            if(b.isFromPlayer()){for(EnemySoldier e:enemies)if(e.isAlive()&&b.getBounds().intersects(e.getBounds())){e.takeDamage(b.getDamage());if(!e.isAlive())GameSession.addScore(e.isHeavy()?400:e.isSniper()?250:100);bullets.remove(i);break;}}
            else if(b.getBounds().intersects(new Rectangle2D(playerX+8,playerY+8,PLAYER-16,PLAYER-16))&&now-lastSpikeDamage>=400){hp=Math.max(0,hp-b.getDamage());lastSpikeDamage=now;if(hp==0){gameOver();return;}bullets.remove(i);}
        }
        if(now-lastSpikeDamage>=500)for(Obj o:objects)if(o.spikes()&&new Rectangle2D(playerX+8,playerY+8,PLAYER-16,PLAYER-16).intersects(o.bounds())){hp=Math.max(0,hp-10);lastSpikeDamage=now;if(hp==0){gameOver();return;}break;}
        advance=false;
    }
    private boolean hasEnemiesNearAlly(){for(EnemySoldier e:enemies)if(e.isAlive()){double dx=e.getCenterX()-(allyX+24),dy=e.getCenterY()-(allyY+24);if(dx*dx+dy*dy<420*420)return true;}return false;}
    private void updateAlly(double dt){double tx=playerX-22,ty=playerY+52;double dx=tx-allyX,dy=ty-allyY;double d=Math.sqrt(dx*dx+dy*dy);if(d<12)return;double s=Math.min(2.5*dt,d);int nx=(int)Math.round(allyX+dx/d*s),ny=(int)Math.round(allyY+dy/d*s);if(!collides(nx,ny)){allyX=nx;allyY=ny;}else if(!collides(nx,allyY))allyX=nx;else if(!collides(allyX,ny))allyY=ny;}
    private boolean allDead(){return enemies.stream().noneMatch(EnemySoldier::isAlive);}
    private boolean collides(int x,int y){Rectangle2D p=new Rectangle2D(x+8,y+12,PLAYER-16,PLAYER-18);if(p.getMinX()<LEFT||p.getMaxX()>RIGHT)return true;if(scenario==Scenario.COAST&&y<190)return true;for(Obj o:objects)if(o.solid()&&!(scenario==Scenario.COAST&&rescueState>=2&&o.image()==cell)&&p.intersects(o.bounds()))return true;return false;}
    private boolean bulletHitsObject(Rectangle2D b){for(Obj o:objects)if(o.solid()&&!(scenario==Scenario.COAST&&rescueState>=2&&o.image()==cell)&&b.intersects(o.bounds()))return true;return false;}
    private void gameOver(){loop.stop();GameSession.finalizeScore();new GameOverPanel(stage,()->new Chapter3Level(stage,scenario,100).show()).show();}
    private void render(GraphicsContext g){
        g.setFill(Color.rgb(45,47,38));g.fillRect(0,0,WIDTH,HEIGHT);
        int first=Math.max(0,cameraY/TILE),last=Math.min(ROWS-1,(cameraY+HEIGHT)/TILE+1);
        for(int r=first;r<=last;r++)for(int c=0;c<COLS;c++){
            double x=c*TILE,y=r*TILE-cameraY;int worldY=r*TILE;Image tile=map[r][c]==0?wall:floor;Color fallback=map[r][c]==0?Color.rgb(43,43,46):Color.rgb(91,83,65);
            if(scenario==Scenario.COAST&&worldY<190){tile=sea;fallback=Color.rgb(35,102,143);}else if(scenario==Scenario.COAST&&worldY<270){tile=shore;fallback=Color.rgb(196,174,123);}else if(scenario==Scenario.COAST&&worldY<360){tile=sand;fallback=Color.rgb(216,190,135);}
            if(tile!=null)g.drawImage(tile,x,y,TILE,TILE);else{g.setFill(fallback);g.fillRect(x,y,TILE,TILE);}
        }
        if(scenario==Scenario.COAST){g.setFill(Color.rgb(48,62,27,0.20));g.fillRect(LEFT,0,RIGHT-LEFT,HEIGHT);}
        for(Obj o:objects){double x=o.bounds().getMinX(),y=o.bounds().getMinY()-cameraY;Image image=o.image();if(image==gate)g.drawImage(image,21,21,615,429,x,y,o.bounds().getWidth(),o.bounds().getHeight());else if(image!=null)g.drawImage(image,x,y,o.bounds().getWidth(),o.bounds().getHeight());}
        if(scenario==Scenario.COAST){if(boat!=null)g.drawImage(boat,boatX,boatY-cameraY,164,164);
            if(rescueState<3&&rodriguez!=null)g.drawImage(rodriguez,allyX,allyY-cameraY,48,48);
            if(!boatEscaping){if(ramon!=null)g.drawImage(ramon,470,152-cameraY,48,48);if(carbajal!=null)g.drawImage(carbajal,520,152-cameraY,48,48);}}
        for(EnemySoldier e:enemies)if(e.isAlive())e.draw(g,e.isSniper()?sniperI:e.isHeavy()?heavyI:akI,e.isSniper()?sniperD:e.isHeavy()?heavyD:akD,playerX,cameraY);
        if(boatEscaping){g.drawImage(player,boatX+24,boatY+44-cameraY,48,48);g.drawImage(rodriguez,boatX+88,boatY+44-cameraY,48,48);g.drawImage(ramon,boatX+24,boatY+100-cameraY,48,48);g.drawImage(carbajal,boatX+88,boatY+100-cameraY,48,48);}
        else{if(player!=null)g.drawImage(player,playerX,playerY-cameraY,48,48);if(scenario==Scenario.COAST&&rescueState>=3&&rodriguez!=null)g.drawImage(rodriguez,allyX,allyY-cameraY,48,48);}
        for(Bullet b:bullets){g.setFill(b.isFromPlayer()?Color.YELLOW:b.getDamage()>20?Color.DARKORANGE:b.getDamage()<10?Color.LIGHTGREEN:Color.RED);g.fillOval(b.getX(),b.getY()-cameraY,6,6);}
        hud(g);if(transitioning){g.setFill(Color.color(0,0,0,fade));g.fillRect(0,0,WIDTH,HEIGHT);}
        if(gatePrompt)dialog(g,"Tío Pablo","Cruzando este portón llegamos a la zona de celdas y a la playa. Rodríguez tiene que estar ahí. (ESPACIO)");
        if(rescueState==1)dialog(g,"Rodríguez","¡Tío Pablo! ¡Sácame de aquí, tenemos que abrirnos paso hacia la playa! (ESPACIO)");
        if(rescueState==2&&System.currentTimeMillis()-stateAt<2200)dialog(g,"RESCATE COMPLETADO","Fantásticos rescatados: 3/3 — ¡Ahora abrámonos paso hasta la lancha!");
        if(escapePrompt)dialog(g,"Tío Pablo","¡Suban rápido, nos vamos de esta isla! (ESPACIO para escapar)");
        if(chapterTitleActive)drawChapterTitle(g);
    }
    private void drawChapterTitle(GraphicsContext g){
        double elapsed=(System.nanoTime()-chapterTitleStarted)/1_000_000_000.0;
        double alpha=Math.min(1,elapsed/0.65);if(elapsed>2.65)alpha=Math.max(0,(3.4-elapsed)/0.75);
        if(elapsed>=3.4){chapterTitleActive=false;combatStartsAt=System.currentTimeMillis()+5000;return;}
        g.save();g.setGlobalAlpha(alpha);g.setFill(Color.rgb(0,0,0,0.82));g.fillRect(0,0,WIDTH,HEIGHT);
        g.setFont(Font.font("Times New Roman",javafx.scene.text.FontWeight.BOLD,54));g.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        g.setEffect(new DropShadow(24,Color.rgb(255,55,0,0.9)));g.setStroke(Color.rgb(91,32,10));g.setLineWidth(2);
        g.strokeText("CAPÍTULO 3",WIDTH/2.0,HEIGHT/2.0+12);
        g.setFill(new LinearGradient(0,0,0,1,true,CycleMethod.NO_CYCLE,new Stop(0,Color.rgb(255,230,155)),new Stop(0.48,Color.rgb(245,150,45)),new Stop(1,Color.rgb(150,35,12))));
        g.fillText("CAPÍTULO 3",WIDTH/2.0,HEIGHT/2.0+12);g.restore();
    }
    private void hud(GraphicsContext g){g.setFill(Color.rgb(0,0,0,0.8));g.fillRoundRect(10,10,470,62,12,12);g.setStroke(Color.ORANGE);g.strokeRoundRect(10,10,470,62,12,12);g.setFill(Color.WHITE);g.setFont(Font.font("Arial",14));g.fillText(GameSession.playerName()+" | HP: "+hp+"% | PUNTOS: "+GameSession.score(),22,34);g.fillText("AK: "+count(EnemySoldier.Type.AK)+" | Francotiradores: "+count(EnemySoldier.Type.SNIPER)+" | Pesados: "+count(EnemySoldier.Type.HEAVY),22,57);}
    private long count(EnemySoldier.Type type){return enemies.stream().filter(e->e.isAlive()&&(type==EnemySoldier.Type.AK?!e.isHeavy()&&!e.isSniper():type==EnemySoldier.Type.SNIPER?e.isSniper():e.isHeavy())).count();}
    private void dialog(GraphicsContext g,String title,String text){double x=80,y=HEIGHT-126,w=WIDTH-160,h=104;g.setFill(Color.rgb(12,9,8,0.95));g.fillRoundRect(x,y,w,h,16,16);g.setStroke(Color.rgb(255,145,30));g.setLineWidth(2);g.strokeRoundRect(x,y,w,h,16,16);g.setFont(Font.font("Times New Roman",javafx.scene.text.FontWeight.BOLD,20));g.setFill(Color.rgb(255,180,80));g.fillText(title,x+20,y+34);g.setFont(Font.font("Arial",16));g.setFill(Color.WHITE);g.fillText(text,x+20,y+72);}
}
