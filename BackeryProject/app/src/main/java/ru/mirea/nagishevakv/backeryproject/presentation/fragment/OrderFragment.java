package ru.mirea.nagishevakv.backeryproject.presentation.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import ru.mirea.nagishevakv.backeryproject.R;
import ru.mirea.nagishevakv.backeryproject.domain.model.Product;
import ru.mirea.nagishevakv.backeryproject.presentation.adapter.OrderBillAdapter;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.NavigationViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.OrderViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.ProductViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.WeatherViewModel;

public class OrderFragment extends Fragment {

    private ProductViewModel productViewModel;
    private OrderViewModel orderViewModel;
    private WeatherViewModel weatherViewModel;
    private NavigationViewModel navViewModel;
    private final String[] cities = {"Выберите город", "Moscow", "London", "Paris", "Berlin", "Tokyo", "New York", "Dubai"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order, container, false);

        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);
        weatherViewModel = new ViewModelProvider(requireActivity()).get(WeatherViewModel.class);
        navViewModel = new ViewModelProvider(requireActivity()).get(NavigationViewModel.class);

        RecyclerView rvItems = view.findViewById(R.id.rv_order_items);
        TextView tvTotal = view.findViewById(R.id.tv_order_total);
        Spinner spinner = view.findViewById(R.id.spinner_cities_order);
        Button btnSelectCity = view.findViewById(R.id.btn_select_city_order);

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, cities);
        spinner.setAdapter(cityAdapter);
        syncCitySpinner(spinner);
        btnSelectCity.setOnClickListener(v -> weatherViewModel.fetchWeather(spinner.getSelectedItem().toString()));

        rvItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        OrderBillAdapter adapter = new OrderBillAdapter();
        rvItems.setAdapter(adapter);

        productViewModel.getCartItems().observe(getViewLifecycleOwner(), cartMap -> updateOrderSummary(adapter, tvTotal, cartMap, view));
        productViewModel.getDiscountCategoryId().observe(getViewLifecycleOwner(), id -> updateOrderSummary(adapter, tvTotal, productViewModel.getCartItems().getValue(), view));
        productViewModel.getDiscountKeyword().observe(getViewLifecycleOwner(), keyword -> updateOrderSummary(adapter, tvTotal, productViewModel.getCartItems().getValue(), view));

        return view;
    }

    private void syncCitySpinner(Spinner spinner) {
        String currentCity = weatherViewModel.getSelectedCity().getValue();
        if (currentCity != null) {
            for (int i = 0; i < cities.length; i++) {
                if (cities[i].equalsIgnoreCase(currentCity)) {
                    spinner.setSelection(i);
                    break;
                }
            }
        }
    }

    private void updateOrderSummary(OrderBillAdapter adapter, TextView tvTotal, Map<Product, Integer> cartMap, View view) {
        if (cartMap == null) return;
        int discountCatId = productViewModel.getDiscountCategoryId().getValue() != null ? productViewModel.getDiscountCategoryId().getValue() : -1;
        String keyword = productViewModel.getDiscountKeyword().getValue() != null ? productViewModel.getDiscountKeyword().getValue() : "";
        adapter.setItems(cartMap, discountCatId, keyword);

        double total = 0;
        for (Map.Entry<Product, Integer> entry : cartMap.entrySet()) {
            Product p = entry.getKey();
            boolean hasDiscount = (p.getCategoryId() == discountCatId);
            if (!hasDiscount && !keyword.isEmpty()) {
                String name = p.getName().toLowerCase();
                if (keyword.equals("HOT") && name.contains("капучино") && !name.contains("айс")) hasDiscount = true;
                if (keyword.equals("COLD") && (name.contains("айс") || name.contains("лимонад"))) hasDiscount = true;
                if (keyword.equals("мороженое") && name.contains("мороженое")) hasDiscount = true;
            }
            total += (hasDiscount ? p.getPrice() * 0.85 : p.getPrice()) * entry.getValue();
        }
        tvTotal.setText(String.format(Locale.getDefault(), "Итого: %.2f ₽", total));

        double finalTotal = total;
        view.findViewById(R.id.btn_confirm_order).setOnClickListener(v -> {
            if (cartMap.isEmpty()) return;
            String desc = cartMap.entrySet().stream().map(e -> e.getKey().getName() + " x" + e.getValue()).collect(Collectors.joining(", "));
            orderViewModel.checkout(finalTotal, cartMap.values().stream().mapToInt(i -> i).sum(), desc, weatherViewModel.getSelectedCity().getValue());
            Toast.makeText(requireContext(), "Заказ оформлен!", Toast.LENGTH_SHORT).show();
            productViewModel.clearCart();
            navViewModel.navigateTo("ORDERS_HISTORY");
        });
    }
}
