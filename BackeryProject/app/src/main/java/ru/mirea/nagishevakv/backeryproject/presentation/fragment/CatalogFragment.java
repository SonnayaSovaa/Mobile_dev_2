package ru.mirea.nagishevakv.backeryproject.presentation.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ru.mirea.nagishevakv.backeryproject.R;
import ru.mirea.nagishevakv.backeryproject.domain.model.Product;
import ru.mirea.nagishevakv.backeryproject.presentation.adapter.CatalogAdapter;
import ru.mirea.nagishevakv.backeryproject.presentation.adapter.CategoryNavAdapter;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.NavigationViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.ProductViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.UserViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.WeatherViewModel;

public class CatalogFragment extends Fragment {

    private ProductViewModel productViewModel;
    private UserViewModel userViewModel;
    private WeatherViewModel weatherViewModel;
    private NavigationViewModel navViewModel;

    private final String[] cities = {"Выберите город", "Moscow", "London", "Paris", "Berlin", "Tokyo", "New York", "Dubai"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_catalog, container, false);

        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        weatherViewModel = new ViewModelProvider(requireActivity()).get(WeatherViewModel.class);
        navViewModel = new ViewModelProvider(requireActivity()).get(NavigationViewModel.class);

        RecyclerView rvCatalog = view.findViewById(R.id.rv_catalog);
        RecyclerView rvCategoryNav = view.findViewById(R.id.rv_categories_nav);
        EditText etSearch = view.findViewById(R.id.et_search);
        EditText etMaxPrice = view.findViewById(R.id.et_max_price);
        Spinner spinnerCities = view.findViewById(R.id.spinner_cities_catalog);
        Button btnSelectCity = view.findViewById(R.id.btn_select_city_catalog);

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, cities);
        spinnerCities.setAdapter(cityAdapter);
        syncCitySpinner(spinnerCities);

        btnSelectCity.setOnClickListener(v -> weatherViewModel.fetchWeather(spinnerCities.getSelectedItem().toString()));

        etSearch.addTextChangedListener(new SimpleTextWatcher(s -> productViewModel.setNameFilter(s)));
        etMaxPrice.addTextChangedListener(new SimpleTextWatcher(s -> {
            try {
                productViewModel.setMaxPriceFilter(s.isEmpty() ? null : Double.parseDouble(s));
            } catch (NumberFormatException e) {
                productViewModel.setMaxPriceFilter(null);
            }
        }));

        rvCategoryNav.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        CategoryNavAdapter navAdapter = new CategoryNavAdapter(categoryId -> productViewModel.setCategoryFilter(categoryId));
        rvCategoryNav.setAdapter(navAdapter);
        productViewModel.getCategories().observe(getViewLifecycleOwner(), navAdapter::setCategories);
        productViewModel.getCategoryFilter().observe(getViewLifecycleOwner(), navAdapter::setSelectedCategoryId);

        GridLayoutManager layoutManager = new GridLayoutManager(requireContext(), 2);
        rvCatalog.setLayoutManager(layoutManager);
        CatalogAdapter adapter = new CatalogAdapter(new CatalogAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(Product product) {
                productViewModel.selectProduct(product);
                navViewModel.navigateTo("DETAIL");
            }
            @Override
            public void onAddClick(Product product) {
                if (userViewModel.isAuthorized()) productViewModel.addToCart(product);
                else Toast.makeText(requireContext(), "Войдите для покупок", Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onMinusClick(Product product) { productViewModel.removeFromCart(product); }
        });
        layoutManager.setSpanSizeLookup(adapter.getSpanSizeLookup(2));
        rvCatalog.setAdapter(adapter);

        productViewModel.getCategories().observe(getViewLifecycleOwner(), categories -> updateCatalogData(adapter));
        productViewModel.getProducts().observe(getViewLifecycleOwner(), products -> updateCatalogData(adapter));
        productViewModel.getCartItems().observe(getViewLifecycleOwner(), cart -> updateCatalogData(adapter));
        productViewModel.getDiscountCategoryId().observe(getViewLifecycleOwner(), id -> updateCatalogData(adapter));
        productViewModel.getDiscountKeyword().observe(getViewLifecycleOwner(), keyword -> updateCatalogData(adapter));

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

    private void updateCatalogData(CatalogAdapter adapter) {
        adapter.setData(
                productViewModel.getCategories().getValue(),
                productViewModel.getProducts().getValue(),
                productViewModel.getCartItems().getValue(),
                productViewModel.getDiscountCategoryId().getValue() != null ? productViewModel.getDiscountCategoryId().getValue() : -1,
                productViewModel.getDiscountKeyword().getValue() != null ? productViewModel.getDiscountKeyword().getValue() : ""
        );
    }

    private static class SimpleTextWatcher implements TextWatcher {
        private final java.util.function.Consumer<String> consumer;
        public SimpleTextWatcher(java.util.function.Consumer<String> consumer) { this.consumer = consumer; }
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { consumer.accept(s.toString()); }
        @Override public void afterTextChanged(Editable s) {}
    }
}
