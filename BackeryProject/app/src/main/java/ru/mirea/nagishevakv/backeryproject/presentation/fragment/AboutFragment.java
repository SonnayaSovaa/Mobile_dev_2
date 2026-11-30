package ru.mirea.nagishevakv.backeryproject.presentation.fragment;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import java.io.IOException;
import java.io.InputStream;

import ru.mirea.nagishevakv.backeryproject.R;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.NavigationViewModel;

public class AboutFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_about, container, false);

        NavigationViewModel navViewModel = new ViewModelProvider(requireActivity()).get(NavigationViewModel.class);

        ImageView ivLogo = view.findViewById(R.id.iv_about_logo);
        if (ivLogo != null) {
            try (InputStream is = requireContext().getAssets().open("images/logos/Big_logo.png")) {
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                ivLogo.setImageBitmap(bitmap);
            } catch (IOException ignored) {}
        }
        view.findViewById(R.id.btn_about_to_catalog).setOnClickListener(v -> navViewModel.navigateTo("CATALOG"));

        return view;
    }
}
