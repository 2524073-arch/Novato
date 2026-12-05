package com.example.novato;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private TextView tvBienvenida, tvRumbo, tvSugerencia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvBienvenida = findViewById(R.id.tvBienvenida);
        tvRumbo = findViewById(R.id.tvRumbo);
        tvSugerencia = findViewById(R.id.tvSugerencia);
        Button btnMisiones = findViewById(R.id.btnMisiones);
        Button btnExplora = findViewById(R.id.btnExplora);
        Button btnTips = findViewById(R.id.btnTips);
        Button btnPerfil = findViewById(R.id.btnPerfil);
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        Button btnAnimo = findViewById(R.id.btnAnimo);
        Button btnEventos = findViewById(R.id.btnEventos);
        Button btnPreguntas = findViewById(R.id.btnPreguntas);
        Button btnMentor = findViewById(R.id.btnMentor);

        btnMisiones.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MisionesActivity.class)));

        btnExplora.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ExploraActivity.class)));

        btnTips.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, TipsActivity.class)));

        btnPerfil.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PerfilActivity.class)));

        btnAnimo.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AnimoActivity.class)));

        btnEventos.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, EventosActivity.class)));

        btnPreguntas.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PreguntasActivity.class)));

        btnMentor.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MentorActivity.class)));

        btnCerrarSesion.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finishAffinity();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarDatos();
    }

    private void cargarDatos() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance().collection("usuarios")
                .document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    String nombre = doc.getString("nombre");
                    if (nombre != null) {
                        tvBienvenida.setText("Hola, " + nombre);
                    }

                    String rumbo = doc.getString("rumbo");
                    if (rumbo != null) {
                        tvRumbo.setText("🧭 Tu rumbo: " + rumbo);
                    }

                    String pref = doc.getString("preferencia");
                    String sugerencia = null;
                    if ("solo".equals(pref)) {
                        sugerencia = "💡 Para ti: empieza por las misiones y explora tu rumbo a tu ritmo.";
                    } else if ("grupos".equals(pref)) {
                        sugerencia = "💡 Para ti: saluda a 2 o 3 compañeros y armen un grupo de estudio.";
                    } else if ("eventos".equals(pref)) {
                        sugerencia = "💡 Para ti: busca eventos y clubes del campus, ¡hay mucho por conocer!";
                    }

                    if (sugerencia != null) {
                        tvSugerencia.setText(sugerencia);
                        tvSugerencia.setVisibility(View.VISIBLE);
                    } else {
                        tvSugerencia.setVisibility(View.GONE);
                    }
                });
    }
}