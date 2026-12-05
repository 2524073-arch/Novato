package com.example.novato;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class TestRumboActivity extends AppCompatActivity {

    // Ramas: 0 Ciberseguridad, 1 Bases de datos, 2 Desarrollo móvil, 3 Redes, 4 IA
    private final String[] NOMBRES = {
            "🛡️ Ciberseguridad", "🗄️ Bases de datos", "📱 Desarrollo móvil",
            "🌐 Redes", "🤖 Inteligencia artificial"};

    private final String[] DESCRIPCIONES = {
            "Te gusta proteger y encontrar puntos débiles. Un profesional en ciberseguridad cuida sistemas y datos de ataques.",
            "Te gusta el orden y la información. Un especialista en bases de datos organiza y consulta los datos de una empresa.",
            "Te gusta crear cosas que la gente usa todos los días. Un desarrollador móvil construye apps para celulares.",
            "Te gusta entender cómo se conecta todo. Un especialista en redes administra internet, servidores e infraestructura.",
            "Te gusta encontrar patrones y que las máquinas aprendan. Un perfil de IA trabaja con datos y modelos inteligentes."};

    private final String[] RETOS = {
            "🎯 Mini reto: crea una contraseña segura de 12 caracteres y revisa en cuántos sitios reutilizas la misma.",
            "🎯 Mini reto: dibuja en papel las tablas que necesitaría una tienda (productos, clientes, ventas).",
            "🎯 Mini reto: ya estás en esto. Agrega una pantalla nueva a Novato+ y muéstrasela a un compañero.",
            "🎯 Mini reto: averigua la dirección IP de tu celular y el nombre de tu red Wi-Fi.",
            "🎯 Mini reto: pídele a un asistente de IA que te explique un tema de tu clase como si tuvieras 10 años."};

    private final String[] PREGUNTAS = {
            "Un fin de semana libre, ¿qué te late más hacer?",
            "¿Qué te daría más orgullo?",
            "En un proyecto en equipo, tú serías quien…",
            "¿Qué video verías completo?",
            "¿Qué materia te emocionaría más?",
            "¿Qué problema te gustaría resolver?",
            "Te dan un reto difícil. ¿Cómo lo atacas?",
            "¿Dónde te imaginas trabajando?"};

    private final String[][] OPCIONES = {
            {"Intentar “hackear” mi propio Wi-Fi para ver qué tan seguro es",
                    "Organizar mis datos y listas en hojas de cálculo",
                    "Armar una app o un juego sencillo",
                    "Averiguar cómo funciona mi internet y mi router"},
            {"Detener un ataque a un sistema",
                    "Que mis amigos usen una app que yo hice",
                    "Que una computadora aprenda a reconocer fotos",
                    "Dejar toda la información de una empresa perfectamente ordenada"},
            {"Cuida que nada falle ni se filtre",
                    "Diseña cómo se ve y se usa la app",
                    "Conecta todo para que funcione en red",
                    "Analiza los datos para sacar conclusiones"},
            {"Cómo roban cuentas y cómo evitarlo",
                    "Cómo funcionan los servidores de internet",
                    "Cómo una IA genera imágenes o textos",
                    "Cómo se hace una app desde cero"},
            {"Criptografía y seguridad",
                    "SQL y bases de datos",
                    "Programación móvil",
                    "Redes y servidores"},
            {"Que las empresas encuentren su información al instante",
                    "Predecir cosas con datos, como clima o ventas",
                    "Que todos tengan internet estable",
                    "Hacer una app que ayude a estudiantes"},
            {"Busco el punto débil y lo pruebo",
                    "Busco patrones en los datos",
                    "Armo un prototipo rápido y lo mejoro",
                    "Reviso paso a paso cada conexión"},
            {"En un banco, protegiendo información",
                    "Administrando la base de datos de una gran empresa",
                    "En un centro de telecomunicaciones",
                    "En un laboratorio o startup de IA"}};

    private final int[][] RAMAS = {
            {0, 1, 2, 3},
            {0, 2, 4, 1},
            {0, 2, 3, 4},
            {0, 3, 4, 2},
            {0, 1, 2, 3},
            {1, 4, 3, 2},
            {0, 4, 2, 3},
            {0, 1, 3, 4}};

    private final int[] puntos = new int[5];
    private int actual = 0;

    private TextView tvPaso, tvPregunta, tvRumbo, tvDescripcion, tvReto, tvDetalle;
    private LinearProgressIndicator barra;
    private LinearLayout opciones, resultado;
    private View cardPregunta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_rumbo);

        tvPaso = findViewById(R.id.tvPaso);
        tvPregunta = findViewById(R.id.tvPregunta);
        tvRumbo = findViewById(R.id.tvRumbo);
        tvDescripcion = findViewById(R.id.tvDescripcion);
        tvReto = findViewById(R.id.tvReto);
        tvDetalle = findViewById(R.id.tvDetalle);
        barra = findViewById(R.id.barra);
        opciones = findViewById(R.id.opciones);
        resultado = findViewById(R.id.resultado);
        cardPregunta = findViewById(R.id.cardPregunta);

        findViewById(R.id.btnRepetir).setOnClickListener(v -> {
            Arrays.fill(puntos, 0);
            actual = 0;
            resultado.setVisibility(View.GONE);
            cardPregunta.setVisibility(View.VISIBLE);
            tvPaso.setVisibility(View.VISIBLE);
            barra.setVisibility(View.VISIBLE);
            mostrarPregunta();
        });

        mostrarPregunta();
    }

    private void mostrarPregunta() {
        tvPaso.setText("Pregunta " + (actual + 1) + " de " + PREGUNTAS.length);
        barra.setProgress(actual);
        tvPregunta.setText(PREGUNTAS[actual]);
        opciones.removeAllViews();

        for (int j = 0; j < OPCIONES[actual].length; j++) {
            final int rama = RAMAS[actual][j];
            MaterialButton b = new MaterialButton(this, null,
                    com.google.android.material.R.attr.materialButtonOutlinedStyle);
            b.setText(OPCIONES[actual][j]);
            b.setAllCaps(false);
            b.setTextSize(15);
            b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            b.setCornerRadius(32);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = 20;
            b.setLayoutParams(lp);

            b.setOnClickListener(v -> {
                puntos[rama]++;
                actual++;
                if (actual < PREGUNTAS.length) {
                    mostrarPregunta();
                } else {
                    mostrarResultado();
                }
            });
            opciones.addView(b);
        }
    }

    private void mostrarResultado() {
        Integer[] orden = {0, 1, 2, 3, 4};
        Arrays.sort(orden, (a, b) -> puntos[b] - puntos[a]);
        int mejor = orden[0];

        cardPregunta.setVisibility(View.GONE);
        tvPaso.setVisibility(View.GONE);
        barra.setVisibility(View.GONE);
        resultado.setVisibility(View.VISIBLE);

        tvRumbo.setText(NOMBRES[mejor]);
        tvDescripcion.setText(DESCRIPCIONES[mejor]);
        tvReto.setText(RETOS[mejor]);

        StringBuilder sb = new StringBuilder("Así quedaron tus intereses:\n");
        for (int i : orden) {
            sb.append("\n").append(NOMBRES[i]).append(":  ")
                    .append(puntos[i] * 100 / PREGUNTAS.length).append("%");
        }
        tvDetalle.setText(sb.toString());

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            Map<String, Object> datos = new HashMap<>();
            datos.put("rumbo", NOMBRES[mejor]);
            FirebaseFirestore.getInstance().collection("usuarios")
                    .document(user.getUid()).set(datos, SetOptions.merge());
        }
    }
}