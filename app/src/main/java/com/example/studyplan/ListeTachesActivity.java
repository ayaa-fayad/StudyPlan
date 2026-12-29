
package com.example.studyplan;

import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.app.AlertDialog;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ListeTachesActivity extends AppCompatActivity {

    Button btnAjouter;
    LinearLayout containerTaches;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_taches);

        btnAjouter = findViewById(R.id.btnAjouter);
        containerTaches = findViewById(R.id.containerTaches);

        btnAjouter.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ListeTachesActivity.this,
                    FormulaireTacheActivity.class
            );
            intent.putExtra("mode", "ajout");
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        afficherTaches();
        chargerTaches();
    }

    // Récupère la liste depuis le backend Java
    private void chargerTaches() {

        ApiClient.lister(new ApiClient.Reponse<java.util.List<Tache>>() {

            @Override
            public void succes(java.util.List<Tache> taches) {
                GestionTaches.remplacer(taches);
                afficherTaches();
            }

            @Override
            public void echec(String message) {
                Toast.makeText(
                        ListeTachesActivity.this,
                        message + " — démarre le backend Java.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void afficherTaches() {

        containerTaches.removeAllViews();

        if (GestionTaches.listeTaches.isEmpty()) {

            TextView message = new TextView(this);
            message.setText("🌷 Aucune tâche pour le moment.\nAjoute ta première tâche !");
            message.setTextColor(Color.rgb(142, 107, 190));
            message.setTextSize(16);
            message.setGravity(Gravity.CENTER);
            message.setPadding(20, 40, 20, 40);

            containerTaches.addView(message);
            return;
        }

        for (int i = 0; i < GestionTaches.listeTaches.size(); i++) {

            final int position = i;
            Tache tache = GestionTaches.listeTaches.get(i);

            // Carte de la tâche
            LinearLayout carte = new LinearLayout(this);
            carte.setOrientation(LinearLayout.VERTICAL);
            carte.setPadding(35, 30, 35, 30);
            carte.setBackgroundResource(R.drawable.bg_card);
            carte.setElevation(4);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.setMargins(0, 0, 0, 25);
            carte.setLayoutParams(params);

            // Titre
            TextView titre = new TextView(this);
            titre.setText(tache.titre);
            titre.setTextColor(Color.rgb(91, 75, 219));
            titre.setTextSize(19);
            titre.setTypeface(null, Typeface.BOLD);

            // Matière
            TextView matiere = new TextView(this);
            matiere.setText("Matière : " + tache.matiere);
            matiere.setTextColor(Color.rgb(142, 107, 190));
            matiere.setTextSize(15);
            matiere.setPadding(0, 12, 0, 0);

            // Date
            TextView date = new TextView(this);
            date.setText("📅 Date limite : " + tache.date);
            date.setTextColor(Color.rgb(142, 107, 190));
            date.setTextSize(15);
            date.setPadding(0, 8, 0, 0);

            // Statut
            TextView statut = new TextView(this);

            if (tache.terminee) {
                statut.setText("Statut : Terminée ✓");
                statut.setTextColor(Color.rgb(75, 150, 110));
            } else {
                statut.setText("Statut : En cours");
                statut.setTextColor(Color.rgb(209, 138, 155));
            }

            statut.setTextSize(15);
            statut.setTypeface(null, Typeface.BOLD);
            statut.setPadding(0, 8, 0, 15);

            // Bouton détails
            Button btnDetails = new Button(this);
            btnDetails.setText("Voir les détails");
            btnDetails.setTextColor(Color.WHITE);
            btnDetails.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(181, 154, 216)
                    )
            );

            btnDetails.setOnClickListener(v -> {
                Intent intent = new Intent(
                        ListeTachesActivity.this,
                        DetailTacheActivity.class
                );
                intent.putExtra("position", position);
                startActivity(intent);
            });

            // Bouton modifier
            Button btnModifier = new Button(this);
            btnModifier.setText("Modifier");
            btnModifier.setTextColor(Color.WHITE);
            btnModifier.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(142, 107, 190)
                    )
            );

            btnModifier.setOnClickListener(v -> {
                Intent intent = new Intent(
                        ListeTachesActivity.this,
                        FormulaireTacheActivity.class
                );
                intent.putExtra("mode", "modification");
                intent.putExtra("position", position);
                startActivity(intent);
            });

            // Bouton supprimer
            Button btnSupprimer = new Button(this);
            btnSupprimer.setText("Supprimer");
            btnSupprimer.setTextColor(Color.WHITE);
            btnSupprimer.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            Color.rgb(209, 138, 155)
                    )
            );

            btnSupprimer.setOnClickListener(v -> {

                new AlertDialog.Builder(this)
                        .setTitle("Supprimer la tâche")
                        .setMessage("Voulez-vous vraiment supprimer cette tâche ?")
                        .setPositiveButton("Oui", (dialog, which) -> {

                            Tache aSupprimer =
                                    GestionTaches.listeTaches.get(position);

                            ApiClient.supprimer(
                                    aSupprimer.id,
                                    new ApiClient.Reponse<String>() {

                                        @Override
                                        public void succes(String donnees) {
                                            GestionTaches.listeTaches.remove(position);

                                            Toast.makeText(
                                                    ListeTachesActivity.this,
                                                    "Tâche supprimée !",
                                                    Toast.LENGTH_SHORT
                                            ).show();

                                            afficherTaches();
                                        }

                                        @Override
                                        public void echec(String message) {
                                            Toast.makeText(
                                                    ListeTachesActivity.this,
                                                    message,
                                                    Toast.LENGTH_LONG
                                            ).show();
                                        }
                                    }
                            );
                        })
                        .setNegativeButton("Non", null)
                        .show();
            });

            // Ajouter les éléments dans la carte
            carte.addView(titre);
            carte.addView(matiere);
            carte.addView(date);
            carte.addView(statut);
            carte.addView(btnDetails);
            carte.addView(btnModifier);
            carte.addView(btnSupprimer);

            containerTaches.addView(carte);
        }
    }
}
