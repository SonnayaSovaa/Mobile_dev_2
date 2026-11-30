package ru.mirea.nagishevakv.backeryproject.presentation.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import ru.mirea.nagishevakv.backeryproject.data.network.weather.WeatherApi;
import ru.mirea.nagishevakv.backeryproject.data.network.weather.WeatherResponse;

public class WeatherViewModel extends AndroidViewModel {
    private final MutableLiveData<String> selectedCity = new MutableLiveData<>("Выберите город");
    private final MutableLiveData<String> temperature = new MutableLiveData<>("");
    private final MutableLiveData<String> weatherDescription = new MutableLiveData<>("");
    private final MutableLiveData<WeatherResponse> weatherResponse = new MutableLiveData<>();

    public WeatherViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<String> getTemperature() { return temperature; }
    public LiveData<String> getWeatherDescription() { return weatherDescription; }
    public LiveData<String> getSelectedCity() { return selectedCity; }
    public LiveData<WeatherResponse> getWeatherResponse() { return weatherResponse; }

    public void fetchWeather(String city) {
        selectedCity.setValue(city);
        if (city == null || city.isEmpty() || city.equals("Выберите город")) {
            temperature.setValue("");
            weatherDescription.setValue("");
            weatherResponse.setValue(null);
            return;
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.openweathermap.org/data/2.5/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        WeatherApi api = retrofit.create(WeatherApi.class);
        api.getWeather(city, "987f8a3ed5f7f76fb867faa32c144231", "metric", "ru").enqueue(new Callback<WeatherResponse>() {
            @Override
            public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    WeatherResponse w = response.body();
                    temperature.postValue(String.format(Locale.getDefault(), "%.1f°C", w.main.temp));
                    weatherDescription.postValue(w.weather != null && w.weather.length > 0 ? w.weather[0].description : "");
                    weatherResponse.postValue(w);
                } else {
                    temperature.postValue("Ошибка");
                    weatherDescription.postValue(String.valueOf(response.code()));
                    weatherResponse.postValue(null);
                }
            }
            @Override
            public void onFailure(Call<WeatherResponse> call, Throwable t) {
                temperature.postValue("Ошибка");
                weatherDescription.postValue("Нет сети");
                weatherResponse.postValue(null);
            }
        });
    }
}
