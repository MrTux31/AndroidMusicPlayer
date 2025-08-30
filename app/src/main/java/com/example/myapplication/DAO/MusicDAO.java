package com.example.myapplication.DAO;

import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;

import com.example.myapplication.model.MusicItem;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe permettant de faire différentes requetes dans le MediaStore d'android
 */

public class MusicDAO {


    /**Scan toutes les musiques du tel et ajoute cela à la liste des musiques
     * Permet de de créer des URI pour toutes les musiques du tel, utilisable par media player
     *
     * L'utilisation d'uri facilite les droits d'accès aux ressources contrairement à un chemin
     *
     * @param context : le contexte de l'application
     * @return une liste de MusicItem, c'est à dire toutes les musiques trouvées
     * */
    public List<MusicItem> findAllMusic(Context context){

        List<MusicItem> listMusic = new ArrayList<>(); //La liste de toutes les musiques

        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI; //Demander à Android tt les fichiers audio dans mem interne
        //Media store = BD interne du tel (référence tt les medias)

        //Préparation de la requete au MediaStore
        //On va récupérer L'iD, le titre, l'artiste etc...
        String[] projection = {MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST,MediaStore.Audio.Media.ALBUM,MediaStore.Audio.Media.ALBUM_ID};
        String selection = MediaStore.Audio.Media.IS_MUSIC + //Prédicat de sélection
                " AND " + MediaStore.Audio.Media.DATA + " NOT LIKE '%/Alarms/%'" + //Exclusion des dossiers poubelles
                " AND " + MediaStore.Audio.Media.DATA + " NOT LIKE '%/Ringtones/%'" +
                " AND " + MediaStore.Audio.Media.DATA + " NOT LIKE '%/WhatsApp/Media/WhatsApp Audio/%'" +
                " AND " + MediaStore.Audio.Media.DATA + " NOT LIKE '%/WhatsApp/Media/WhatsApp Documents/%'";


        //Lancement de la requete vers le MediaStore
        //Création d'un cursor qui va parcourir les données renvoyées par la requete
        try(Cursor cursor = context.getContentResolver().query(uri, projection, selection,null,null)){ //ContentResolver.query() = lance une requête
            //Explication : "Va interroger le MediaStore, retourne-moi toutes les lignes, mais seulement avec la colonne DATA"

            if(cursor != null){
                //Récupération de l'indice de la colonne où se trouve "_ID", c-à-d l''id des fichiers musiques
                //Si il existe pas on throw une exception
                int indiceColonne_ID_Musique = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
                int indiceColonne_ID_Album = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID);
                int indiceColonneArtiste = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
                int indiceColonneTitre = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE); //Le titre de la musique
                int indiceColonneTitreAlbum = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM); //Le titre de l'album

                while(cursor.moveToNext()){ //Tant qu'il reste des fichiers audios à parcourir dans le curseur
                    long idMusique = cursor.getLong(indiceColonne_ID_Musique); //On récup l'ID de la musique
                    long idAlbum = cursor.getLong(indiceColonne_ID_Album); //On récup l'ID de l'album de la musique
                    String artiste = cursor.getString(indiceColonneArtiste); //On récup l'artiste
                    String titre = cursor.getString(indiceColonneTitre);  //On récupère le titre
                    String titreAlbum = cursor.getString(indiceColonneTitreAlbum); //On récup le titre de l'album


                    // Construction de l'Uri utilisable par MediaPlayer avec l'id de la musique
                    Uri uriMusique = ContentUris.withAppendedId(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, idMusique
                    );
                    // Construction de l'Uri utilisable par MediaPlayer avec l'id de l'album pour récupérer les images cover

                    Uri uriCoverAlbum = null;
                    if(idAlbum > 0){
                        uriCoverAlbum = Uri.parse("content://media/external/audio/albumart/"+idAlbum);
                    }

                    MusicItem nouvelleMusique = new MusicItem(uriMusique,uriCoverAlbum,artiste,titre,titreAlbum); //On crée l'objet musique avec nos infos écessaires
                    listMusic.add(nouvelleMusique); //On ajoute la musique dans la liste

                }
            }

        }
        return listMusic; //On retourne la liste complète
    }






    //TO DO : Fonction findByIDAlbum : trouver toutes les musiques d'un album




}
