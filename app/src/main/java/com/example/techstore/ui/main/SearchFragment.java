package com.example.techstore.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.techstore.R;
import com.example.techstore.data.StoreRepository;
import com.example.techstore.model.Product;
import com.example.techstore.ui.product.ProductAdapter;
import com.example.techstore.ui.product.ProductDetailActivity;

/** Поиск товаров в реальном времени (SearchView) по названию, бренду и категории. */
public class SearchFragment extends Fragment implements ProductAdapter.Listener {

    private static final String STATE_QUERY = "query";

    private SearchView searchView;
    private TextView tvEmpty;
    private ProductAdapter adapter;
    private String query = "";
    /** Номер запроса — чтобы не показывать устаревшие результаты при быстром вводе. */
    private int requestSeq = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (savedInstanceState != null) {
            query = savedInstanceState.getString(STATE_QUERY, "");
        }
        searchView = view.findViewById(R.id.search_view);
        tvEmpty = view.findViewById(R.id.tv_empty);
        RecyclerView recycler = view.findViewById(R.id.rv_results);
        recycler.setLayoutManager(new GridLayoutManager(requireContext(),
                getResources().getInteger(R.integer.catalog_span_count)));
        adapter = new ProductAdapter(this);
        recycler.setAdapter(adapter);

        searchView.setQuery(query, false);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String text) {
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String text) {
                query = text;
                search();
                return true;
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        search();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_QUERY, query);
    }

    private void search() {
        final int seq = ++requestSeq;
        StoreRepository.getInstance(requireContext()).getProducts(0, query, list -> {
            if (getView() == null || seq != requestSeq) return;
            adapter.submit(list);
            boolean empty = list == null || list.isEmpty();
            tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            tvEmpty.setText(query.trim().isEmpty() ? R.string.search_empty_catalog : R.string.search_nothing_found);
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
