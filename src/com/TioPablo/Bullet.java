package com.TioPablo;
import javafx.geometry.Rectangle2D;
public class Bullet {
    private double x,y,velX,velY; private final int SIZE=6; private boolean fromPlayer; private final int damage;
    public Bullet(double x,double y){this.x=x;this.y=y;velX=0;velY=-10;fromPlayer=true;damage=15;}
    public Bullet(double x,double y,double targetX,double targetY){this(x,y,targetX,targetY,5.0,10);}
    public Bullet(double x,double y,double targetX,double targetY,double speed,int damage){this.x=x;this.y=y;fromPlayer=false;this.damage=damage;double dx=targetX-x,dy=targetY-y,d=Math.sqrt(dx*dx+dy*dy);if(d!=0){velX=dx/d*speed;velY=dy/d*speed;}else velY=speed;}
    public void update(){x+=velX;y+=velY;} public Rectangle2D getBounds(){return new Rectangle2D(x,y,SIZE,SIZE);} public boolean isFromPlayer(){return fromPlayer;} public int getDamage(){return damage;} public double getX(){return x;}public double getY(){return y;}
}
