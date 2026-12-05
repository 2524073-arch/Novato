package com.example.novato;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class TipsAdapter extends RecyclerView.Adapter<TipsAdapter.VH> {

    public interface OnVotar {
        void votar(Tip tip);
    }

    private final List<Tip> tips;
    private final String miUid;
    private final OnVotar listener;

    public TipsAdapter(List<Tip> tips, String miUid, OnVotar listener) {
        this.tips = tips;
        this.miUid = miUid;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tip, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Tip t = tips.get(position);
        h.tvTexto.setText("“" + t.texto + "”");
        h.tvAutor.setText("— " + t.autor);
        boolean yaVoto = t.votantes.contains(miUid);
        h.btnVotar.setText((yaVoto ? "💙 " : "🤍 ") + t.votos());
        h.btnVotar.setOnClickListener(v -> listener.votar(t));
    }

    @Override
    public int getItemCount() {
        return tips.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTexto, tvAutor;
        MaterialButton btnVotar;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTexto = itemView.findViewById(R.id.tvTexto);
            tvAutor = itemView.findViewById(R.id.tvAutor);
            btnVotar = itemView.findViewById(R.id.btnVotar);
        }
    }
}