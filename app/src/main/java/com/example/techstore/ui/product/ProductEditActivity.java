package com.example.techstore.ui.product;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.techstore.R;
import com.example.techstore.data.StoreRepository;
import com.example.techstore.model.Category;
import com.example.techstore.model.Product;
import com.example.techstore.ui.common.BaseActivity;
import com.example.techstore.util.Validators;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/** Форма добавления/редактирования товара (панель администратора). */
public class ProductEditActivity extends BaseActivity {

    private static final String EXTRA_PRODUCT_ID = "product_id";
    private static final String STATE_CATEGORY_ID = "category_id";
    private static final String STATE_LOADED = "loaded";

    private long productId;
    /** Категория, которую нужно выбрать в Spinner после загрузки списка. */
    private long pendingCategoryId;
    /** Поля уже заполнены (из БД или восстановлены после поворота). */
    private boolean loaded;

    private TextInputEditText etName, etBrand, etPrice, etStock, etDescription;
    private Spinner spinnerCategory;
    private Button btnSave;
    private final List<Category> categories = new ArrayList<>();
    private ArrayAdapter<Category> categoryAdapter;
    private StoreRepository repo;

    /** @param productId 0 — создание нового товара */
    public static Intent newIntent(Context context, long productId) {
        return new Intent(context, ProductEditActivity.class).putExtra(EXTRA_PRODUCT_ID, productId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_edit);
        productId = getIntent().getLongExtra(EXTRA_PRODUCT_ID, 0);
        setupActionBar(productId == 0 ? R.string.title_product_add : R.string.title_product_edit);
        repo = StoreRepository.getInstance(this);

        etName = findViewById(R.id.et_name);
        etBrand = findViewById(R.id.et_brand);
        etPrice = findViewById(R.id.et_price);
        etStock = findViewById(R.id.et_stock);
        etDescription = findViewById(R.id.et_description);
        spinnerCategory = findViewById(R.id.spinner_category);
        btnSave = findViewById(R.id.btn_save);

        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        if (savedInstanceState != null) {
            pendingCategoryId = savedInstanceState.getLong(STATE_CATEGORY_ID);
            loaded = savedInstanceState.getBoolean(STATE_LOADED);
        }
        btnSave.setOnClickListener(v -> save());
        loadCategories();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        Category selected = (Category) spinnerCategory.getSelectedItem();
        outState.putLong(STATE_CATEGORY_ID, selected != null ? selected.id : pendingCategoryId);
        outState.putBoolean(STATE_LOADED, loaded);
    }

    private void loadCategories() {
        repo.getCategories(list -> {
            if (isFinishing() || list == null) return;
            categories.clear();
            categories.addAll(list);
            categoryAdapter.notifyDataSetChanged();
            if (categories.isEmpty()) {
                Toast.makeText(this, R.string.error_no_categories, Toast.LENGTH_LONG).show();
                btnSave.setEnabled(false);
                return;
            }
            if (productId != 0 && !loaded) {
                loadProduct();
            } else {
                selectCategory(pendingCategoryId);
            }
        });
    }

    private void loadProduct() {
        repo.getProduct(productId, p -> {
            if (isFinishing()) return;
            if (p == null) {
                finish();
                return;
            }
            etName.setText(p.name);
            etBrand.setText(p.brand);
            etPrice.setText(java.math.BigDecimal.valueOf(p.price).stripTrailingZeros().toPlainString());
            etStock.setText(String.valueOf(p.stock));
            etDescription.setText(p.description);
            selectCategory(p.categoryId);
            loaded = true;
        });
    }

    private void selectCategory(long categoryId) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).id == categoryId) {
                spinnerCategory.setSelection(i);
                return;
            }
        }
    }

    private void save() {
        boolean ok = true;
        double price = 0;
        int stock = 0;
        try {
            stock = Integer.parseInt(Validators.text(etStock));
            if (stock < 0) throw new NumberFormatException();
            Validators.clearError(etStock);
        } catch (NumberFormatException e) {
            Validators.showError(etStock, getString(R.string.error_stock));
            ok = false;
        }
        try {
            price = Double.parseDouble(Validators.text(etPrice).replace(',', '.'));
            if (!Double.isFinite(price) || price <= 0 || java.math.BigDecimal.valueOf(price).stripTrailingZeros().scale() > 2) throw new NumberFormatException();
            Validators.clearError(etPrice);
        } catch (NumberFormatException e) {
            Validators.showError(etPrice, getString(R.string.error_price));
            ok = false;
        }
        if (!Validators.required(etName, getString(R.string.error_required))) ok = false;
        Category category = (Category) spinnerCategory.getSelectedItem();
        if (category == null) {
            Toast.makeText(this, R.string.error_no_categories, Toast.LENGTH_SHORT).show();
            ok = false;
        }
        if (!ok) return;

        Product p = new Product();
        p.id = productId;
        p.name = Validators.text(etName);
        p.brand = Validators.text(etBrand);
        p.description = Validators.text(etDescription);
        p.price = price;
        p.stock = stock;
        p.categoryId = category.id;

        btnSave.setEnabled(false);
        repo.saveProduct(p, id -> {
            if (isFinishing()) return;
            btnSave.setEnabled(true);
            if (id == null || id <= 0) {
                Toast.makeText(this, R.string.error_save, Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, R.string.product_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
