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
import java.util.*;

/** Capítulo 1: desembarco y avance por la playa y selva. */
public class BeachLevel {
 private final Stage stage; private Canvas canvas; private AnimationTimer loop;
 private Image playerD,playerI,player,heliD,heliI,heli,soldierD,soldierI,palm,rock,wall,cave,spikes,spikesAlt;
 private final int CHAR=48,ROCK_W=36,ROCK_H=32,PALM_W=64,PALM_H=80,TILE=32,ROWS=60,COLS=32;
 private int playerX=480,playerY=1750,playerSpeed=3,playerHp=100,cameraY=0,maxReachedY=1750;
 private boolean up,down,left,right,space,isPlayerOnMap,caveDialogueActive,isFadingOut,isGameOver;
 private double fadeAlpha; private long lastPlayerShot,lastSpikeDamage; private final long PLAYER_FIRE_RATE=300, SPIKE_DAMAGE_DELAY=800;
 private int heliX=420,heliY=1900,heliState; private final List<Bullet> bullets=new ArrayList<>(); private final List<EnemySoldier> enemies=new ArrayList<>(); private final int[][] map=new int[ROWS][COLS];
 public BeachLevel(Stage stage){this.stage=stage;}
 public void show(){
  GameAudio.startBattleMusic();
  playerD=img("tio_pablo_D.png");playerI=img("tio_pablo_I.png");player=playerD;
  heliD=img("helicoptero_D.png");heliI=img("helicoptero_I.png");if(heliI==null)heliI=img("helicoptero.png");if(heliD==null)heliD=heliI;heli=heliI;
  soldierD=img("soldado_ak_D.png");soldierI=img("soldado_ak_I.png");palm=img("palmera.png");rock=img("piedra.png");wall=img("muro.jpg");cave=img("cueva.png");
  spikes=img("pua1.png");if(spikes==null)spikes=img("pua.png");if(spikes==null)spikes=img("spikes.png");if(spikes==null)spikes=img("espinas.png");if(spikes==null)spikes=img("púas.png");
  spikesAlt=img("pua2.png");if(spikesAlt==null)spikesAlt=img("pua2.jpg");if(spikesAlt==null)spikesAlt=spikes;
  generateMap();canvas=new Canvas(1024,576);Pane root=new Pane(canvas);Scene scene=new Scene(root,1024,576);
  scene.setOnKeyPressed(e->key(e.getCode(),true));scene.setOnKeyReleased(e->key(e.getCode(),false));stage.setScene(scene);canvas.requestFocus();
  loop=new AnimationTimer(){public void handle(long now){update(System.currentTimeMillis());render(canvas.getGraphicsContext2D());}};loop.start();
 }
 private Image img(String name){var url=getClass().getResource("/assets/"+name);return url==null?null:new Image(url.toExternalForm());}
 private void key(KeyCode k,boolean b){if(k==KeyCode.W||k==KeyCode.UP)up=b;if(k==KeyCode.S||k==KeyCode.DOWN)down=b;if(k==KeyCode.A||k==KeyCode.LEFT)left=b;if(k==KeyCode.D||k==KeyCode.RIGHT)right=b;if(k==KeyCode.SPACE)space=b;}
 private static final int[][] FIXED_ENEMY_TILES={{3,45},{9,45},{15,45},{21,45},{27,45},{3,39},{9,39},{15,39},{21,39},{27,39},{3,33},{9,33},{15,33},{21,33},{27,33},{3,27},{9,27},{15,27},{21,27},{27,27},{3,21},{9,21},{15,21},{21,21},{27,21},{3,15},{9,15},{15,15},{21,15},{27,15}};
 private static final int[][] SPIKE_TILES={{7,47},{18,47},{25,42},{12,37},{24,34},{6,29},{18,24},{26,18}};
 private boolean reservedTile(int r,int c){for(int[] p:FIXED_ENEMY_TILES)if(Math.abs(r-p[1])<=2&&Math.abs(c-p[0])<=2)return true;for(int[] p:SPIKE_TILES)if(Math.abs(r-p[1])<=2&&Math.abs(c-p[0])<=1)return true;return false;}
 private void generateMap(){Random rand=new Random();for(int r=0;r<ROWS;r++)Arrays.fill(map[r],2);for(int r=50;r<ROWS;r++){int water=(r-50)*2;for(int c=0;c<COLS;c++){if(c<water)map[r][c]=0;else if(c==water||c==water+1)map[r][c]=1;}}for(int r=0;r<=3;r++)Arrays.fill(map[r],5);
  int palms=35,rocks=30;while(palms>0){int r=rand.nextInt(44)+5,c=rand.nextInt(COLS-4)+2;if(map[r][c]==2&&!reservedTile(r,c)){map[r][c]=3;palms--;}}while(rocks>0){int r=rand.nextInt(44)+5,c=rand.nextInt(COLS-4)+2;if(map[r][c]==2&&!reservedTile(r,c)){map[r][c]=4;rocks--;}}
  for(int[] p:SPIKE_TILES)map[p[1]][p[0]]=6;
  enemies.clear();for(int i=0;i<FIXED_ENEMY_TILES.length;i++){int[] p=FIXED_ENEMY_TILES[i];enemies.add(new EnemySoldier(p[0]*TILE,p[1]*TILE,i%3==0));}
 }
 private void update(long now){if(isGameOver)return;if(isFadingOut){fadeAlpha=Math.min(1,fadeAlpha+0.04);if(fadeAlpha>=1){loop.stop();GameSession.setCheckpoint(GameSession.Checkpoint.CAVE);new CaveLevel(stage).show();}return;}
  if(heliState==0){heliY-=3;if(heliY<=1700)heliState=1;}else if(heliState==1){playerX=heliX+40;playerY=heliY+50;isPlayerOnMap=true;heliState=2;}else if(heliState==2){heliX-=4;heliY-=2;}
  if(isPlayerOnMap&&!caveDialogueActive){int nx=playerX,ny=playerY;if(up&&playerY>120)ny-=playerSpeed;if(down&&playerY<maxReachedY+300&&playerY<ROWS*TILE-CHAR)ny+=playerSpeed;if(left&&playerX>20){nx-=playerSpeed;if(playerI!=null)player=playerI;}if(right&&playerX<COLS*TILE-CHAR-20){nx+=playerSpeed;if(playerD!=null)player=playerD;}if(!tileCollision(nx,ny)){playerX=nx;playerY=ny;if(playerY<maxReachedY)maxReachedY=playerY;}
   cameraY=playerY-288;cameraY=Math.max(0,Math.min(ROWS*TILE-576,cameraY));if(new Rectangle2D(playerX,playerY,CHAR,CHAR).intersects(440,100,140,60))caveDialogueActive=true;if(space&&now-lastPlayerShot>=PLAYER_FIRE_RATE){bullets.add(new Bullet(playerX+CHAR/2-3,playerY));GameAudio.playShot();lastPlayerShot=now;}}
  if(isPlayerOnMap&&spikeCollision()&&now-lastSpikeDamage>=SPIKE_DAMAGE_DELAY){playerHp=Math.max(0,playerHp-10);lastSpikeDamage=now;if(playerHp==0){gameOver();return;}}
  if(caveDialogueActive&&space)isFadingOut=true;
  for(EnemySoldier e:enemies)if(e.isAlive()){e.update(playerX,playerY,map,TILE);if(e.canShoot(now)&&isPlayerOnMap){bullets.add(new Bullet(e.getX()+24,e.getY()+24,playerX+24,playerY+24,e.bulletSpeed(),e.bulletDamage()));GameAudio.playShot();}}
  for(int i=bullets.size()-1;i>=0;i--){Bullet b=bullets.get(i);b.update();if(b.getY()<cameraY||b.getY()>cameraY+576||b.getX()<0||b.getX()>1024||bulletTileCollision(b)){bullets.remove(i);continue;}if(b.isFromPlayer()){for(EnemySoldier e:enemies)if(e.isAlive()&&b.getBounds().intersects(e.getBounds())){e.takeDamage(b.getDamage());if(!e.isAlive())GameSession.addScore(100);bullets.remove(i);break;}}else if(isPlayerOnMap&&b.getBounds().intersects(new Rectangle2D(playerX+8,playerY+8,CHAR-16,CHAR-16))){playerHp-=b.getDamage();bullets.remove(i);if(playerHp<=0){playerHp=0;gameOver();return;}}}
 }
 private boolean spikeCollision(){Rectangle2D p=new Rectangle2D(playerX+8,playerY+8,CHAR-16,CHAR-16);for(int[] t:SPIKE_TILES)if(p.intersects(t[0]*TILE,t[1]*TILE,TILE,TILE))return true;return false;}
 private boolean tileCollision(int x,int y){Rectangle2D b=new Rectangle2D(x+8,y+16,CHAR-16,CHAR-16);for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++){int t=map[r][c];if((t==0||t==3||t==4||t==5)&&b.intersects(c*TILE,r*TILE,TILE,TILE))return true;}return false;}
 private boolean bulletTileCollision(Bullet b){Rectangle2D q=b.getBounds();for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++){int t=map[r][c];if((t==3||t==4||t==5)&&q.intersects(c*TILE,r*TILE,TILE,TILE))return true;}return false;}
 private void gameOver(){isGameOver=true;loop.stop();GameSession.finalizeScore();new GameOverPanel(stage,()->new BeachLevel(stage).show()).show();}
 private void render(GraphicsContext g){g.setFill(Color.BLACK);g.fillRect(0,0,1024,576);for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++){int t=map[r][c],y=r*TILE-cameraY;if(t==5&&wall!=null)g.drawImage(wall,c*TILE,y,TILE,TILE);else{g.setFill(t==0?Color.rgb(20,60,130):t==1?Color.rgb(60,120,150):Color.rgb(215,185,135));g.fillRect(c*TILE,y,TILE,TILE);}}
  if(cave!=null)g.drawImage(cave,440,32-cameraY,150,110);for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++)if(map[r][c]==4&&rock!=null)g.drawImage(rock,c*TILE,r*TILE-cameraY,ROCK_W,ROCK_H);
  if(heli!=null)g.drawImage(heli,heliX,heliY-cameraY,140,85);for(EnemySoldier e:enemies)e.draw(g,soldierI,soldierD,playerX,cameraY);if(isPlayerOnMap&&player!=null)g.drawImage(player,playerX,playerY-cameraY,CHAR,CHAR);
  for(int r=0;r<ROWS;r++)for(int c=0;c<COLS;c++)if(map[r][c]==3&&palm!=null)g.drawImage(palm,c*TILE-16,r*TILE-48-cameraY,PALM_W,PALM_H);
  for(int i=0;i<SPIKE_TILES.length;i++){int[] t=SPIKE_TILES[i];double x=t[0]*TILE,y=t[1]*TILE-cameraY;Image spikeImage=i%2==0?spikes:spikesAlt;if(spikeImage!=null)g.drawImage(spikeImage,x,y,TILE,TILE);else{g.setFill(Color.LIGHTGRAY);for(int n=0;n<4;n++){double sx=x+n*8;g.fillPolygon(new double[]{sx,sx+4,sx+8},new double[]{y+TILE,y+5,y+TILE},3);}}}
  for(Bullet b:bullets){g.setFill(b.isFromPlayer()?Color.YELLOW:Color.RED);g.fillOval(b.getX(),b.getY()-cameraY,6,6);}g.setFill(Color.rgb(0,0,0,180/255.0));g.fillRect(10,10,390,55);g.setStroke(Color.ORANGE);g.strokeRect(10,10,390,55);g.setFont(Font.font("Arial",14));g.setFill(Color.WHITE);g.fillText("TÍO PABLO | HP: "+playerHp+"%",20,32);g.fillText(GameSession.playerName()+" | PUNTOS: "+GameSession.score(),20,52);
  if(caveDialogueActive){int x=120,y=436,w=784,h=100;g.setFill(Color.rgb(15,10,10,230/255.0));g.fillRoundRect(x,y,w,h,15,15);g.setStroke(Color.rgb(255,140,0));g.setLineWidth(2);g.strokeRoundRect(x,y,w,h,15,15);g.setFont(Font.font("Times New Roman",javafx.scene.text.FontWeight.BOLD,20));g.setFill(Color.rgb(255,180,80));g.fillText("Tío Pablo:",x+20,y+35);g.setFont(Font.font("Arial",16));g.setFill(Color.WHITE);g.fillText("No hay salida, tengo que entrar.",x+20,y+65);g.setFont(Font.font("Arial",12));g.setFill(Color.LIGHTGRAY);g.fillText("Presiona ESPACIO para continuar ▶",x+w-260,y+85);}
  if(isFadingOut){g.setFill(Color.color(0,0,0,fadeAlpha));g.fillRect(0,0,1024,576);}
 }
}
