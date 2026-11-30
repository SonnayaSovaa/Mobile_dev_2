package ru.mirea.nagishevakv.backeryproject.presentation.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ru.mirea.nagishevakv.backeryproject.R;
import ru.mirea.nagishevakv.backeryproject.presentation.adapter.OrdersHistoryAdapter;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.OrderViewModel;

public class OrdersHistoryFragment extends Fragment {

    private OrderViewModel orderViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_orders_history, container, false);

        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);

        RecyclerView rv = view.findViewById(R.id.rv_orders_history);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        OrdersHistoryAdapter adapter = new OrdersHistoryAdapter();
        rv.setAdapter(adapter);
        orderViewModel.getOrders().observe(getViewLifecycleOwner(), adapter::setOrders);

        return view;
    }
}
