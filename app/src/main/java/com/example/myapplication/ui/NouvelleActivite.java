package com.example.myapplication.ui;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.DAO.MusicDAO;
import com.example.myapplication.R;
import com.example.myapplication.media.MediaPlayerManager;
import com.example.myapplication.model.MusicItem;
import com.example.myapplication.service.MusicService;

import java.util.ArrayList;
import java.util.List;

public class NouvelleActivite extends AppCompatActivity {

    private List<MusicItem> listMusic = new ArrayList<>(); //La liste de toutes les musiques du tel
    private ListView listView;
    ArrayAdapter<MusicItem> adapterListView; //L'adaptateur de la listView

    private MusicDAO daoMusique = new MusicDAO();


    //Classe de la nouvelle activité créée

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nouvelle_activite);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setTitle("Lecteur"); //Changer titre app
        Intent i = getIntent(); //Récupérer l'intent qu'on a fait passer avec la main
        String texteRecup = i.getStringExtra("Test"); //Récupérer le texte

        this.listView = findViewById(R.id.listView); // Récupération de la listView créée
        initListView(); //On fait la procédure d'initialisation

        MediaPlayerManager.initializePlayer(this); //On initialise le Manager

//        //Procédure de démarrage du service
//        Intent intent = new Intent(this, MusicService.class);
//        startService(intent);

        //Listener sur la listView qui va détecter un clic
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) { //position : l'indice de l'elt dans la liste

                //Envoi d'un intent au service pour lui faire déclencher l'action de lecture de la musique
                Intent intent = new Intent(NouvelleActivite.this, MusicService.class); //On cible le service lui-même
                intent.putExtra("ACTION","PLAY_SELECTED_INDICE"); //On met l'action à exécuter dans l'intent
                intent.putExtra("INDICE",position); //On met l'indice sélectionné dans l'intent
                ContextCompat.startForegroundService(NouvelleActivite.this,intent); //Démarrer le service

            }
        });


        //On définit le listener du MediaPlayerManager pour qu'il mette a jour l'affichage de la liste quand on fait un clic
        //===> On va mettre la couleur à jour
        //On ajoute ce listener dans la liste du MediaPlayerManager
        MediaPlayerManager.setOnTrackChangeListener(new MediaPlayerManager.OnTrackChangeListener(){ //on crée l'objet de l'interface définie
            @Override
            public void onTrackChanged(){ //On lui définit sa méthode, celle ci est appelé dans MediaPlayerManager plusieurs fois. Cf next(), previous(), playSelectedIndice()
                updateListView();
            }
        });





        //Vérification de la perm de lire le stockage

        // Android 13 et plus
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Vérifie si on a déjà la permission pour lire les fichiers audio
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) {
                // Pas encore accordée → on demande à l’utilisateur
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_MEDIA_AUDIO}, 1);
            } else {
                // Déjà accordée → on récupère et affiche les musiques
                scanMusiques(this);

            }
        }
        // Android 12 et moins
        else {
            // Vérifie si on a déjà la permission pour lire le stockage externe
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                // Pas encore accordée → on demande à l’utilisateur
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
            } else {
                // Déjà accordée → on récupère et affiche les musiques
                scanMusiques(this);


            }
        }

        //Définition des listeners sur les boutons

        ImageButton btnPlay = findViewById(R.id.btnPlay); //Récupération du bouton play
        btnPlay.setOnClickListener(new View.OnClickListener() { //Création d'un listener
            @Override
            public void onClick(View v) {

                //Envoi d'un intent au service pour lui faire déclencher l'action de lecture de pause
                Intent intent = new Intent(NouvelleActivite.this, MusicService.class); //On cible le service lui-même
                intent.putExtra("ACTION","TOGGLE_PAUSE"); //On met l'action à exécuter dans l'intent
                ContextCompat.startForegroundService(NouvelleActivite.this,intent); //Démarrer le service
            }
        });

        ImageButton btnNext = findViewById(R.id.btnNext); //Récupération du bouton Next
        btnNext.setOnClickListener(new View.OnClickListener() { //Création d'un listener
            @Override
            public void onClick(View v) {
                //Envoi d'un intent au service pour lui faire déclencher l'action de lecture de la musique suivante
                Intent intent = new Intent(NouvelleActivite.this, MusicService.class); //On cible le service lui-même
                intent.putExtra("ACTION","NEXT"); //On met l'action à exécuter dans l'intent
                ContextCompat.startForegroundService(NouvelleActivite.this,intent); //Démarrer le service

            }
        });

        ImageButton btnPrev = findViewById(R.id.btnPrev); //Récupération du bouton Prev
        btnPrev.setOnClickListener(new View.OnClickListener() { //Création d'un listener
            @Override
            public void onClick(View v) {
                //Envoi d'un intent au service pour lui faire déclencher l'action de lecture de la musique préécédente
                Intent intent = new Intent(NouvelleActivite.this, MusicService.class); //On cible le service lui-même
                intent.putExtra("ACTION","PREVIOUS"); //On met l'action à exécuter dans l'intent
                ContextCompat.startForegroundService(NouvelleActivite.this,intent); //Démarrer le service

            }
        });

    }

    /**
     * Permet d'initialiser la listView = LE MOULE A GATEAU
     */

    public void initListView() {
        //On fait un Adapter de music item, pour que la liste des musiques puisse etre insérée dans la listView
        adapterListView = new ArrayAdapter<>(this, android.R.layout.simple_list_item_2, android.R.id.text1, this.listMusic) {
        //Création classe anonyme qui hérite de ArrayAdapter<MusicItem>
        //Redéfinition de la manièrer dont les elt sont affichés
        @Override
        //La méthode getView sera appelé pour chaque élément visible dans la ListView
        public View getView(int position, View convertView, ViewGroup parent) {  //Position : l'index de l'élément
            View view = super.getView(position, convertView, parent); //Récupérer "simple_list_item_2
            //Récupérer les deux TextView de simple_list_item_2
            TextView text1 = view.findViewById(android.R.id.text1); // Premier texte
            TextView text2 = view.findViewById(android.R.id.text2); // Deuxième texte

            // On récupère l'objet MusicItem correspondant à la position de la ListView
            MusicItem musique = getItem(position);
            // On vérifie que l'objet n'est pas null
            if (musique != null) {
                // On met le titre de la musique dans le premier TextView
                text1.setText(musique.getTitre());
                // On met l'artiste dans le deuxième TextView
                text2.setText(musique.getArtiste());
            }

            //Détecter la musique en cours de lecture pour mettre la couleur
            if(MediaPlayerManager.getIndiceLecture() != null){
                if (position == MediaPlayerManager.getIndiceLecture()) {
            // Couleur jaune-orange semi-transparente
                    view.setBackgroundColor(Color.parseColor("#88FFBB33"));
                } else {
                    view.setBackgroundColor(Color.TRANSPARENT); //Sans couleur
                }
            }


            // On retourne la vue complète pour qu'elle s'affiche dans la ListView
            return view;
        }
    };
    this.listView.setAdapter(adapterListView); //Définir l'adaptateur
}

    /**
     * Permet de rafraichir la ListView
     */
    public void updateListView(){
        if(adapterListView != null){
            adapterListView.notifyDataSetChanged(); //On préviens l'adapter que le contenu a changé
        }
    }


    /**
     * Permet de déclencher une action lorsque l'utilisateur clique sur "Autoriser"
     */

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 1) { // Notre code de requête
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // L’utilisateur a accepté → on récupère et affiche les musiques
                scanMusiques(this); //On lance le scan des musiques

            } else {
                System.out.println("Permission refusée.");
            }
        }
    }

    // Gestion du media player


//    /**
//     * Scan toutes les musiques du tel et ajoute cela à la liste des musiques
//     */
//    public void scanMusiques(Context context) {
//        listMusic.addAll(daoMusique.findAllMusic(this)); //On récup la liste des musiques
//        updateListView(); //On met a jour le contenu de la listView (faire apparaitre tous les musicItems)
//        MediaPlayerManager.initialize(this, listMusic); //On lui file la playlist
//
//    }

    public void scanMusiques(Context context) {
        // On crée un thread pour ne pas bloquer l'UI
        //Faire les taches lourdes dans des nouveaux threads = évite le lag
        new Thread(() -> {
            // Lecture des musiques (opération lourde)
            List<MusicItem> musiques = daoMusique.findAllMusic(context);

            // Retour sur le thread principal pour mettre à jour l'UI
            runOnUiThread(() -> {
                if (musiques != null) {
                    if(MediaPlayerManager.getPlaylist() == null || MediaPlayerManager.getPlaylist().isEmpty()) {
                        listMusic.clear();
                        listMusic.addAll(musiques);
                        MediaPlayerManager.initializePlaylist(listMusic); // initialise le lecteur seulement si il est vide
                    }else{
                        listMusic.clear();
                        listMusic.addAll(MediaPlayerManager.getPlaylist()); // Récupère l'ancienne playlist
                    }
                }
                updateListView(); // prévient l'adaptateur que la liste a changé
            });
        }).start();
    }



}

