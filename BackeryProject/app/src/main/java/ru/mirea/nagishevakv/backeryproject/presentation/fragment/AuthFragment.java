package ru.mirea.nagishevakv.backeryproject.presentation.fragment;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.io.IOException;
import java.io.InputStream;

import ru.mirea.nagishevakv.backeryproject.MainActivity;
import ru.mirea.nagishevakv.backeryproject.databinding.FragmentAuthBinding;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.UserViewModel;

public class AuthFragment extends Fragment {

    private FragmentAuthBinding binding;
    private UserViewModel userViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthBinding.inflate(inflater, container, false);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);

        try (InputStream is = requireContext().getAssets().open("images/logos/Big_logo.png")) {
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            binding.ivLogo.setImageBitmap(bitmap);
        } catch (IOException e) {
            e.printStackTrace();
        }

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Пожалуйста, введите почту и пароль", Toast.LENGTH_SHORT).show();
                return;
            }
            userViewModel.login(email, password).observe(getViewLifecycleOwner(), success -> {
                if (success) navigateToMain();
                else Toast.makeText(requireContext(), "Ошибка входа. Проверьте данные или интернет", Toast.LENGTH_SHORT).show();
            });
        });

        binding.btnRegister.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Введите данные для регистрации", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.length() < 6) {
                Toast.makeText(requireContext(), "Пароль должен быть не менее 6 символов", Toast.LENGTH_SHORT).show();
                return;
            }
            userViewModel.register(email, password, "User").observe(getViewLifecycleOwner(), success -> {
                if (success) {
                    Toast.makeText(requireContext(), "Регистрация успешна!", Toast.LENGTH_SHORT).show();
                    navigateToMain();
                } else {
                    Toast.makeText(requireContext(), "Ошибка регистрации. Проверьте корректность Email или подключение", Toast.LENGTH_LONG).show();
                }
            });
        });

        binding.btnGuest.setOnClickListener(v -> {
            userViewModel.loginAsGuest();
            navigateToMain();
        });

        return binding.getRoot();
    }

    private void navigateToMain() {
        Intent intent = new Intent(requireActivity(), MainActivity.class);
        intent.putExtra("GOTO_CATALOG", true);
        startActivity(intent);
        requireActivity().finish();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
