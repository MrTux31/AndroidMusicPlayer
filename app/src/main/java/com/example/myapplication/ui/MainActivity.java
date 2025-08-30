package com.example.myapplication.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;

public class MainActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main); //Charger la vue correspondante


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });




        //Scan auto des musiques

//        File musicFolder = new File(Environment.getExternalStorageDirectory(), "Music");
//        if (musicFolder.exists() && musicFolder.isDirectory()) {
//            String[] paths = musicFolder.list((dir, name) -> name.endsWith(".mp3") || name.endsWith(".wav") || name.endsWith(".flac"));
//            if (paths != null) {
//                for (String filename : paths) {
//                    File file = new File(musicFolder, filename);
//                    MediaScannerConnection.scanFile(this, new String[]{file.getAbsolutePath()}, null, null);
//                }
//            }
//        }
    }

    public void disable1(View v){ //Premiere version
        v.setEnabled(false);
        ((Button)v).setText("Désactivé");//Cast de la View vers un Button

    }

    public void disable2(View v){ //Deuxième version

        findViewById(R.id.button2).setEnabled(false);
        ((Button)findViewById(R.id.button2)).setText("Désactivé"); //Cast de la View vers un Button

    }


    public void changerTexteBouton(View pfBouton){ //Android attends un type "View" en param
        Button bouton = (Button) pfBouton; //Cast du type View vers le type Button (bouton hérite de view)
        bouton.setText("Test");
    }

    public void changerTextView(View pfBouton){ //On fait un affichage qui incrémente un nombre
        Button bouton = (Button) pfBouton; //Cast du type View vers le type Button
        TextView text = findViewById(R.id.textView); //Récupération du textView grâce à son id

        String contenu = text.getText().toString(); //Récupération du string du bouton
        int addition = Integer.parseInt(contenu) + 1; //On convertit le string en int et on ajoute 1
        text.setText(""+addition); //On remplace le nouveau nombre dans le bouton

    }

    public void saisieTexte(View v){

        //EditText edit = findViewById(R.id.source); //Récupération du champ texte
        //String texte = edit.getText().toString(); //Récupération du texte

        //Pareil
        //Récupération
        String texte = ((EditText)findViewById(R.id.source)).getText().toString(); //Récupérer le texte dans le champ "EditText"

        //Affichage
        ((TextView)findViewById(R.id.output)).setText(texte); //On met le texte récupérée en INPUT (EditText) et on le met dans le champ OUTPUT (TextView)

        Toast.makeText(this, "Alert", Toast.LENGTH_LONG).show(); //Créer un petit message d'alerte

    }

    public void lancerNouvelleActivite(View v){

        //Créer une nouvelle activité
        Intent i = new Intent(this, NouvelleActivite.class);

        //Faire passer des données dans l'intent pour la nouvelle activité
        i.putExtra("Test","Hello");

        //Démarrer l'activité
        startActivity(i);

    }





}