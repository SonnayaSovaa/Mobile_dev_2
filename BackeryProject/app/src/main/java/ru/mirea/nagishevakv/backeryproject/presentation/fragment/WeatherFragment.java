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

import ru.mirea.nagishevakv.backeryproject.R;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.WeatherViewModel;

public class WeatherFragment extends Fragment {

    private WeatherViewModel weatherViewModel;
    private final String[] cities = {"Выберите город", "Moscow", "London", "Paris", "Berlin", "Tokyo", "New York", "Dubai"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_weather, container, false);

        weatherViewModel = new ViewModelProvider(requireActivity()).get(WeatherViewModel.class);

        Spinner spinner = view.findViewById(R.id.spinner_cities);
        Button btn = view.findViewById(R.id.btn_get_weather);
        TextView tvTemp = view.findViewById(R.id.tv_temperature);
        TextView tvDesc = view.findViewById(R.id.tv_weather_description);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, cities);
        spinner.setAdapter(adapter);
        syncCitySpinner(spinner);

        btn.setOnClickListener(v -> weatherViewModel.fetchWeather(spinner.getSelectedItem().toString()));
        weatherViewModel.getTemperature().observe(getViewLifecycleOwner(), tvTemp::setText);
        weatherViewModel.getWeatherDescription().observe(getViewLifecycleOwner(), tvDesc::setText);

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
}
