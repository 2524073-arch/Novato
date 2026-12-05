package com.example.novato;

import java.util.ArrayList;
import java.util.List;

public class Tip {
    public String id;
    public String texto;
    public String autor;
    public long fecha;
    public List<String> votantes = new ArrayList<>();

    public int votos() {
        return votantes.size();
    }
}