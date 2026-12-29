package com.example.techstore.ui.main;

import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.techstore.R;
import com.example.techstore.data.StoreRepository;
import com.example.techstore.model.Category;
import com.example.techstore.model.Product;
import com.example.techstore.ui.product.ProductAdapter;
import com.example.techstore.ui.product.ProductDetailActivity;

import java.util.ArrayList;
import java.util.List;

/** Каталог: фильтр по категории (Spinner) и список товаров (RecyclerView). */
public class CatalogFragment extends Fragment implements ProductAdapter.Listener {

    private static final String STATE_CATEGORY_ID = "category_id";
    private static final String STATE_LIST = "list_state";

    private Spinner spinner;
    private RecyclerView recycler;
    private TextView tvEmpty;
    private ProgressBar progress;
    private ProductAdapter adapter;
    private ArrayAdapter<Category> spinnerAdapter;
    private final List<Category> categories = new ArrayList<>();
    private long selectedCategoryId = 0;
    private Parcelable pendingListState;
    private StoreRepository repo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repo = StoreRepository.getInstance(requireContext());
        spinner = view.findViewById(R.id.spinner_category);
        recycler = view.findViewById(R.id.rv_products);
        tvEmpty = view.findViewById(R.id.tv_empty);
        progress = view.findViewById(R.id.progress);

        if (savedInstanceState != null) {
            selectedCategoryId = savedInstanceState.getLong(STATE_CATEGORY_ID);
            pendingListState = savedInstanceState.getParcelable(STATE_LIST);
        }

        recycler.setLayoutManager(new GridLayoutManager(requireContext(),
                getResources().getInteger(R.integer.catalog_span_count)));
        adapter = new ProductAdapter(this);
        recycler.setAdapter(adapter);

        spinnerAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                long newId = categories.get(position).id;
                if (newId != selectedCategoryId) {
                    selectedCategoryId = newId;
                    loadProducts();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCategories();
        loadProducts();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_CATEGORY_ID, selectedCategoryId);
        if (recycler != null && recycler.getLayoutManager() != null) {
            outState.putParcelable(STATE_LIST, recycler.getLayoutManager().onSaveInstanceState());
        }
    }

    private void loadCategories() {
        repo.getCategories(list -> {
            if (getView() == null || list == null) return;
            categories.clear();
            categories.add(new Category(0, getString(R.string.all_categories)));
            categories.addAll(list);
            spinnerAdapter.notifyDataSetChanged();
            boolean found = false;
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).id == selectedCategoryId) {
                    found = true;
                    spinner.setSelection(i, false);
                    break;
                }
            }
            if (!found) {
                selectedCategoryId = 0;
                spinner.setSelection(0, false);
                loadProducts();
            }
        });
    }

    private void loadProducts() {
        progress.setVisibility(View.VISIBLE);
        repo.getProducts(selectedCategoryId, null, list -> {
            if (getView() == null) return;
            progress.setVisibility(View.GONE);
            adapter.submit(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
            if (pendingListState != null && recycler.getLayoutManager() != null) {
                recycler.getLayoutManager().onRestoreInstanceState(pendingListState);
                pendingListState = null;
            }
        });
    }

    @Override
    public void onProductClick(Product product) {
        startActivity(ProductDetailActivity.newIntent(requireContext(), product.id));
    }

    @Override
    public void onAddToCart(Product product) {
        CartActions.addOne(this, product);
    }
}
