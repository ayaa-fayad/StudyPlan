
package com.example.studyplan;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class FormulaireTacheActivity extends AppCompatActivity {

    EditText edtTitre, edtMatiere, edtDate;
    Button btnEnregistrer;

    int position = -1;
    boolean modeModification = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulaire_tache);

        edtTitre = findViewById(R.id.edtTitre);
        edtMatiere = findViewById(R.id.edtMatiere);
        edtDate = findViewById(R.id.edtDate);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);

        // Vérifier le mode : ajout ou modification
        String mode = getIntent().getStringExtra("mode");

        if ("modification".equals(mode)) {

            modeModification = true;
            position = getIntent().getIntExtra("position", -1);

            if (position >= 0 &&
                    position < GestionTaches.listeTaches.size()) {

                Tache tache = GestionTaches.listeTaches.get(position);

                // Remplir les champs avec les anciennes informations
                edtTitre.setText(tache.titre);
                edtMatiere.setText(tache.matiere);
                edtDate.setText(tache.date);

                btnEnregistrer.setText("Enregistrer les modifications");

            } else {
                Toast.makeText(this,
                        "Tâche introuvable",
                        Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }

        // Ouvrir le calendrier
        edtDate.setOnClickListener(v -> {

            Calendar calendrier = Calendar.getInstance();

            DatePickerDialog datePicker = new DatePickerDialog(
                    FormulaireTacheActivity.this,
                    (view, year, month, dayOfMonth) -> {

                        String date = String.format(
                                Locale.getDefault(),
                                "%02d/%02d/%04d",
                                dayOfMonth,
                                month + 1,
                                year
                        );

                        edtDate.setText(date);
                    },
                    calendrier.get(Calendar.YEAR),
                    calendrier.get(Calendar.MONTH),
                    calendrier.get(Calendar.DAY_OF_MONTH)
            );

            datePicker.show();
        });

        // Enregistrer ou modifier
        btnEnregistrer.setOnClickListener(v -> {

            String titre = edtTitre.getText().toString().trim();
            String matiere = edtMatiere.getText().toString().trim();
            String date = edtDate.getText().toString().trim();

            if (titre.isEmpty() || matiere.isEmpty() || date.isEmpty()) {

                Toast.makeText(this,
                        "Veuillez remplir tous les champs",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            btnEnregistrer.setEnabled(false);

            if (modeModification) {

                // Modifier la tâche existante sur le serveur
                Tache tache = GestionTaches.listeTaches.get(position);

                ApiClient.modifier(
                        tache.id,
                        titre,
                        matiere,
                        date,
                        tache.terminee,
                        new ApiClient.Reponse<Tache>() {

                            @Override
                            public void succes(Tache miseAJour) {
                                GestionTaches.listeTaches.set(position, miseAJour);

                                Toast.makeText(FormulaireTacheActivity.this,
                                        "Tâche modifiée avec succès !",
                                        Toast.LENGTH_SHORT).show();

                                finish();
                            }

                            @Override
                            public void echec(String message) {
                                btnEnregistrer.setEnabled(true);

                                Toast.makeText(FormulaireTacheActivity.this,
                                        message,
                                        Toast.LENGTH_LONG).show();
                            }
                        }
                );

            } else {

                // Ajouter une nouvelle tâche sur le serveur
                ApiClient.ajouter(
                        titre,
                        matiere,
                        date,
                        new ApiClient.Reponse<Tache>() {

                            @Override
                            public void succes(Tache nouvelleTache) {
                                GestionTaches.listeTaches.add(nouvelleTache);

                                Toast.makeText(FormulaireTacheActivity.this,
                                        "Tâche ajoutée avec succès !",
                                        Toast.LENGTH_SHORT).show();

                                finish();
                            }

                            @Override
                            public void echec(String message) {
                                btnEnregistrer.setEnabled(true);

                                Toast.makeText(FormulaireTacheActivity.this,
                                        message,
                                        Toast.LENGTH_LONG).show();
                            }
                        }
                );
            }
        });
    }
}
