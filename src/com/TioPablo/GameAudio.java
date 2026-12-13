package com.TioPablo;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/** Audio de combate compartido por los niveles. */
public final class GameAudio {
    private static final double MUSIC_VOLUME=0.16;
    private static final double SHOT_VOLUME=0.52;
    private static AudioClip shot;
    private static MediaPlayer music;

    private GameAudio() { }

    public static void startBattleMusic(){
        if(music!=null){
            if(music.getStatus()!=MediaPlayer.Status.PLAYING)music.play();
            return;
        }
        var url=GameAudio.class.getResource("/assets/musica_de_fondo.mp3");
        if(url==null){System.err.println("No se encontró /assets/musica_de_fondo.mp3");return;}
        try{
            music=new MediaPlayer(new Media(url.toExternalForm()));
            music.setCycleCount(MediaPlayer.INDEFINITE);
            music.setVolume(MUSIC_VOLUME);
            music.setOnError(()->System.err.println("Error de música: "+music.getError()));
            music.play();
        }catch(IllegalArgumentException ex){
            music=null;System.err.println("No se pudo cargar musica_de_fondo.mp3: "+ex.getMessage());
        }
    }

    public static void stopBattleMusic(){
        if(music!=null){music.stop();music.dispose();music=null;}
    }

    /** Un sonido corto por cada evento de disparo, sin repetir la ráfaga del archivo fuente. */
    public static void playShot(){
        if(shot==null){
            var url=GameAudio.class.getResource("/assets/disparo_unico.wav");
            if(url==null){System.err.println("No se encontró /assets/disparo_unico.wav");return;}
            try{shot=new AudioClip(url.toExternalForm());}
            catch(IllegalArgumentException ex){System.err.println("No se pudo cargar disparo_unico.wav: "+ex.getMessage());return;}
        }
        shot.play(SHOT_VOLUME);
    }
}
