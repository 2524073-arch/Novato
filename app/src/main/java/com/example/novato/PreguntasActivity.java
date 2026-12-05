package com.example.novato;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PreguntasActivity extends AppCompatActivity {

    private final String[] MATERIAS = {"Programación", "Bases de datos", "Matemáticas",
            "Redes", "Inglés", "Otra"};

    private FirebaseFirestore db;
    private String uid;
    private LinearLayout llPreguntas;
    private TextView tvVacio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preguntas);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        uid = user.getUid();
        db = FirebaseFirestore.getInstance();

        llPreguntas = findViewById(R.id.llPreguntas);
        tvVacio = findViewById(R.id.tvVacio);
        EditText etPregunta = findViewById(R.id.etPregunta);
        MaterialButton btnPreguntar = findViewById(R.id.btnPreguntar);
        Spinner spMateria = findViewById(R.id.spMateria);
        spMateria.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, MATERIAS));

        btnPreguntar.setOnClickListener(v -> {
            String texto = etPregunta.getText().toString().trim();
            if (texto.length() < 10) {
                Toast.makeText(this, "Escribe una pregunta un poco más larga", Toast.LENGTH_SHORT).show();
                return;
            }
            Map<String, Object> datos = new HashMap<>();
            datos.put("texto", texto);
            datos.put("materia", spMateria.getSelectedItem().toString());
            datos.put("fecha", System.currentTimeMillis());
            datos.put("uid", uid);
            datos.put("respuestas", new ArrayList<String>());

            db.collection("preguntas").add(datos)
                    .addOnSuccessListener(r -> {
                        etPregunta.setText("");
                        Toast.makeText(this, "Pregunta publicada de forma anónima", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });

        db.collection("preguntas").orderBy("fecha", Query.Direction.DESCENDING)
                .addSnapshotListener(this, (snap, err) -> {
                    if (snap == null) return;
                    pintar(snap.getDocuments());
                });
    }

    private void pintar(List<DocumentSnapshot> docs) {
        llPreguntas.removeAllViews();
        tvVacio.setVisibility(docs.isEmpty() ? View.VISIBLE : View.GONE);
        float d = getResources().getDisplayMetrics().density;
        int p = (int) (16 * d);

        for (DocumentSnapshot doc : docs) {
            String id = doc.getId();

            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = (int) (12 * d);
            card.setLayoutParams(lp);
            card.setRadius(20 * d);
            card.setCardElevation(4 * d);
            card.setCardBackgroundColor(0xFFFFFFFF);

            LinearLayout caja = new LinearLayout(this);
            caja.setOrientation(LinearLayout.VERTICAL);
            caja.setPadding(p, p, p, p);

            TextView tvMateria = new TextView(this);
            tvMateria.setText("📚 " + doc.getString("materia"));
            tvMateria.setTextColor(0xFFE67E22);

            TextView tvTexto = new TextView(this);
            tvTexto.setText(doc.getString("texto"));
            tvTexto.setTextSize(17);
            tvTexto.setTextColor(0xFF1F3864);
            tvTexto.setTypeface(null, Typeface.BOLD);
            tvTexto.setPadding(0, (int) (4 * d), 0, (int) (6 * d));

            caja.addView(tvMateria);
            caja.addView(tvTexto);

            List<String> respuestas = (List<String>) doc.get("respuestas");
            if (respuestas != null) {
                for (String r : respuestas) {
                    TextView tvR = new TextView(this);
                    tvR.setText("💬 " + r);
                    tvR.setPadding(0, (int) (4 * d), 0, (int) (4 * d));
                    caja.addView(tvR);
                }
            }

            MaterialButton btn = new MaterialButton(this);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (int) (48 * d));
            bp.topMargin = (int) (8 * d);
            btn.setLayoutParams(bp);
            btn.setCornerRadius((int) (16 * d));
            btn.setText("Responder");
            btn.setOnClickListener(v -> responder(id));
            caja.addView(btn);

            card.addView(caja);
            llPreguntas.addView(card);
        }
    }

    private void responder(String id) {
        EditText input = new EditText(this);
        input.setHint("Escribe tu respuesta");
        new AlertDialog.Builder(this)
                .setTitle("Responder de forma anónima")
                .setView(input)
                .setPositiveButton("Enviar", (dlg, w) -> {
                    String r = input.getText().toString().trim();
                    if (r.length() < 3) {
                        Toast.makeText(this, "Escribe una respuesta", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    db.collection("preguntas").document(id)
                            .update("respuestas", FieldValue.arrayUnion(r))
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}