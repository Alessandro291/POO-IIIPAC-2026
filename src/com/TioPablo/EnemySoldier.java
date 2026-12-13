package com.TioPablo;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;


public class EnemySoldier {
    public enum Type { AK, SNIPER, HEAVY }
    private static final int SPRITE_SIZE=48;
    private static final int HEAVY_WIDTH=64,HEAVY_HEIGHT=88;
    private static final Map<Image,Rectangle2D> VISIBLE_SPRITES=Collections.synchronizedMap(new WeakHashMap<>());
    private double x,y;
    private final int width,height;
    private int hp;
    private boolean alive=true;
    private final boolean isMobile,sniper,heavy;
    private final double speed;
    private long lastShotTime;
    private final long fireRate;

    public EnemySoldier(double x,double y,boolean isMobile){this(x,y,isMobile,Type.AK);}
    public EnemySoldier(double x,double y,boolean isMobile,boolean sniper){this(x,y,isMobile,sniper?Type.SNIPER:Type.AK);}
    public EnemySoldier(double x,double y,boolean isMobile,Type type){this(x,y,isMobile,type,false);}
    public EnemySoldier(double x,double y,boolean isMobile,Type type,boolean standardized48){
        this.x=x;this.y=y;this.isMobile=isMobile;
        sniper=type==Type.SNIPER;heavy=type==Type.HEAVY;
        width=standardized48?SPRITE_SIZE:heavy?HEAVY_WIDTH:SPRITE_SIZE;height=standardized48?SPRITE_SIZE:heavy?HEAVY_HEIGHT:SPRITE_SIZE;
        speed=sniper?0:heavy?0.45:0.6;
        hp=heavy?60:sniper?45:30;
        fireRate=sniper?3000:heavy?1800:2200;
    }
    public void update(int playerX,int playerY,int[][] map,int tileSize){
        if(!alive||!isMobile)return;
        double dx=playerX-x,dy=playerY-y,distance=Math.sqrt(dx*dx+dy*dy);
        if(distance>120&&distance<450){
            double nextX=x+(dx/distance)*speed,nextY=y+(dy/distance)*speed;
            if(!collides(nextX,y,map,tileSize))x=nextX;
            if(!collides(x,nextY,map,tileSize))y=nextY;
        }
    }
    private boolean collides(double tx,double ty,int[][] map,int tileSize){
        Rectangle2D bounds=new Rectangle2D((int)tx+8,(int)ty+16,width-16,height-16);
        for(int row=0;row<map.length;row++)for(int col=0;col<map[0].length;col++){
            int tile=map[row][col];
            if((tile==0||tile==3||tile==4||tile==5||tile==7||tile==8||tile==9)
                    &&bounds.intersects(col*tileSize,row*tileSize,tileSize,tileSize))return true;
        }
        return false;
    }
    public boolean canShoot(long now){if(alive&&now-lastShotTime>=fireRate){lastShotTime=now;return true;}return false;}
    
    public void delayFirstShot(long now){if(lastShotTime==0)lastShotTime=now;}
    public double bulletSpeed(){return sniper?2.2:heavy?6.5:5.0;}
    public int bulletDamage(){return sniper?35:heavy?8:10;}
    public boolean isSniper(){return sniper;}
    public boolean isHeavy(){return heavy;}
    public void takeDamage(int damage){hp-=damage;if(hp<=0)alive=false;}
    public void draw(GraphicsContext g,Image imageI,Image imageD,int playerX,int cameraY){
        if(!alive)return;Image image=playerX<x?imageI:imageD;
        if(image==null)return;
        Rectangle2D crop=visibleSprite(image);
        double sourceWidth=crop.getWidth(),sourceHeight=crop.getHeight();
        double drawHeight=height,drawWidth=Math.min(width,drawHeight*sourceWidth/sourceHeight);
        double drawX=x+(width-drawWidth)/2.0;
        g.drawImage(image,crop.getMinX(),crop.getMinY(),sourceWidth,sourceHeight,drawX,y-cameraY,drawWidth,drawHeight);
    }
    private static Rectangle2D visibleSprite(Image image){
        Rectangle2D cached=VISIBLE_SPRITES.get(image);if(cached!=null)return cached;
        int imageWidth=(int)image.getWidth(),imageHeight=(int)image.getHeight();
        int minX=imageWidth,minY=imageHeight,maxX=-1,maxY=-1;PixelReader pixels=image.getPixelReader();
        if(pixels!=null){int[] argb=new int[imageWidth*imageHeight];pixels.getPixels(0,0,imageWidth,imageHeight,PixelFormat.getIntArgbInstance(),argb,0,imageWidth);
            for(int py=0;py<imageHeight;py++)for(int px=0;px<imageWidth;px++)if(((argb[py*imageWidth+px]>>>24)&0xff)>20){
                if(px<minX)minX=px;if(px>maxX)maxX=px;if(py<minY)minY=py;if(py>maxY)maxY=py;
            }
        }
        Rectangle2D result=maxX<minX?new Rectangle2D(0,0,imageWidth,imageHeight):new Rectangle2D(minX,minY,maxX-minX+1,maxY-minY+1);
        VISIBLE_SPRITES.put(image,result);return result;
    }
    public Rectangle2D getBounds(){return new Rectangle2D((int)x,(int)y,width,height);}
    public double getCenterX(){return x+width/2.0;}
    public double getCenterY(){return y+height/2.0;}
    public static int widthFor(Type type){return type==Type.HEAVY?HEAVY_WIDTH:SPRITE_SIZE;}
    public static int heightFor(Type type){return type==Type.HEAVY?HEAVY_HEIGHT:SPRITE_SIZE;}
    public static int widthFor(Type type,boolean standardized48){return standardized48?SPRITE_SIZE:widthFor(type);}
    public static int heightFor(Type type,boolean standardized48){return standardized48?SPRITE_SIZE:heightFor(type);}
    public boolean isAlive(){return alive;}
    public double getX(){return x;}
    public double getY(){return y;}
}
