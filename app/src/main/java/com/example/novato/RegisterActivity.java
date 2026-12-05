package com.example.novato;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        EditText etNombre = findViewById(R.id.etNombre);
        EditText etCorreo = findViewById(R.id.etCorreo);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnRegistrar = findViewById(R.id.btnRegistrar);

        btnRegistrar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String correo = etCorreo.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Llena todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!contrasenaSegura(password)) {
                Toast.makeText(this,
                        "Contraseña débil: mínimo 8 caracteres, con mayúscula, minúscula y número",
                        Toast.LENGTH_LONG).show();
                return;
            }

            auth.createUserWithEmailAndPassword(correo, password)
                    .addOnSuccessListener(result -> {
                        String uid = result.getUser().getUid();
                        Map<String, Object> datos = new HashMap<>();
                        datos.put("nombre", nombre);
                        datos.put("correo", correo);
                        db.collection("usuarios").document(uid).set(datos)
                                .addOnSuccessListener(a -> {
                                    startActivity(new Intent(this, MainActivity.class));
                                    finishAffinity();
                                })
                                .addOnFailureListener(e -> Toast.makeText(this,
                                        "Error al guardar: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show());
                    })
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });
    }

    private boolean contrasenaSegura(String p) {
        return p.length() >= 8
                && p.matches(".*[A-Z].*")
                && p.matches(".*[a-z].*")
                && p.matches(".*[0-9].*");
    }
}