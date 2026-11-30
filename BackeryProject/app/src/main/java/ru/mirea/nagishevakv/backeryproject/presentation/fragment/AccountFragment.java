package ru.mirea.nagishevakv.backeryproject.presentation.fragment;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

import ru.mirea.nagishevakv.backeryproject.R;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.NavigationViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.OrderViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.UserViewModel;

import static android.app.Activity.RESULT_OK;

public class AccountFragment extends Fragment {

    private UserViewModel userViewModel;
    private OrderViewModel orderViewModel;
    private NavigationViewModel navViewModel;
    private ActivityResultLauncher<Intent> avatarPickerLauncher;
    private ImageView ivAvatar;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        avatarPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            try {
                                requireContext().getContentResolver().takePersistableUriPermission(imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            } catch (SecurityException ignored) {}
                            userViewModel.updateAvatar(imageUri.toString());
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account, container, false);

        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);
        navViewModel = new ViewModelProvider(requireActivity()).get(NavigationViewModel.class);

        LinearLayout layoutAuthorized = view.findViewById(R.id.layout_authorized);
        LinearLayout layoutGuest = view.findViewById(R.id.layout_guest);
        ivAvatar = view.findViewById(R.id.iv_avatar);

        if (userViewModel.isAuthorized()) {
            layoutAuthorized.setVisibility(View.VISIBLE);
            layoutGuest.setVisibility(View.GONE);
            TextView tvNickname = view.findViewById(R.id.tv_nickname);
            TextView tvEmail = view.findViewById(R.id.tv_email);
            TextView tvRating = view.findViewById(R.id.tv_rating);
            TextView tvOrderCount = view.findViewById(R.id.tv_order_count);
            Button btnGoToCart = view.findViewById(R.id.btn_go_to_cart);
            Button btnLogout = view.findViewById(R.id.btn_logout);

            MaterialButton btnOrdersHistory = new MaterialButton(requireContext());
            btnOrdersHistory.setText("История заказов");
            btnOrdersHistory.setCornerRadius((int) (24 * getResources().getDisplayMetrics().density));
            btnOrdersHistory.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#5D4037")));
            btnOrdersHistory.setTextColor(android.graphics.Color.WHITE);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, (int) (16 * getResources().getDisplayMetrics().density), 0, 0);
            btnOrdersHistory.setLayoutParams(params);
            layoutAuthorized.addView(btnOrdersHistory, 3);

            userViewModel.getClientInfo().observe(getViewLifecycleOwner(), user -> {
                if (user != null) {
                    tvNickname.setText(user.getNickname());
                    tvEmail.setText(user.getEmail());
                    tvRating.setText(String.format(Locale.getDefault(), "Рейтинг: %.2f", user.getRating()));
                    if (user.getPhotoUrl() != null && !user.getPhotoUrl().isEmpty()) {
                        ivAvatar.setImageURI(Uri.parse(user.getPhotoUrl()));
                    } else {
                        try (InputStream is = requireContext().getAssets().open("images/logos/Logo_avatar.png")) {
                            Bitmap bitmap = BitmapFactory.decodeStream(is);
                            ivAvatar.setImageBitmap(bitmap);
                        } catch (IOException e) { ivAvatar.setImageResource(android.R.drawable.sym_def_app_icon); }
                    }
                }
            });
            orderViewModel.getOrders().observe(getViewLifecycleOwner(), orders -> tvOrderCount.setText(String.format(Locale.getDefault(), "Заказов: %d", orders.size())));

            ivAvatar.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                avatarPickerLauncher.launch(intent);
            });

            btnGoToCart.setOnClickListener(v -> navViewModel.navigateTo("CART"));
            btnOrdersHistory.setOnClickListener(v -> navViewModel.navigateTo("ORDERS_HISTORY"));
            btnLogout.setOnClickListener(v -> { userViewModel.logout(); navViewModel.navigateTo("AUTH"); });
        } else {
            layoutAuthorized.setVisibility(View.GONE);
            layoutGuest.setVisibility(View.VISIBLE);
            try (InputStream is = requireContext().getAssets().open("images/logos/Logo_avatar.png")) {
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                ivAvatar.setImageBitmap(bitmap);
            } catch (IOException e) { ivAvatar.setImageResource(android.R.drawable.sym_def_app_icon); }
            ivAvatar.setOnClickListener(null);
            view.findViewById(R.id.btn_login_account).setOnClickListener(v -> { userViewModel.logout(); navViewModel.navigateTo("AUTH"); });
        }

        return view;
    }
}
