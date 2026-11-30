package ru.mirea.nagishevakv.backeryproject.presentation.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import ru.mirea.nagishevakv.backeryproject.data.repository.CommentRepositoryImpl;
import ru.mirea.nagishevakv.backeryproject.data.repository.UserRepositoryImpl;
import ru.mirea.nagishevakv.backeryproject.domain.model.Comment;
import ru.mirea.nagishevakv.backeryproject.domain.model.User;
import ru.mirea.nagishevakv.backeryproject.domain.repository.CommentRepository;
import ru.mirea.nagishevakv.backeryproject.domain.repository.UserRepository;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.AddCommentUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.DeleteCommentUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.GetCommentsUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.UpdateUserRatingUseCase;
import ru.mirea.nagishevakv.backeryproject.presentation.ToxicityClassifier;

public class CommentViewModel extends AndroidViewModel {
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final GetCommentsUseCase getCommentsUseCase;
    private final AddCommentUseCase addCommentUseCase;
    private final DeleteCommentUseCase deleteCommentUseCase;
    private final UpdateUserRatingUseCase updateRatingUseCase;
    private final ToxicityClassifier toxicityClassifier;

    public CommentViewModel(@NonNull Application application) {
        super(application);
        this.commentRepository = CommentRepositoryImpl.getInstance(application);
        this.userRepository = UserRepositoryImpl.getInstance(application);
        this.getCommentsUseCase = new GetCommentsUseCase(commentRepository);
        this.addCommentUseCase = new AddCommentUseCase(commentRepository);
        this.deleteCommentUseCase = new DeleteCommentUseCase(commentRepository);
        this.updateRatingUseCase = new UpdateUserRatingUseCase(userRepository);
        this.toxicityClassifier = new ToxicityClassifier(application);
    }

    public LiveData<List<Comment>> getComments(int productId) {
        return getCommentsUseCase.execute(productId);
    }

    public void postComment(int productId, String text) {
        User user = userRepository.getClientInfo().getValue();
        if (user == null || text.trim().isEmpty()) return;

        double score = toxicityClassifier.getToxicityScore(text);
        double delta = Math.round(-score * 100.0) / 100.0;

        if (delta != 0) {
            updateRatingUseCase.execute(delta);
        }

        String date = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());
        Comment comment = new Comment(0, text, user.getId(), productId, user.getNickname(), user.getPhotoUrl(), date, user.getRating());
        addCommentUseCase.execute(comment);
    }

    public void deleteComment(int commentId) {
        deleteCommentUseCase.execute(commentId);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (toxicityClassifier != null) {
            toxicityClassifier.close();
        }
    }
}
