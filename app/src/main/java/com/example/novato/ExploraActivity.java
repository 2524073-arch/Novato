package com.example.novato;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class ExploraActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explora);

        Button btnTest = findViewById(R.id.btnTest);
        btnTest.setOnClickListener(v ->
                startActivity(new Intent(ExploraActivity.this, TestRumboActivity.class)));
    }
}