package com.example.novato;

import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MentorActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String uid;
    private String miNombre = "Alumno";
    private String actual = null;
    private List<DocumentSnapshot> mentores = new ArrayList<>();

    private TextView tvActual;
    private LinearLayout llMentores;
    private MaterialButton btnSerMentor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mentor);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        uid = user.getUid();
        db = FirebaseFirestore.getInstance();
        tvActual = findViewById(R.id.tvActual);
        llMentores = findViewById(R.id.llMentor);
        btnSerMentor = findViewById(R.id.btnSerMentor);

        btnSerMentor.setOnClickListener(v -> dialogoMentor());

        db.collection("usuarios").document(uid).get()
                .addOnSuccessListener(doc -> {
                    String n = doc.getString("nombre");
                    if (n != null) miNombre = n;
                    actual = doc.getString("mentores");
                    pintar();
                });

        db.collection("mentores").addSnapshotListener(this, (snap, err) -> {
            if (snap == null) return;
            mentores = snap.getDocuments();
            pintar();
        });
    }

    private void pintar() {
        llMentores.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        int p = (int) (16 * d);

        boolean soyMentor = false;
        String texto = "Aún no tienes mentor. Elige a alguien de la lista.";
        int disponibles = 0;

        for (DocumentSnapshot doc : mentores) {
            if (doc.getId().equals(uid)) soyMentor = true;
            if (doc.getId().equals(actual)) {
                texto = "Tu mentor es " + doc.getString("nombre")
                        + ".\n\n\"" + doc.getString("mensaje") + "\"";
            }
        }
        btnSerMentor.setText(soyMentor ? "Editar mi perfil de mentor" : "Quiero ser mentor");
        tvActual.setText(texto);

        for (DocumentSnapshot doc : mentores) {
            if (doc.getId().equals(uid)) continue; // no te eliges a ti mismo
            disponibles++;
            final String id = doc.getId();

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
            tvNombre.setText(doc.getString("nombre"));
            tvNombre.setTextSize(18);
            tvNombre.setTextColor(0xFF1F3864);
            tvNombre.setTypeface(null, Typeface.BOLD);

            TextView tvSem = new TextView(this);
            tvSem.setText(doc.getString("semestre"));
            tvSem.setTextColor(0xFFE67E22);

            TextView tvMsg = new TextView(this);
            tvMsg.setText(doc.getString("mensaje"));
            tvMsg.setPadding(0, (int) (6 * d), 0, 0);

            boolean esActual = id.equals(actual);
            MaterialButton btn = new MaterialButton(this);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (int) (48 * d));
            bp.topMargin = (int) (10 * d);
            btn.setLayoutParams(bp);
            btn.setCornerRadius((int) (16 * d));
            btn.setText(esActual ? "✓ Es tu mentor" : "Elegir");
            btn.setEnabled(!esActual);
            btn.setOnClickListener(v -> elegir(id));

            caja.addView(tvNombre);
            caja.addView(tvSem);
            caja.addView(tvMsg);
            caja.addView(btn);
            card.addView(caja);
            llMentores.addView(card);
        }

        if (disponibles == 0) {
            TextView vacio = new TextView(this);
            vacio.setText("Aún no hay mentores. ¡Sé el primero en registrarte!");
            vacio.setPadding(p, p, p, p);
            llMentores.addView(vacio);
        }
    }

    private void dialogoMentor() {
        float d = getResources().getDisplayMetrics().density;
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * d);
        form.setPadding(pad, pad, pad, 0);

        EditText etSem = new EditText(this);
        etSem.setHint("Semestre y carrera (ej. 6.º · Sistemas)");
        EditText etMsg = new EditText(this);
        etMsg.setHint("¿En qué puedes ayudar?");
        form.addView(etSem);
        form.addView(etMsg);

        new AlertDialog.Builder(this)
                .setTitle("Registrarme como mentor")
                .setView(form)
                .setPositiveButton("Guardar", (dlg, w) -> {
                    String sem = etSem.getText().toString().trim();
                    String msg = etMsg.getText().toString().trim();
                    if (sem.isEmpty() || msg.length() < 10) {
                        Toast.makeText(this, "Completa los dos campos", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Map<String, Object> datos = new HashMap<>();
                    datos.put("nombre", miNombre);
                    datos.put("semestre", sem);
                    datos.put("mensaje", msg);
                    datos.put("uid", uid);
                    db.collection("mentores").document(uid).set(datos)
                            .addOnSuccessListener(a ->
                                    Toast.makeText(this, "¡Ya eres mentor!", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void elegir(String id) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("mentor", id);
        db.collection("usuarios").document(uid).set(datos, SetOptions.merge())
                .addOnSuccessListener(a -> {
                    actual = id;
                    pintar();
                    Toast.makeText(this, "¡Listo! Ya tienes mentor", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "No se pudo guardar. Revisa tu internet.", Toast.LENGTH_SHORT).show());
    }
}