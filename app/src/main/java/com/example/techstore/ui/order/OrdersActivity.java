package com.example.techstore.ui.order;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.techstore.R;
import com.example.techstore.data.StoreRepository;
import com.example.techstore.ui.common.BaseActivity;
import com.example.techstore.util.SessionManager;

/** История заказов текущего пользователя. */
public class OrdersActivity extends BaseActivity {

    private OrderAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);
        setupActionBar(R.string.title_my_orders);
        tvEmpty = findViewById(R.id.tv_empty);
        RecyclerView rv = findViewById(R.id.rv_orders);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(false, order -> startActivity(OrderDetailActivity.newIntent(this, order.id)));
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        StoreRepository.getInstance(this).getOrders(new SessionManager(this).getUserId(), list -> {
            if (isFinishing()) return;
            adapter.submit(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
