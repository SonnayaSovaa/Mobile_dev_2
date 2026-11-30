package ru.mirea.nagishevakv.backeryproject.presentation.fragment;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

import ru.mirea.nagishevakv.backeryproject.R;
import ru.mirea.nagishevakv.backeryproject.domain.model.Category;
import ru.mirea.nagishevakv.backeryproject.presentation.adapter.CommentsAdapter;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.CommentViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.NavigationViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.ProductViewModel;
import ru.mirea.nagishevakv.backeryproject.presentation.viewmodel.UserViewModel;

public class DetailFragment extends Fragment {

    private ProductViewModel productViewModel;
    private UserViewModel userViewModel;
    private CommentViewModel commentViewModel;
    private NavigationViewModel navViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_detail, container, false);

        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        commentViewModel = new ViewModelProvider(requireActivity()).get(CommentViewModel.class);
        navViewModel = new ViewModelProvider(requireActivity()).get(NavigationViewModel.class);

        ImageView ivPhoto = view.findViewById(R.id.iv_detail_photo);
        TextView tvName = view.findViewById(R.id.tv_detail_name);
        TextView tvCategory = view.findViewById(R.id.tv_detail_category);
        TextView tvWeight = view.findViewById(R.id.tv_detail_weight);
        TextView tvPrice = view.findViewById(R.id.tv_detail_price);
        TextView tvDescription = view.findViewById(R.id.tv_detail_description);
        Button btnAdd = view.findViewById(R.id.btn_detail_add);

        RecyclerView rvComments = view.findViewById(R.id.rv_comments);
        EditText etComment = view.findViewById(R.id.et_comment);
        ImageButton btnSendComment = view.findViewById(R.id.btn_send_comment);
        View layoutAddComment = view.findViewById(R.id.layout_add_comment);

        CommentsAdapter commentsAdapter = new CommentsAdapter();
        rvComments.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvComments.setAdapter(commentsAdapter);

        layoutAddComment.setVisibility(userViewModel.isAuthorized() ? View.VISIBLE : View.GONE);

        productViewModel.getSelectedProduct().observe(getViewLifecycleOwner(), product -> {
            if (product != null) {
                tvName.setText(product.getName());
                String fileName = product.getImageUrl();
                if (fileName != null && !fileName.isEmpty()) {
                    try (InputStream is = requireContext().getAssets().open("images/products/" + fileName)) {
                        Bitmap bitmap = BitmapFactory.decodeStream(is);
                        ivPhoto.setImageBitmap(bitmap);
                    } catch (IOException e) { ivPhoto.setImageResource(android.R.drawable.ic_menu_report_image); }
                }
                productViewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
                    String catName = categories.stream().filter(c -> c.getId() == product.getCategoryId()).findFirst().map(Category::getName).orElse("Неизвестно");
                    tvCategory.setText(String.format("Категория: %s", catName));
                });
                String unit = product.getUnit().toLowerCase();
                String label = (unit.equals("мл") || unit.equals("л")) ? "Объём" : "Вес";
                tvWeight.setText(String.format(Locale.getDefault(), "%s: %.0f %s", label, product.getWeightOrVolume(), product.getUnit()));
                tvPrice.setText(String.format(Locale.getDefault(), "%d ₽", product.getPrice()));
                tvDescription.setText(product.getDescription());
                btnAdd.setOnClickListener(v -> {
                    if (userViewModel.isAuthorized()) { productViewModel.addToCart(product); Toast.makeText(requireContext(), "Добавлено!", Toast.LENGTH_SHORT).show(); }
                    else Toast.makeText(requireContext(), "Войдите для покупок", Toast.LENGTH_SHORT).show();
                });

                userViewModel.getClientInfo().observe(getViewLifecycleOwner(), user -> {
                    String userId = user != null ? user.getId() : null;
                    commentViewModel.getComments(product.getId()).observe(getViewLifecycleOwner(), comments -> commentsAdapter.setData(comments, userId, comment -> {
                        commentViewModel.deleteComment(comment.getId());
                        Toast.makeText(requireContext(), "Комментарий удалён", Toast.LENGTH_SHORT).show();
                    }));
                });

                btnSendComment.setOnClickListener(v -> {
                    String text = etComment.getText().toString();
                    if (!text.trim().isEmpty()) {
                        commentViewModel.postComment(product.getId(), text);
                        etComment.setText("");
                        Toast.makeText(requireContext(), "Комментарий отправлен", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        view.findViewById(R.id.btn_detail_back).setOnClickListener(v -> navViewModel.navigateTo("CATALOG"));

        return view;
    }
}
