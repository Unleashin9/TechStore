package com.example.techstore.ui.main;

import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.techstore.R;
import com.example.techstore.data.StoreRepository;
import com.example.techstore.model.Product;
import com.example.techstore.util.SessionManager;

/** Общее действие «добавить 1 шт. в корзину» для каталога и поиска. */
final class CartActions {

    private CartActions() { }

    static void addOne(Fragment fragment, Product product) {
        long userId = new SessionManager(fragment.requireContext()).getUserId();
        StoreRepository.getInstance(fragment.requireContext()).addToCart(userId, product.id, 1, ok -> {
            if (!fragment.isAdded()) return;
            if (Boolean.TRUE.equals(ok)) {
                Toast.makeText(fragment.requireContext(),
                        fragment.getString(R.string.added_to_cart_format, product.name, 1),
                        Toast.LENGTH_SHORT).show();
                if (fragment.getActivity() instanceof MainActivity) {
                    ((MainActivity) fragment.getActivity()).refreshCartBadge();
                }
            } else {
                Toast.makeText(fragment.requireContext(),
                        fragment.getString(R.string.error_stock_limit, product.stock),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
