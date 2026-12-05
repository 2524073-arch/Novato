package com.example.novato;

import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import java.util.HashMap;
import java.util.Map;

public class PerfilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        TextView tvNombre = findViewById(R.id.tvNombrePerfil);
        TextView tvCorreo = findViewById(R.id.tvCorreoPerfil);
        TextView tvRumbo = findViewById(R.id.tvRumboPerfil);
        RadioGroup rg = findViewById(R.id.rgPreferencia);
        Button btnGuardar = findViewById(R.id.btnGuardarPerfil);

        DocumentReference ref = FirebaseFirestore.getInstance()
                .collection("usuarios").document(user.getUid());

        tvCorreo.setText(user.getEmail());

        ref.get().addOnSuccessListener(doc -> {
            String nombre = doc.getString("nombre");
            if (nombre != null) tvNombre.setText(nombre);

            String rumbo = doc.getString("rumbo");
            if (rumbo != null) tvRumbo.setText("🧭 Rumbo: " + rumbo);

            String pref = doc.getString("preferencia");
            if ("solo".equals(pref)) rg.check(R.id.rbSolo);
            else if ("grupos".equals(pref)) rg.check(R.id.rbGrupos);
            else if ("eventos".equals(pref)) rg.check(R.id.rbEventos);
        });

        btnGuardar.setOnClickListener(v -> {
            int id = rg.getCheckedRadioButtonId();
            if (id == -1) {
                Toast.makeText(this, "Elige una opción", Toast.LENGTH_SHORT).show();
                return;
            }
            String pref = id == R.id.rbSolo ? "solo"
                    : id == R.id.rbGrupos ? "grupos" : "eventos";

            Map<String, Object> datos = new HashMap<>();
            datos.put("preferencia", pref);
            ref.set(datos, SetOptions.merge())
                    .addOnSuccessListener(a -> {
                        Toast.makeText(this, "¡Preferencia guardada! ✅", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });
    }
}