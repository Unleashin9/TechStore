package com.example.techstore.ui.main;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.techstore.R;
import com.example.techstore.model.CartItem;
import com.example.techstore.util.CategoryIcons;
import com.example.techstore.util.Formatters;

import java.util.ArrayList;
import java.util.List;

/** Адаптер корзины: изменение количества и удаление позиции. */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface Listener {
        void onQuantityChange(CartItem item, int newQuantity);

        void onRemove(CartItem item);

        void onItemClick(CartItem item);
    }

    private final List<CartItem> items = new ArrayList<>();
    private final Listener listener;

    public CartAdapter(Listener listener) {
        this.listener = listener;
        setStateRestorationPolicy(StateRestorationPolicy.PREVENT_WHEN_EMPTY);
    }

    @android.annotation.SuppressLint("NotifyDataSetChanged")
    public void submit(List<CartItem> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void remove(CartItem item) {
        int position = items.indexOf(item);
        if (position < 0) return;
        items.remove(position);
        notifyItemRemoved(position);
    }

    public void updateQuantity(CartItem item, int quantity) {
        int pos = items.indexOf(item);
        if (pos >= 0) {
            item.quantity = quantity;
            notifyItemChanged(pos);
        }
    }

    public double getTotal() {
        double total = 0;
        for (CartItem i : items) total += i.getSum();
        return total;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        CartItem item = items.get(position);
        Context ctx = h.itemView.getContext();
        h.ivIcon.setImageResource(CategoryIcons.forCategory(item.categoryName));
        h.tvName.setText(item.productName);
        if (item.quantity > item.stock) {
            h.tvPrice.setText(ctx.getString(R.string.cart_stock_format, item.stock));
        } else {
            h.tvPrice.setText(ctx.getString(R.string.price_per_item_format, Formatters.price(ctx, item.price)));
        }
        h.tvQuantity.setText(String.valueOf(item.quantity));
        h.tvSum.setText(Formatters.price(ctx, item.getSum()));
        setButtonEnabled(h.btnMinus, item.quantity > 1);
        setButtonEnabled(h.btnPlus, item.quantity < item.stock);
        h.btnMinus.setOnClickListener(v -> listener.onQuantityChange(item, item.quantity - 1));
        h.btnPlus.setOnClickListener(v -> listener.onQuantityChange(item, item.quantity + 1));
        h.btnRemove.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onRemove(item);
        });
        h.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    private static void setButtonEnabled(View button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.35f);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvName, tvPrice, tvQuantity, tvSum;
        final ImageButton btnMinus, btnPlus, btnRemove;

        ViewHolder(@NonNull View v) {
            super(v);
            ivIcon = v.findViewById(R.id.iv_icon);
            tvName = v.findViewById(R.id.tv_name);
            tvPrice = v.findViewById(R.id.tv_price);
            tvQuantity = v.findViewById(R.id.tv_quantity);
            tvSum = v.findViewById(R.id.tv_sum);
            btnMinus = v.findViewById(R.id.btn_minus);
            btnPlus = v.findViewById(R.id.btn_plus);
            btnRemove = v.findViewById(R.id.btn_remove);
        }
    }
}
