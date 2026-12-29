package br.fatecgru.ecoscan.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import br.fatecgru.ecoscan.R;
import br.fatecgru.ecoscan.model.Produto;

public class ProdutoAdapter extends RecyclerView.Adapter<ProdutoAdapter.ProdutoViewHolder> {

    private List<Produto> produtos;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Produto produto);
    }

    public ProdutoAdapter(List<Produto> produtos, OnItemClickListener listener) {
        this.produtos = produtos;
        this.listener = listener;
    }

    public void setProdutos(List<Produto> produtos) {
        this.produtos = produtos;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProdutoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_produto, parent, false);
        return new ProdutoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProdutoViewHolder holder, int position) {
        Produto produto = produtos.get(position);
        holder.bind(produto, listener);
    }

    @Override
    public int getItemCount() {
        return produtos.size();
    }

    private int getCorDaNota(String nota) {
        if (nota == null) return Color.parseColor("#9E9E9E"); 
        
        switch (nota.toUpperCase()) {
            case "A":
            case "B":
                return Color.parseColor("#4CAF50"); 
            case "C":
                return Color.parseColor("#FFC107"); 
            case "D":
                return Color.parseColor("#FF9800"); 
            case "E":
                return Color.parseColor("#F44336"); 
            default:
                return Color.parseColor("#9E9E9E"); 
        }
    }

    class ProdutoViewHolder extends RecyclerView.ViewHolder {

        TextView txtNomeProduto;
        TextView txtMarcaProduto;
        TextView badgeSaude;
        TextView badgeAmbiental;

        public ProdutoViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNomeProduto = itemView.findViewById(R.id.txtNomeProduto);
            txtMarcaProduto = itemView.findViewById(R.id.txtMarcaProduto);
            badgeSaude = itemView.findViewById(R.id.badgeSaude);
            badgeAmbiental = itemView.findViewById(R.id.badgeAmbiental);
        }

        public void bind(final Produto produto, final OnItemClickListener listener) {
            txtNomeProduto.setText(produto.getNome());
            txtMarcaProduto.setText(produto.getMarca() + " | " + produto.getCategoria());
            
            badgeSaude.setText("Saúde: " + produto.getNotaSaude());
            badgeAmbiental.setText("Ambiental: " + produto.getNotaAmbiental());

            GradientDrawable bgSaude = (GradientDrawable) badgeSaude.getBackground().mutate();
            bgSaude.setColor(getCorDaNota(produto.getNotaSaude()));

            GradientDrawable bgAmbiente = (GradientDrawable) badgeAmbiental.getBackground().mutate();
            bgAmbiente.setColor(getCorDaNota(produto.getNotaAmbiental()));

            itemView.setOnClickListener(v -> listener.onItemClick(produto));
        }
    }
}
