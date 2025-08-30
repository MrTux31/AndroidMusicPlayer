package com.example.myapplication.model;


import android.database.Cursor;

import android.net.Uri;

import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;

/**
 * Représente une musique
 */
public class MusicItem {

    private Uri uriDestinationMusique; //uri de la destination du fichier audio
    private Uri uriCoverAlbum; //uri de la destination de l'image de cover
    private String artiste;
    private String titre; //Le titre de la musique
    private String titreAlbum; //Le titre de l'album de la musique

    public MusicItem(Uri pfUriMusique, Uri pfUriCoverAlbum, String pfArtiste,  String pfTitre, String pfTitreAlbum){
        this.uriDestinationMusique = pfUriMusique;
        this.uriCoverAlbum = pfUriCoverAlbum;
        this.artiste = pfArtiste;
        this.titre = pfTitre;
        this.titreAlbum = pfTitreAlbum;
    }

    public Uri getUriDestination(){
        return this.uriDestinationMusique;
    } //La destination du fichier audio

    public Uri getUriCoverAlbum() {
        return uriCoverAlbum;
    }

    public String getTitre(){
        return this.titre;
    }

    public String getArtiste(){
        return this.artiste;
    }

    public String getTitreAlbum(){return this.titreAlbum;}

    /**
     * Permet de convertir le MusicItem en MediaItem
     * @return le MediaItem
     */
    public MediaItem toMediaItem(){
        MediaMetadata metadata = new MediaMetadata.Builder()
                .setTitle(titre)
                .setArtist(artiste)
                .setAlbumTitle(titreAlbum)
                .setArtworkUri(uriCoverAlbum) // pochette de l’album
                .build();

        return new MediaItem.Builder()
                .setUri(uriDestinationMusique) // la vraie URI du fichier audio
                .setMediaMetadata(metadata)    // on colle tes infos
                .build();
    }


}
