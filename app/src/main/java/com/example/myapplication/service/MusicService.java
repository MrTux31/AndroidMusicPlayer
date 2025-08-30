package com.example.myapplication.service;

import static android.icu.lang.UCharacter.GraphemeClusterBreak.L;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.session.MediaSession;
import androidx.media3.ui.PlayerNotificationManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.example.myapplication.R;
import com.example.myapplication.media.MediaPlayerManager;
import com.example.myapplication.model.MusicItem;
import com.example.myapplication.ui.MainActivity;
import com.example.myapplication.ui.NouvelleActivite;

import java.io.IOException;


/**
 * MusicService est un Service Android qui gère la lecture musicale en arrière-plan.
 * Il reste actif même quand l'utilisateur quitte l'activité et affiche une notification persistante.
 */
public class MusicService extends Service {


    private static MusicService instance; //Le singleton, on conserve son instance
    private boolean isForeground = false;
    private Bitmap currentCoverImage; //Sauvegarde de l'image de cover

    //Utilisation de ExoPlayer
    private NotificationManagerCompat notificationManager;

    private MediaSessionCompat mediaSession;

    private CustomTarget<Bitmap> currentLoadTarget;


    /**
     * Renvoie l'instance du singleton MusicService
     *
     * @return
     */
    public static MusicService getInstance() {
        return instance;
    }


    @OptIn(markerClass = UnstableApi.class)
    @Override
    /**
     * Permet d'initialiser le service pour la toute première fois
     * Prépare les ressoures, cannaux de notification
     */
    public void onCreate() {
        super.onCreate();
        instance = this; //On sauvegarde l'instance
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "music_channel",
                    "Musique en lecture",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(channel);

        }
        //Création du ExoPlayer




        //Juste pour la notif
        mediaSession = new MediaSessionCompat(this, "MusicService");
        mediaSession.setActive(true);
        //Définition des diverses actions pour le mediaSession : on gère les entrées reçues sur les casques, enceintes etc

        mediaSession.setCallback(new MediaSessionCompat.Callback() {
            @Override
            public void onPlay() {
                MediaPlayerManager.togglePause(); // ou play si c'était en pause
              updateNotification(); // met à jour la notif quand on pause/play


            }

            @Override
            public void onPause() {
                MediaPlayerManager.togglePause(); // ou pause
                updateNotification(); // met à jour la notif quand on pause/play
            }

            @Override
            public void onSkipToNext() {
                MediaPlayerManager.next();

            }

            @Override
            public void onSkipToPrevious() {
                MediaPlayerManager.previous();

            }
        });



        notificationManager = NotificationManagerCompat.from(this);
        //Listener sur le Exo player pour gérer les maj de la notif
        MediaPlayerManager.getExoPlayer().addListener(new Player.Listener() {
            @Override
            public void onMediaItemTransition(@Nullable MediaItem mediaItem, int reason) {
                currentCoverImage = null;
            }

            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                updatePlaybackState(); //Stopper la barre de progression

            }

            @Override
            public void onPositionDiscontinuity(Player.PositionInfo oldPosition, Player.PositionInfo newPosition, int reason) {
                if (reason == Player.DISCONTINUITY_REASON_AUTO_TRANSITION ) {//Détection transition automatique de musique
                    updatePlaybackStateToBuffering(); //Remise à 0 de la barre de progression
                    updateMetadata(); //Maj des métadonées
                    updatePlaybackState(); //On relance la barre de progression
                    updateNotification();
                }
            }
            //Attends que la musique soit prete pour update la notif
            @Override
            public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_READY) {
                    updateMetadata(); //Maj des métadonées
                    updatePlaybackState(); //On relance la barre de progression
                    updateNotification();

                }
            }
        });



    }

    @Override

    /**
     * Procédure de destruction du service
     */
    public void onDestroy() {
        super.onDestroy();
        if(mediaSession != null){
            mediaSession.release();
            mediaSession = null;

        }

        instance = null; //Eviter les fuites mémoires

    }

    /**
     * Appellée automatiquemment au démarrage du service (grâce à startService(Intent))
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        //On récupère l'action envoyée par l'activité ("TOGGLEPLAY", "PREVIOUS","NEXT")
        String action = intent.getStringExtra("ACTION"); //Récupération de l'intent


        //Ddéfinition des actions niveau boutons de l'app / notif

        if (action != null) {
            //Appel de la méthode correspondante dans le MediaPlayerManager
            switch (action) {
                case "PLAY_SELECTED_INDICE": //Cas où l'utilisateur à cliqué sur un élément de la listview
                    int selectedIndice = intent.getIntExtra("INDICE", -1); //On récupère la valeur de l'indice dans l'intent
                    MediaPlayerManager.playSelectedIndice(selectedIndice); //On lancee la lecture sur l'indice sélectionné depuis la liste
                    break;
                case "TOGGLE_PAUSE": //Cas où on appuie sur le bouton play / pause
                    MediaPlayerManager.togglePause(); //Gestion de la pause
                    updateNotification(); // met à jour la notif quand on pause/play
                    break;
                case "NEXT": //Cas ou on appuie sur next
                    MediaPlayerManager.next(); //Gestion du bouton next
                    break;
                case "PREVIOUS": //Cas ou on appuie sur next
                    MediaPlayerManager.previous(); //Gestion du bouton previous
                    break;
            }
        }


        // START_STICKY = le service sera recréé par Android si le système le tue
        return START_STICKY;

    }



    /**
     * Crée la notification de la musique
     *
     * @param pfBitmapImageCover le bitmap de l'image de couverture de la musique
     * @return la notification
     */
    private Notification createNotification(Bitmap pfBitmapImageCover) {
        //On récupère le titre de la musique actuellement jouée
        // String title = MediaPlayerManager.getCurrentMusic() == null ? "Aucune musique" : MediaPlayerManager.getCurrentMusic().getTitre();
        String title = "Aucune musique";
        if (MediaPlayerManager.getCurrentMusic() != null) {
            title = MediaPlayerManager.getCurrentMusic().getTitre();
            if (title == null) title = "Titre inconnu";
        }
        //Gestion du titre en fonction de si la musique a n album ou non
        String titreAlbum = MediaPlayerManager.getCurrentMusic() != null ? MediaPlayerManager.getCurrentMusic().getTitreAlbum() : "";
        if (titreAlbum == null) {
            titreAlbum = "";
        }

        //Gestion du nom de l'artiste en fonction de si la musique a un artiste
        String nomArtiste = MediaPlayerManager.getCurrentMusic() != null ? MediaPlayerManager.getCurrentMusic().getArtiste() : "Artiste inconnu";
        if (nomArtiste == null) {
            nomArtiste = "Artiste inconnu";
        }


        //On récupère le booléen pour savoir si la lecture de la musique est en cours
        Boolean isPlaying = MediaPlayerManager.isPlaying();


        //On détermine quel icone on va montrer (le play ou le pause en fonction de si la musique se joue)
        //Les icones sont des entierss car cela correspond à des identifiants
        int togglePauseIcon = isPlaying ? R.drawable.ic_pause : R.drawable.ic_play; //Mettre bon icone en fonction
        String togglePauseText = isPlaying ?  "Pause" : "Play";

        //On crée la notification
        NotificationCompat.Builder notification = new NotificationCompat.Builder(this, "music_channel")
                .setContentTitle(title) //Le titre de la notif
                .setSubText(titreAlbum) //Le titre de l'album
                .setContentText(nomArtiste) //Mettre le nom de l'artiste
                .setSmallIcon(R.drawable.ic_music_note) // icône de la notification
                .setLargeIcon(pfBitmapImageCover)//Image cover de l'album
                .addAction(R.drawable.ic_previous, "Précédent", getPendingIntent("PREVIOUS")) // bouton pause
                .addAction(togglePauseIcon, togglePauseText, getPendingIntent("TOGGLE_PAUSE")) // bouton pause
                .addAction(R.drawable.ic_next, "Suivant", getPendingIntent("NEXT"))   // bouton suivant
                .setShowWhen(false) //Enlever le temps depuis lequel la notif est apparue
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC) //Visibilité dans l'écran dee verrouillage
                .setStyle(new androidx.media.app.NotificationCompat.MediaStyle().setMediaSession(mediaSession.getSessionToken()).setShowActionsInCompactView(0, 1, 2)); //Style lecteur multimedia cet relier a la session media



        return notification.build();


    }

    /**
     * Permet de mettre à jour la notification quand on a cliqué
     * sur les boutons pause / play ou que la musique à changé pour rafraichir et avoir le bon icone et bonne image
     */
    public void updateNotification() {
        if (currentCoverImage == null) {
            // CHARGEMENT COVER MUSIQUE
            // Chargement du bitmap de manière asynchrone en arrière plan de l'ui
            // Si un chargement précédent est en cours, on l'annule
            if (currentLoadTarget != null) {
                Glide.with(getApplicationContext()).clear(currentLoadTarget);
            }
            currentLoadTarget = new CustomTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                    currentCoverImage = resource;
                    updateMetadata();
                    showNotification(currentCoverImage);
                }

                @Override
                public void onLoadCleared(@Nullable Drawable placeholder) {

                }

                // Si le chargement de l'image échoue : (exemple couverture inexistante)
                @Override
                public void onLoadFailed(@Nullable Drawable errorDrawable) {
                    currentCoverImage = BitmapFactory.decodeResource(getResources(), R.drawable.default_background); // Chargement image défaut
                    updateMetadata();
                    showNotification(currentCoverImage);
                }

            };

            // Lancement du chargement Glide
            Glide.with(getApplicationContext())
                    .asBitmap()
                    .load(MediaPlayerManager.getCurrentMusic().getUriCoverAlbum())
                    .into(currentLoadTarget);

        }else{
            showNotification(currentCoverImage);
        }
    }

    /**
     * Permet de montrer la notification après mise à jour
     * @param cover : la cover de la musique
     */
    private void showNotification(Bitmap cover){
        Notification notification = createNotification(cover);
        if(!isForeground){
            startForeground(1, notification); // On démarre la notif la première fois
            isForeground = true;


        }
        else{
            NotificationManagerCompat.from(this).notify(1, notification); // mises à jour
        }
    }


    /**
     * Crée un PendingIntent qui sera déclenché quand on appuie sur un bouton de notification
     */
    private PendingIntent getPendingIntent(String pfAction) {
        Intent intent = new Intent(this, MusicService.class); //On cible le service lui-même
        intent.putExtra("ACTION", pfAction); //On met l'action à exécuter dans l'intent

        int requestCode;
        //On met un code de requete unique pour chaque action
        //Permet de différencier chaque pendingIntent, sinon il écrase et relance le meme, ça se résulte à la meme action sur tous les boutons
        switch (pfAction) {
            case "PLAY_SELECTED_INDICE":
                requestCode = 1;
                break;
            case "TOGGLE_PAUSE":
                requestCode = 2;
                break;
            case "NEXT":
                requestCode = 3;
                break;
            case "PREVIOUS":
                requestCode = 4;
                break;
            default:
                requestCode = 2;

        }


        return PendingIntent.getService(
                this,   //Contexte : le Service actuel
                requestCode,      // requestCode : un identifiant unique pour ce PendingIntent
                intent,  // L’intent qui décrit l’action à effectuer
                PendingIntent.FLAG_UPDATE_CURRENT //Option qui indique comment gérer un PendingIntent déjà existant
        );
    }


    /**
     * Permet de mettre à jour les métadonnées de la MediaSession en cours
     */
    private void updateMetadata() {

        //On récupère le titre de la musique actuellement jouée
        // String title = MediaPlayerManager.getCurrentMusic() == null ? "Aucune musique" : MediaPlayerManager.getCurrentMusic().getTitre();
        String title = "Aucune musique";
        if (MediaPlayerManager.getCurrentMusic() != null) {
            title = MediaPlayerManager.getCurrentMusic().getTitre();
            if (title == null) title = "Titre inconnu";
        }
        //Gestion du titre en fonction de si la musique a n album ou non
        String titreAlbum = MediaPlayerManager.getCurrentMusic() != null ? MediaPlayerManager.getCurrentMusic().getTitreAlbum() : "";
        if (titreAlbum == null) {
            titreAlbum = "";
        }

        //Gestion du nom de l'artiste en fonction de si la musique a un artiste
        String nomArtiste = MediaPlayerManager.getCurrentMusic() != null ? MediaPlayerManager.getCurrentMusic().getArtiste() : "Artiste inconnu";
        if (nomArtiste == null) {
            nomArtiste = "Artiste inconnu";
        }

        long dureeMusique = MediaPlayerManager.getMusicDuration(); //Récupérer durée musique

        //Remplissage des données de la média session (utile pour transmettre les infos aux appareils BT)
        //Meilleur rendu sur la notif, android l'utilise pour la construire
        mediaSession.setMetadata(new MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title)
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, nomArtiste)
                .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, titreAlbum)
                .putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, currentCoverImage)
                .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, dureeMusique)
                .build());
    }


    /**
     * Permet de mettre à jour l'état interne de la MediaSession
     * Informe android de la position de la musique, de l'état pause etc
     * et des actions disponibles
     */
    private void updatePlaybackState() {
        boolean isPlaying = MediaPlayerManager.isPlaying(); //Récupération de l'état de pause
        long position = MediaPlayerManager.getCurrentPosition(); //Récupérer la position actuelle de la musique
        long actions = PlaybackStateCompat.ACTION_PLAY_PAUSE //Définition des différentes action disponibles
                | PlaybackStateCompat.ACTION_PLAY
                | PlaybackStateCompat.ACTION_PAUSE
                | PlaybackStateCompat.ACTION_SKIP_TO_NEXT
                | PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
                | PlaybackStateCompat.ACTION_SEEK_TO; //Pour défiler avec la barre de progression

        PlaybackStateCompat state = new PlaybackStateCompat.Builder() //On définit l'état
                .setActions(actions)
                .setState(isPlaying? PlaybackStateCompat.STATE_PLAYING : PlaybackStateCompat.STATE_PAUSED ,
                        position,
                        isPlaying ? 1.0f : 0.0f, //Vitesse 0 = pause , VIstesse 1 = lecture
                        SystemClock.elapsedRealtime()
                )
                .build();
        mediaSession.setPlaybackState(state); //On met le playback state dans la media session


    }

    /**
     * Permet de rénitialiser l'état interne de la MediaSession
     * et repassser la barre de progression à 0
     */
    private void updatePlaybackStateToBuffering() {
        long actions = PlaybackStateCompat.ACTION_PLAY_PAUSE
                | PlaybackStateCompat.ACTION_SKIP_TO_NEXT
                | PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
                | PlaybackStateCompat.ACTION_SEEK_TO;

        PlaybackStateCompat state = new PlaybackStateCompat.Builder()
                .setActions(actions)
                .setState(PlaybackStateCompat.STATE_BUFFERING, 0, 0f, SystemClock.elapsedRealtime())
                .build();

        mediaSession.setPlaybackState(state);
    }






    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

}