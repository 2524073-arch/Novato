package com.example.novato;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TipsActivity extends AppCompatActivity {

    private final List<Tip> lista = new ArrayList<>();
    private TipsAdapter adapter;
    private FirebaseFirestore db;
    private String uid;
    private String nombre = "Alumno";
    private TextView tvVacio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tips);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        uid = user.getUid();
        db = FirebaseFirestore.getInstance();

        EditText etTip = findViewById(R.id.etTip);
        Button btnPublicar = findViewById(R.id.btnPublicar);
        tvVacio = findViewById(R.id.tvVacio);
        RecyclerView rv = findViewById(R.id.rvTips);

        adapter = new TipsAdapter(lista, uid, this::votar);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        db.collection("usuarios").document(uid).get().addOnSuccessListener(doc -> {
            String n = doc.getString("nombre");
            if (n != null) nombre = n;
        });

        btnPublicar.setOnClickListener(v -> {
            String texto = etTip.getText().toString().trim();
            if (texto.length() < 10) {
                Toast.makeText(this, "Escribe un tip un poco más largo", Toast.LENGTH_SHORT).show();
                return;
            }
            Map<String, Object> datos = new HashMap<>();
            datos.put("texto", texto);
            datos.put("autor", nombre);
            datos.put("uid", uid);
            datos.put("fecha", System.currentTimeMillis());
            datos.put("votantes", new ArrayList<String>());

            db.collection("tips").add(datos)
                    .addOnSuccessListener(r -> {
                        etTip.setText("");
                        Toast.makeText(this, "¡Tip publicado! 💡", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });

        db.collection("tips").addSnapshotListener(this, (snap, e) -> {
            if (snap == null) return;
            lista.clear();
            for (DocumentSnapshot d : snap.getDocuments()) {
                Tip t = new Tip();
                t.id = d.getId();
                t.texto = d.getString("texto");
                t.autor = d.getString("autor");
                Long f = d.getLong("fecha");
                t.fecha = f == null ? 0 : f;
                List<String> v = (List<String>) d.get("votantes");
                if (v != null) t.votantes.addAll(v);
                lista.add(t);
            }
            Collections.sort(lista, (a, b) -> {
                int c = b.votos() - a.votos();
                return c != 0 ? c : Long.compare(b.fecha, a.fecha);
            });
            adapter.notifyDataSetChanged();
            tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void votar(Tip tip) {
        Object operacion = tip.votantes.contains(uid)
                ? FieldValue.arrayRemove(uid)
                : FieldValue.arrayUnion(uid);
        db.collection("tips").document(tip.id).update("votantes", operacion);
    }
}