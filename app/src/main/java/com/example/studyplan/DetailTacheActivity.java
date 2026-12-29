
package com.example.studyplan;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailTacheActivity extends AppCompatActivity {

    TextView txtTitreDetail, txtMatiereDetail;
    TextView txtDateDetail, txtEtatDetail;

    Button btnModifier, btnTerminer, btnRetour;

    int position;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_tache);

        // Récupération des éléments XML
        txtTitreDetail = findViewById(R.id.txtTitreDetail);
        txtMatiereDetail = findViewById(R.id.txtMatiereDetail);
        txtDateDetail = findViewById(R.id.txtDateDetail);
        txtEtatDetail = findViewById(R.id.txtEtatDetail);

        btnModifier = findViewById(R.id.btnModifier);
        btnTerminer = findViewById(R.id.btnTerminer);
        btnRetour = findViewById(R.id.btnRetour);

        // Récupérer la position de la tâche
        position = getIntent().getIntExtra("position", -1);

        if (position < 0 ||
                position >= GestionTaches.listeTaches.size()) {

            Toast.makeText(this,
                    "Tâche introuvable",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        afficherDetails();

        // Retour à la page d'accueil
        btnRetour.setOnClickListener(v -> {
            finish();
        });

        // Modifier la tâche
        btnModifier.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DetailTacheActivity.this,
                    FormulaireTacheActivity.class
            );

            intent.putExtra("mode", "modification");
            intent.putExtra("position", position);

            startActivity(intent);
        });

        // Marquer la tâche comme terminée sur le serveur
        btnTerminer.setOnClickListener(v -> {

            Tache tache =
                    GestionTaches.listeTaches.get(position);

            if (tache.terminee) {
                return;
            }

            ApiClient.terminer(
                    tache.id,
                    new ApiClient.Reponse<Tache>() {

                        @Override
                        public void succes(Tache miseAJour) {
                            GestionTaches.listeTaches.set(position, miseAJour);

                            afficherDetails();

                            Toast.makeText(DetailTacheActivity.this,
                                    "Tâche terminée !",
                                    Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void echec(String message) {
                            Toast.makeText(DetailTacheActivity.this,
                                    message,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
            );
        });
    }

    // Afficher les informations de la tâche
    private void afficherDetails() {

        Tache tache =
                GestionTaches.listeTaches.get(position);

        txtTitreDetail.setText(tache.titre);
        txtMatiereDetail.setText(tache.matiere);
        txtDateDetail.setText(tache.date);

        if (tache.terminee) {
            txtEtatDetail.setText("Terminée ✓");
            btnTerminer.setText("Tâche terminée ✓");
        } else {
            txtEtatDetail.setText("En cours");
            btnTerminer.setText("Marquer comme terminée");
        }
    }

    // Actualiser les détails après une modification
    @Override
    protected void onResume() {
        super.onResume();

        if (position >= 0 &&
                position < GestionTaches.listeTaches.size()) {
            afficherDetails();
        }
    }
}
