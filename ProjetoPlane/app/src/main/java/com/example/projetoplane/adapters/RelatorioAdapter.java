package com.example.projetoplane.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetoplane.R;
import com.example.projetoplane.entities.Relatorio;

import java.util.List;

public class RelatorioAdapter extends RecyclerView.Adapter<RelatorioAdapter.ViewHolder> {

    private Context context;
    private List<Relatorio> listaRelatorios;
    private OnItemActionListener listener;

    // 🔹 Interface para lidar com eventos de clique
    public interface OnItemActionListener {
        void onEditarClick(Relatorio relatorio);
        void onDeletarClick(Relatorio relatorio);
    }

    public RelatorioAdapter(Context context, List<Relatorio> listaRelatorios, OnItemActionListener listener) {
        this.context = context;
        this.listaRelatorios = listaRelatorios;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_relatorio, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Relatorio relatorio = listaRelatorios.get(position);

        holder.textNome.setText(relatorio.getNomeOportunidade());
        holder.textLucro.setText("Lucro: R$ " + relatorio.getLucro());
        holder.textEnvolvidos.setText("Envolvidos: " + relatorio.getEnvolvidos());
        holder.textObservacoes.setText("Obs: " + relatorio.getObservacoes());

        holder.btnEditar.setOnClickListener(v -> listener.onEditarClick(relatorio));
        holder.btnDeletar.setOnClickListener(v -> listener.onDeletarClick(relatorio));
    }

    @Override
    public int getItemCount() {
        return listaRelatorios.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textNome, textLucro, textEnvolvidos, textObservacoes;
        Button btnEditar, btnDeletar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textNome = itemView.findViewById(R.id.text_nome_oportunidade);
            textLucro = itemView.findViewById(R.id.text_lucro);
            textEnvolvidos = itemView.findViewById(R.id.text_envolvidos);
            textObservacoes = itemView.findViewById(R.id.text_observacoes);
            btnEditar = itemView.findViewById(R.id.btn_editar);
            btnDeletar = itemView.findViewById(R.id.btn_deletar);
        }
    }
}
