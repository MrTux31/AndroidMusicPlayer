package com.example.myapplication.media;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaPlayer;
import android.media.browse.MediaBrowser;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import com.example.myapplication.model.MusicItem;
import com.example.myapplication.service.MusicService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Singleton pour gérer l'instance de MediaPlayer
 */

public class MediaPlayerManager {

    private static Context appContext;

    private static List<MusicItem> playlist; //La liste des musiques à jouer

    private static List<OnTrackChangeListener> listTrackChangeListener = new ArrayList<>();


    //Utilisation de ExoPlayer
    private static ExoPlayer exoPlayer;
    private static List<MediaItem> mediaItems = new ArrayList<>();

    private MediaPlayerManager() {
        // Constructeur privé , empêche new MediaPlayerManager()
    }

    /**
     * Permet de récupérer la durée de la musique actuelle
     * @return la durée de la musique
     */
    public static long getMusicDuration() {
        if(exoPlayer !=null){
            return exoPlayer.getDuration();
        }
        return 0;
    }

    /**
     * Permet de récupérer la position actuelle dans la musique
     * @return
     */
    public static long getCurrentPosition() {
        if(exoPlayer !=null){
            return exoPlayer.getCurrentPosition();
        }
        return 0;
    }

    //Définition d'une interface pour créer listener quand l'indice de la musique change
    public interface OnTrackChangeListener{
        void onTrackChanged();
    }

    /**
     * Permet d'ajouter un listener à la liste
     * @param pfTrackListener
     */
    public static void setOnTrackChangeListener(OnTrackChangeListener pfTrackListener){
        listTrackChangeListener.add(pfTrackListener); //On ajjoute le listener à la liste
    }

    /**
     * Fonction qui permet de notifier le changement de musique (indice)
     */
    private static void notifyTrackChanged(){
        if(listTrackChangeListener != null){
            for(OnTrackChangeListener listener : listTrackChangeListener){ //On se balade dans la liste des listeners pour tous les prévenir des changements
                listener.onTrackChanged(); //Appelle la méthode dans qui préviens du changement de musique
            }
        }
    }


    /**
     * Permet d'initialiser l'exo player
     */
    public static void initializePlayer(Context pfContext){
        appContext = pfContext.getApplicationContext();
        if(exoPlayer == null){ //On crée le player seulement si il est null
            exoPlayer = new ExoPlayer.Builder(appContext).build();
            //Ajout d'un listener
            exoPlayer.addListener(new Player.Listener() {
                @Override
                public void onEvents(Player player, Player.Events events) {
                    Player.Listener.super.onEvents(player, events);
                }
                @Override
                public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
                    notifyTrackChanged(); //Appel du listener pour changement sur l'interface graphique
                }
            });
        }
    }





    /**
     * Initialise le mediaPlayer et sa playlist
     * @param pfListeMusiques
     */
    public static void initializePlaylist(List<MusicItem> pfListeMusiques){
        playlist = pfListeMusiques; //On enregistre la playlist

        mediaItems.clear();
        for(MusicItem music : pfListeMusiques){ //On convertit tous les music items en mediaItems
            mediaItems.add(music.toMediaItem()); //On utilisera cette liste pour ExoPlayer
        }



        exoPlayer.setMediaItems(mediaItems); //On donne la playlist de media items à ExoPlayer

        exoPlayer.prepare(); //Préparation des musiques (préchargement)


    }



    /**
     * Permet de démarrer la lecture d'une musique à partir de son indice
     * @param pfIndice
     */
    public static void playSelectedIndice(int pfIndice){
        if(exoPlayer != null){
            exoPlayer.seekTo(pfIndice, 0); // 0 ms = début
            exoPlayer.play(); //On la lance
        }
    }

    /**
     * Arrete un media player propremement
     */
    public static void stop(){
        if(exoPlayer != null){
            exoPlayer.stop();

        }

    }


    /**
     * Permet de passer à la musique suivante dans la playlist
     */
    public static void next(){
        
       if(exoPlayer != null){
           if(exoPlayer.hasNextMediaItem()){ //On vérifie qu'il y a un morceau suivant
               exoPlayer.seekToNext(); //Passage à la musique suivante
               exoPlayer.play(); //On la lance
           }
       }


    }

    /**
     * Permet de passer à la musique précédente dans la playlist
     */
    public static void previous(){
        if(exoPlayer != null){
            if(exoPlayer.hasPreviousMediaItem()){ //On vérifie qu'il y a un morceau précédent
                exoPlayer.seekToPrevious(); //Passage à la musique précédente
                exoPlayer.play(); //On la lance
            }
        }

    }

    /**
     * Gère le swtich en pause et resume
     */
    public static void togglePause(){
        if(exoPlayer != null){
            if(!exoPlayer.isPlaying()){
                exoPlayer.play();
            }
            else{
                exoPlayer.pause();
            }
        }

    }



    /**
     * Renvoie l'indice de la lecture en cours
     */

    public static Integer getIndiceLecture(){
        if(exoPlayer != null){
            int currentIndex = exoPlayer.getCurrentMediaItemIndex();
            return currentIndex;
        }
        return null;
    }



    /**
     * Renvoie la musique actuellement jouée
     * @return la musique ou null si il n'y en a pas
     */
    public static MusicItem getCurrentMusic(){
        if(playlist != null && playlist.size() != 0 && exoPlayer != null){
            int currentIndex = exoPlayer.getCurrentMediaItemIndex();
            MusicItem currentMusic = playlist.get(currentIndex);
            return  currentMusic;

        }
        return null;
    }

    /**
     * Permet de savoir si le MediaPlayer est en cours de lecture ou non
     * @return true si vrai
     */
    public static boolean isPlaying(){
        if(exoPlayer != null){
            return exoPlayer.isPlaying();

        }
        return false;
    }


    /**
     * Renvoie la playlist du manager
     * @return la playlist
     */
    public static List<MusicItem> getPlaylist(){
        return playlist;
    }


    //Utilisation de ExoPlayer

    /**
     * Permet d'obtenir l'exo player
     * @return l'instance d'exo player.
     *
     */
    public static ExoPlayer getExoPlayer(){
        return exoPlayer;
    }



}
