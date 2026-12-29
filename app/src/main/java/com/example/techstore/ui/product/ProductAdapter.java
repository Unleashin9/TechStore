package com.example.techstore.ui.product;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.techstore.R;
import com.example.techstore.model.Product;
import com.example.techstore.util.CategoryIcons;
import com.example.techstore.util.Formatters;

import java.util.ArrayList;
import java.util.List;

/** Адаптер карточек товаров для каталога и поиска. */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface Listener {
        void onProductClick(Product product);

        void onAddToCart(Product product);
    }

    private final List<Product> items = new ArrayList<>();
    private final Listener listener;

    public ProductAdapter(Listener listener) {
        this.listener = listener;
        setStateRestorationPolicy(StateRestorationPolicy.PREVENT_WHEN_EMPTY);
    }

    @SuppressLint("NotifyDataSetChanged")
    public void submit(List<Product> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Product p = items.get(position);
        h.ivIcon.setImageResource(CategoryIcons.forCategory(p.categoryName));
        h.tvName.setText(p.name);
        h.tvBrand.setText(p.brand);
        h.tvPrice.setText(Formatters.price(h.itemView.getContext(), p.price));
        boolean available = p.stock > 0;
        h.tvStock.setText(available
                ? h.itemView.getContext().getString(R.string.in_stock_format, p.stock)
                : h.itemView.getContext().getString(R.string.out_of_stock));
        h.tvStock.setTextColor(ContextCompat.getColor(h.itemView.getContext(),
                available ? R.color.stock_ok : R.color.stock_out));
        h.btnAdd.setEnabled(available);
        h.btnAdd.setAlpha(available ? 1f : 0.4f);
        h.itemView.setOnClickListener(v -> listener.onProductClick(p));
        h.btnAdd.setOnClickListener(v -> listener.onAddToCart(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvName, tvBrand, tvPrice, tvStock;
        final ImageButton btnAdd;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_icon);
            tvName = itemView.findViewById(R.id.tv_name);
            tvBrand = itemView.findViewById(R.id.tv_brand);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvStock = itemView.findViewById(R.id.tv_stock);
            btnAdd = itemView.findViewById(R.id.btn_add_cart);
        }
    }
}
