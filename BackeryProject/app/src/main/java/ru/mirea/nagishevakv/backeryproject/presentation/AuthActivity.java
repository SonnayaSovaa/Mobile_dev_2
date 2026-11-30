package ru.mirea.nagishevakv.backeryproject.presentation;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import ru.mirea.nagishevakv.backeryproject.R;
import ru.mirea.nagishevakv.backeryproject.presentation.fragment.AuthFragment;

public class AuthActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.auth_container, new AuthFragment())
                    .commit();
        }
    }
}
