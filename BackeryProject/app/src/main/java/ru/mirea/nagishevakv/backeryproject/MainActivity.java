package ru.mirea.nagishevakv.backeryproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import ru.mirea.nagishevakv.backeryproject.presentation.AuthActivity;
import ru.mirea.nagishevakv.backeryproject.presentation.fragment.AboutFragment;
import ru.mirea.nagishevakv.backeryproject.presentation.fragment.AccountFragment;
import ru.mirea.nagishevakv.backeryproject.presentation.fragment.CartFragment;
import ru.mirea.nagishevakv.backeryproject.presentation.fragment.CatalogFragment;
import ru.mirea.nagishevakv.backeryproject.presentation.fragment.DetailFragment;
import ru.mirea.nagishevakv.backeryproject.presentation.fragment.OrderFragment;
import ru.mirea.nagishevakv.backeryproject.presentation.fragment.OrdersHistoryFragment;
import ru.mirea.nagishevakv.backeryproject.presentation.fragment.WeatherFragment;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.NavigationViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.ProductViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.UserViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.WeatherViewModel;

public class MainActivity extends AppCompatActivity {

    private NavigationViewModel navViewModel;
    private UserViewModel userViewModel;
    private WeatherViewModel weatherViewModel;
    private ProductViewModel productViewModel;

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        navViewModel = new ViewModelProvider(this).get(NavigationViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        weatherViewModel = new ViewModelProvider(this).get(WeatherViewModel.class);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        bottomNavigation = findViewById(R.id.bottom_navigation);

        updateBottomNavigationVisibility();

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_catalog) {
                navViewModel.navigateTo("CATALOG");
                return true;
            } else if (id == R.id.nav_cart) {
                if (userViewModel.isAuthorized()) {
                    navViewModel.navigateTo("CART");
                    return true;
                } else {
                    Toast.makeText(this, "Войдите, чтобы пользоваться корзиной", Toast.LENGTH_SHORT).show();
                    return false;
                }
            } else if (id == R.id.nav_orders) {
                if (userViewModel.isAuthorized()) {
                    navViewModel.navigateTo("ORDERS_HISTORY");
                    return true;
                } else {
                    Toast.makeText(this, "Войдите, чтобы посмотреть заказы", Toast.LENGTH_SHORT).show();
                    return false;
                }
            } else if (id == R.id.nav_weather) {
                navViewModel.navigateTo("WEATHER");
                return true;
            } else if (id == R.id.nav_account) {
                navViewModel.navigateTo("ACCOUNT");
                return true;
            }
            return false;
        });

        navViewModel.getCurrentScreen().observe(this, this::renderScreen);
        
        if (getIntent().getBooleanExtra("GOTO_CATALOG", false)) {
            navViewModel.navigateTo("CATALOG");
            bottomNavigation.setSelectedItemId(R.id.nav_catalog);
        }

        weatherViewModel.getWeatherResponse().observe(this, w -> {
            if (w == null) {
                productViewModel.setDiscount(-1, "");
                return;
            }
            float temp = w.main.temp;
            String desc = w.weather[0].description.toLowerCase();
            int catId = -1;
            String keyword = "";
            if (desc.contains("дожд") || desc.contains("rain")) catId = 1;
            else if (temp < 10) { catId = 2; keyword = "HOT"; }
            else if (temp > 25) { catId = 6; keyword = "COLD"; }
            else if (desc.contains("солн") || desc.contains("clear") || desc.contains("ясно")) { catId = 5; keyword = "мороженое"; }
            productViewModel.setDiscount(catId, keyword);
        });
    }

    private void updateBottomNavigationVisibility() {
        Menu menu = bottomNavigation.getMenu();
        menu.findItem(R.id.nav_cart).setVisible(userViewModel.isAuthorized());
        menu.findItem(R.id.nav_orders).setVisible(userViewModel.isAuthorized());
    }

    private void renderScreen(String screen) {
        Fragment fragment = null;

        switch (screen) {
            case "CATALOG": fragment = new CatalogFragment(); break;
            case "WEATHER": fragment = new WeatherFragment(); break;
            case "ACCOUNT": fragment = new AccountFragment(); break;
            case "DETAIL": fragment = new DetailFragment(); break;
            case "CART": fragment = new CartFragment(); break;
            case "ORDER": fragment = new OrderFragment(); break;
            case "ORDERS_HISTORY": fragment = new OrdersHistoryFragment(); break;
            case "ABOUT": fragment = new AboutFragment(); break;
            case "AUTH":
                startActivity(new Intent(this, AuthActivity.class));
                finish();
                return;
        }

        if (fragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        }
    }
}
