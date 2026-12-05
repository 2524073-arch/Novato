package com.example.novato;

import android.graphics.Paint;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MisionesActivity extends AppCompatActivity {

    private final String[] EMOJIS = {"📸", "📚", "🗓️", "👋", "🙋", "🧑‍🏫", "📱", "🎯"};
    private final String[] MISIONES = {
            "Ubica tu salón y toma una foto del edificio",
            "Encuentra la biblioteca y los servicios escolares",
            "Revisa tu horario y guárdalo en tu celular",
            "Saluda a un compañero de tu salón",
            "Haz una pregunta en clase",
            "Averigua el nombre de tu tutor o coordinador",
            "Revisa la app oficial de la escuela",
            "Escribe una meta personal para este semestre"
    };
    private final int[] XP = {10, 10, 10, 15, 20, 10, 10, 15};
    private static final int XP_TOTAL = 100;

    private final List<String> completadas = new ArrayList<>();
    private LinearLayout contenedor;
    private TextView tvRango, tvXp, tvSiguiente;
    private LinearProgressIndicator barra;
    private DocumentReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_misiones);

        contenedor = findViewById(R.id.contenedor);
        tvRango = findViewById(R.id.tvRango);
        tvXp = findViewById(R.id.tvXp);
        tvSiguiente = findViewById(R.id.tvSiguiente);
        barra = findViewById(R.id.barraProgreso);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        ref = FirebaseFirestore.getInstance().collection("usuarios").document(user.getUid());

        ref.get().addOnSuccessListener(doc -> {
            List<String> guardadas = (List<String>) doc.get("misiones");
            if (guardadas != null) completadas.addAll(guardadas);
            dibujarMisiones();
        }).addOnFailureListener(e -> dibujarMisiones());
    }

    private void dibujarMisiones() {
        for (int i = 0; i < MISIONES.length; i++) {
            final int indice = i;
            final String id = "m" + i;

            CheckBox cb = new CheckBox(this);
            cb.setText(EMOJIS[i] + "  " + MISIONES[i] + "   (+" + XP[i] + " XP)");
            cb.setTextSize(16);
            cb.setPadding(16, 28, 16, 28);
            cb.setChecked(completadas.contains(id));
            tachar(cb, cb.isChecked());

            cb.setOnCheckedChangeListener((boton, marcada) -> {
                if (marcada) {
                    if (!completadas.contains(id)) completadas.add(id);
                    Toast.makeText(this, "+" + XP[indice] + " XP ⚡ ¡Bien hecho!",
                            Toast.LENGTH_SHORT).show();
                    boton.animate().scaleX(1.06f).scaleY(1.06f).setDuration(120)
                            .withEndAction(() ->
                                    boton.animate().scaleX(1f).scaleY(1f).setDuration(120));
                } else {
                    completadas.remove(id);
                }
                tachar(cb, marcada);
                guardar(id, marcada);
                actualizar();

                if (marcada && calcularXp() == XP_TOTAL) {
                    new AlertDialog.Builder(this)
                            .setTitle("🏆 ¡Misión cumplida!")
                            .setMessage("Completaste todas las misiones y ahora eres Leyenda CESBA. "
                                    + "¡Ya eres parte de la escuela!")
                            .setPositiveButton("¡Vamos!", null)
                            .show();
                }
            });
            contenedor.addView(cb);
        }
        actualizar();
    }

    private void tachar(CheckBox cb, boolean tachado) {
        if (tachado) {
            cb.setPaintFlags(cb.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            cb.setAlpha(0.6f);
        } else {
            cb.setPaintFlags(cb.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            cb.setAlpha(1f);
        }
    }

    private void guardar(String id, boolean marcada) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("misiones", marcada ? FieldValue.arrayUnion(id) : FieldValue.arrayRemove(id));
        ref.set(datos, SetOptions.merge());
    }

    private int calcularXp() {
        int total = 0;
        for (int i = 0; i < XP.length; i++) {
            if (completadas.contains("m" + i)) total += XP[i];
        }
        return total;
    }

    private void actualizar() {
        int xp = calcularXp();
        tvXp.setText(xp + " XP  •  " + completadas.size() + " de " + MISIONES.length + " misiones");
        barra.setProgress(xp);

        if (xp < 30) {
            tvRango.setText("🐣 Novato");
            tvSiguiente.setText("Te faltan " + (30 - xp) + " XP para ser 🧭 Explorador");
        } else if (xp < 60) {
            tvRango.setText("🧭 Explorador");
            tvSiguiente.setText("Te faltan " + (60 - xp) + " XP para ser 🚀 Integrado");
        } else if (xp < XP_TOTAL) {
            tvRango.setText("🚀 Integrado");
            tvSiguiente.setText("Te faltan " + (XP_TOTAL - xp) + " XP para ser 🏆 Leyenda CESBA");
        } else {
            tvRango.setText("🏆 Leyenda CESBA");
            tvSiguiente.setText("¡Rango máximo alcanzado!");
        }
    }
}