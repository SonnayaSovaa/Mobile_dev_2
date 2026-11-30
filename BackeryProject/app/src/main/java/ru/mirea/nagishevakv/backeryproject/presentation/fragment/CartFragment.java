package ru.mirea.nagishevakv.backeryproject.presentation.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;
import java.util.Map;

import ru.mirea.nagishevakv.backeryproject.R;
import ru.mirea.nagishevakv.backeryproject.domain.model.Product;
import ru.mirea.nagishevakv.backeryproject.presentation.adapter.CartAdapter;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.NavigationViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.ProductViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.WeatherViewModel;

public class CartFragment extends Fragment {

    private ProductViewModel productViewModel;
    private WeatherViewModel weatherViewModel;
    private NavigationViewModel navViewModel;
    private final String[] cities = {"Выберите город", "Moscow", "London", "Paris", "Berlin", "Tokyo", "New York", "Dubai"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        weatherViewModel = new ViewModelProvider(requireActivity()).get(WeatherViewModel.class);
        navViewModel = new ViewModelProvider(requireActivity()).get(NavigationViewModel.class);

        TextView tvSummary = view.findViewById(R.id.tv_cart_summary);
        RecyclerView rvCart = view.findViewById(R.id.rv_cart);
        Spinner spinnerCities = view.findViewById(R.id.spinner_cities_cart);
        Button btnSelectCity = view.findViewById(R.id.btn_select_city_cart);

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, cities);
        spinnerCities.setAdapter(cityAdapter);
        syncCitySpinner(spinnerCities);
        btnSelectCity.setOnClickListener(v -> weatherViewModel.fetchWeather(spinnerCities.getSelectedItem().toString()));

        rvCart.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        CartAdapter adapter = new CartAdapter(new CartAdapter.OnCartQuantityChangeListener() {
            @Override public void onAdd(Product product) { productViewModel.addToCart(product); }
            @Override public void onMinus(Product product) { productViewModel.removeFromCart(product); }
        });
        rvCart.setAdapter(adapter);

        productViewModel.getCartItems().observe(getViewLifecycleOwner(), cartMap -> updateCartSummary(adapter, tvSummary, cartMap));
        productViewModel.getDiscountCategoryId().observe(getViewLifecycleOwner(), id -> updateCartSummary(adapter, tvSummary, productViewModel.getCartItems().getValue()));
        productViewModel.getDiscountKeyword().observe(getViewLifecycleOwner(), keyword -> updateCartSummary(adapter, tvSummary, productViewModel.getCartItems().getValue()));

        View.OnClickListener checkoutListener = v -> navViewModel.navigateTo("ORDER");
        view.findViewById(R.id.btn_checkout_top).setOnClickListener(checkoutListener);
        view.findViewById(R.id.btn_checkout_bottom).setOnClickListener(checkoutListener);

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

    private void updateCartSummary(CartAdapter adapter, TextView tvSummary, Map<Product, Integer> cartMap) {
        int discountCatId = productViewModel.getDiscountCategoryId().getValue() != null ? productViewModel.getDiscountCategoryId().getValue() : -1;
        String keyword = productViewModel.getDiscountKeyword().getValue() != null ? productViewModel.getDiscountKeyword().getValue() : "";
        adapter.setCartItems(cartMap, discountCatId, keyword);

        double total = 0;
        int count = 0;
        if (cartMap != null) {
            for (Map.Entry<Product, Integer> entry : cartMap.entrySet()) {
                Product p = entry.getKey();
                int qty = entry.getValue();
                count += qty;
                boolean hasDiscount = (p.getCategoryId() == discountCatId);
                if (!hasDiscount && !keyword.isEmpty()) {
                    String name = p.getName().toLowerCase();
                    if (keyword.equals("HOT") && name.contains("капучино") && !name.contains("айс")) hasDiscount = true;
                    if (keyword.equals("COLD") && (name.contains("айс") || name.contains("лимонад"))) hasDiscount = true;
                    if (keyword.equals("мороженое") && name.contains("мороженое")) hasDiscount = true;
                }
                double price = hasDiscount ? p.getPrice() * 0.85 : p.getPrice();
                total += price * qty;
            }
        }
        tvSummary.setText(String.format(Locale.getDefault(), "Товаров: %d | Итого: %.2f ₽", count, total));
    }
}
