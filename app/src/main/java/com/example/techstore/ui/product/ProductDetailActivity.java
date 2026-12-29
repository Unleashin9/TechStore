package com.example.techstore.ui.product;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.example.techstore.R;
import com.example.techstore.data.StoreRepository;
import com.example.techstore.model.Product;
import com.example.techstore.ui.common.BaseActivity;
import com.example.techstore.util.CategoryIcons;
import com.example.techstore.util.Formatters;
import com.example.techstore.util.SessionManager;

/** Экран деталей товара: описание, выбор количества, добавление в корзину; для администратора — правка/удаление. */
public class ProductDetailActivity extends BaseActivity {

    public static final String EXTRA_PRODUCT_ID = "product_id";
    private static final String STATE_QUANTITY = "quantity";

    private long productId;
    private Product product;
    private int quantity = 1;

    private ImageView ivImage;
    private TextView tvName, tvBrand, tvCategory, tvPrice, tvStock, tvDescription, tvQuantity;
    private ImageButton btnMinus, btnPlus;
    private Button btnAddToCart;
    private View adminPanel;
    private StoreRepository repo;
    private SessionManager session;

    public static Intent newIntent(Context context, long productId) {
        return new Intent(context, ProductDetailActivity.class).putExtra(EXTRA_PRODUCT_ID, productId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);
        setupActionBar(R.string.title_product);

        repo = StoreRepository.getInstance(this);
        session = new SessionManager(this);
        productId = getIntent().getLongExtra(EXTRA_PRODUCT_ID, 0);
        if (savedInstanceState != null) {
            quantity = savedInstanceState.getInt(STATE_QUANTITY, 1);
        }

        ivImage = findViewById(R.id.iv_image);
        tvName = findViewById(R.id.tv_name);
        tvBrand = findViewById(R.id.tv_brand);
        tvCategory = findViewById(R.id.tv_category);
        tvPrice = findViewById(R.id.tv_price);
        tvStock = findViewById(R.id.tv_stock);
        tvDescription = findViewById(R.id.tv_description);
        tvQuantity = findViewById(R.id.tv_quantity);
        btnMinus = findViewById(R.id.btn_minus);
        btnPlus = findViewById(R.id.btn_plus);
        btnAddToCart = findViewById(R.id.btn_add_to_cart);
        adminPanel = findViewById(R.id.admin_panel);

        adminPanel.setVisibility(session.isAdmin() ? View.VISIBLE : View.GONE);
        btnMinus.setOnClickListener(v -> changeQuantity(-1));
        btnPlus.setOnClickListener(v -> changeQuantity(1));
        btnAddToCart.setOnClickListener(v -> addToCart());
        findViewById(R.id.btn_edit).setOnClickListener(v ->
                startActivity(ProductEditActivity.newIntent(this, productId)));
        findViewById(R.id.btn_delete).setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_QUANTITY, quantity);
    }

    private void load() {
        repo.getProduct(productId, p -> {
            if (isFinishing()) return;
            if (p == null) {
                Toast.makeText(this, R.string.error_product_not_found, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            product = p;
            bind();
        });
    }

    private void bind() {
        setActionBarTitle(product.name);
        ivImage.setImageResource(CategoryIcons.forCategory(product.categoryName));
        tvName.setText(product.name);
        tvBrand.setText(product.brand);
        tvCategory.setText(product.categoryName);
        tvPrice.setText(Formatters.price(this, product.price));
        tvDescription.setText(product.description);
        boolean available = product.stock > 0;
        tvStock.setText(available ? getString(R.string.in_stock_format, product.stock) : getString(R.string.out_of_stock));
        tvStock.setTextColor(ContextCompat.getColor(this, available ? R.color.stock_ok : R.color.stock_out));
        if (quantity > product.stock) quantity = Math.max(1, product.stock);
        btnAddToCart.setEnabled(available);
        updateQuantity();
    }

    private void changeQuantity(int delta) {
        if (product == null) return;
        int newValue = quantity + delta;
        if (newValue < 1) return;
        if (newValue > product.stock) {
            Toast.makeText(this, getString(R.string.error_stock_limit, product.stock), Toast.LENGTH_SHORT).show();
            return;
        }
        quantity = newValue;
        updateQuantity();
    }

    private void updateQuantity() {
        tvQuantity.setText(String.valueOf(quantity));
        boolean canDecrease = quantity > 1;
        boolean canIncrease = product != null && quantity < product.stock;
        btnMinus.setEnabled(canDecrease);
        btnMinus.setAlpha(canDecrease ? 1f : 0.35f);
        btnPlus.setEnabled(canIncrease);
        btnPlus.setAlpha(canIncrease ? 1f : 0.35f);
    }

    private void addToCart() {
        if (product == null) return;
        repo.addToCart(session.getUserId(), product.id, quantity, ok -> {
            if (isFinishing()) return;
            Toast.makeText(this, Boolean.TRUE.equals(ok)
                    ? getString(R.string.added_to_cart_format, product.name, quantity)
                    : getString(R.string.error_stock_limit, product.stock), Toast.LENGTH_SHORT).show();
        });
    }

    private void confirmDelete() {
        if (product == null) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_product_message, product.name))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (d, w) ->
                        repo.deleteProduct(product.id, ok -> {
                            if (isFinishing()) return;
                            Toast.makeText(this, R.string.product_deleted, Toast.LENGTH_SHORT).show();
                            finish();
                        }))
                .show();
    }
}
