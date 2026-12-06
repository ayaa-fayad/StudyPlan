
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

        // Marquer la tâche comme terminée
        btnTerminer.setOnClickListener(v -> {

            Tache tache =
                    GestionTaches.listeTaches.get(position);

            tache.terminee = true;

            afficherDetails();

            Toast.makeText(this,
                    "Tâche terminée !",
                    Toast.LENGTH_SHORT).show();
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
