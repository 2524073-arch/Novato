package com.example.novato;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventosActivity extends AppCompatActivity {

    // id, nombre, descripcion, cuando
    private final String[][] EVENTOS = {
            {"e1", "Bienvenida a primer semestre", "Convivencia con alumnos y docentes para conocer el campus.", "Primera semana del semestre"},
            {"e2", "Club de programación", "Practica Java, Android y proyectos en equipo.", "Cada semana"},
            {"e3", "Torneo deportivo", "Futbol, basquetbol y más para integrarte con otros grupos.", "Por confirmar"},
            {"e4", "Taller de hábitos de estudio", "Aprende a organizar tu tiempo y a no atrasarte.", "Por confirmar"},
            {"e5", "Feria de clubes", "Conoce todos los clubes y elige el tuyo.", "Por confirmar"}
    };

    private final List<String> interesados = new ArrayList<>();
    private LinearLayout llEventos;
    private FirebaseFirestore db;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_eventos);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        uid = user.getUid();
        db = FirebaseFirestore.getInstance();
        llEventos = findViewById(R.id.llEventos);

        db.collection("usuarios").document(uid).get()
                .addOnSuccessListener(doc -> {
                    List<String> l = (List<String>) doc.get("eventos");
                    if (l != null) interesados.addAll(l);
                    pintar();
                })
                .addOnFailureListener(e -> pintar());
    }

    private void pintar() {
        llEventos.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        int p = (int) (16 * d);

        for (String[] ev : EVENTOS) {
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

            TextView tvNombre = new TextView(this);
            tvNombre.setText(ev[1]);
            tvNombre.setTextSize(18);
            tvNombre.setTextColor(0xFF1F3864);
            tvNombre.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tvDesc = new TextView(this);
            tvDesc.setText(ev[2]);
            tvDesc.setPadding(0, (int) (6 * d), 0, (int) (6 * d));

            TextView tvCuando = new TextView(this);
            tvCuando.setText("📅 " + ev[3]);

            MaterialButton btn = new MaterialButton(this);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (int) (52 * d));
            bp.topMargin = (int) (10 * d);
            btn.setLayoutParams(bp);
            btn.setCornerRadius((int) (16 * d));
            btn.setText(interesados.contains(ev[0]) ? "✓ Me interesa" : "Me interesa");

            btn.setOnClickListener(v -> alternar(ev[0]));

            caja.addView(tvNombre);
            caja.addView(tvDesc);
            caja.addView(tvCuando);
            caja.addView(btn);
            card.addView(caja);
            llEventos.addView(card);
        }
    }

    private void alternar(String id) {
        boolean quitar = interesados.contains(id);
        Map<String, Object> datos = new HashMap<>();
        datos.put("eventos", quitar ? FieldValue.arrayRemove(id) : FieldValue.arrayUnion(id));

        db.collection("usuarios").document(uid).set(datos, SetOptions.merge())
                .addOnSuccessListener(a -> {
                    if (quitar) interesados.remove(id);
                    else interesados.add(id);
                    pintar();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "No se pudo guardar. Revisa tu internet.", Toast.LENGTH_SHORT).show());
    }
}