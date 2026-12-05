package com.example.novato;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnimoActivity extends AppCompatActivity {

    private TextView tvEstado, tvAviso, tvHistorial;
    private CollectionReference animoRef;
    private String semanaActual;
    private final String[] EMOJIS = {"😞", "😕", "😐", "🙂", "😄"};
    private final String[] NOMBRES = {"Muy mal", "Mal", "Regular", "Bien", "Muy bien"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animo);

        tvEstado = findViewById(R.id.tvEstado);
        tvAviso = findViewById(R.id.tvAviso);
        tvHistorial = findViewById(R.id.tvHistorial);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        animoRef = FirebaseFirestore.getInstance()
                .collection("usuarios").document(user.getUid()).collection("animo");

        Calendar c = Calendar.getInstance();
        semanaActual = String.format(Locale.US, "%d-W%02d",
                c.get(Calendar.YEAR), c.get(Calendar.WEEK_OF_YEAR));

        int[] ids = {R.id.btnA1, R.id.btnA2, R.id.btnA3, R.id.btnA4, R.id.btnA5};
        for (int i = 0; i < ids.length; i++) {
            final int valor = i + 1;
            Button b = findViewById(ids[i]);
            b.setText(EMOJIS[i]);
            b.setOnClickListener(v -> guardarAnimo(valor));
        }

        cargarHistorial();
    }

    private void guardarAnimo(int valor) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("valor", valor);
        datos.put("fecha", System.currentTimeMillis());
        datos.put("semana", semanaActual);

        animoRef.document(semanaActual).set(datos)
                .addOnSuccessListener(a -> {
                    Toast.makeText(this, "¡Gracias por contarnos!", Toast.LENGTH_SHORT).show();
                    cargarHistorial();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "No se pudo guardar. Revisa tu internet.", Toast.LENGTH_SHORT).show());
    }

    private void cargarHistorial() {
        animoRef.get().addOnSuccessListener(query -> {
            List<String> semanas = new ArrayList<>();
            Map<String, Long> valores = new HashMap<>();
            for (DocumentSnapshot d : query.getDocuments()) {
                Long v = d.getLong("valor");
                if (v != null) {
                    semanas.add(d.getId());
                    valores.put(d.getId(), v);
                }
            }
            Collections.sort(semanas, Collections.reverseOrder());

            if (valores.containsKey(semanaActual)) {
                int v = valores.get(semanaActual).intValue();
                tvEstado.setText("Esta semana te sientes: " + EMOJIS[v - 1] + " " + NOMBRES[v - 1]);
                if (v <= 2) {
                    tvAviso.setVisibility(View.VISIBLE);
                } else {
                    tvAviso.setVisibility(View.GONE);
                }
            } else {
                tvEstado.setText("Aún no registras tu ánimo de esta semana.");
                tvAviso.setVisibility(View.GONE);
            }

            if (semanas.isEmpty()) {
                tvHistorial.setText("Todavía no hay historial.");
            } else {
                StringBuilder sb = new StringBuilder();
                int limite = Math.min(semanas.size(), 6);
                for (int i = 0; i < limite; i++) {
                    String s = semanas.get(i);
                    int v = valores.get(s).intValue();
                    sb.append("Semana ").append(s.substring(s.indexOf('W') + 1))
                            .append(":  ").append(EMOJIS[v - 1]).append(" ").append(NOMBRES[v - 1]).append("\n");
                }
                tvHistorial.setText(sb.toString().trim());
            }
        });
    }
}