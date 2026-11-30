package ru.mirea.nagishevakv.backeryproject.presentation.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import ru.mirea.nagishevakv.backeryproject.data.repository.UserRepositoryImpl;
import ru.mirea.nagishevakv.backeryproject.domain.model.User;
import ru.mirea.nagishevakv.backeryproject.domain.repository.UserRepository;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.GetClientInfoUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.IsAuthorizedUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.LoginUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.LogoutUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.RegisterUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.UpdateUserPhotoUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.UpdateUserRatingUseCase;

public class UserViewModel extends AndroidViewModel {
    private final UserRepository repository;
    private final LoginUseCase loginUseCase;
    private final RegisterUseCase registerUseCase;
    private final LogoutUseCase logoutUseCase;
    private final GetClientInfoUseCase getClientInfoUseCase;
    private final IsAuthorizedUseCase isAuthorizedUseCase;
    private final UpdateUserPhotoUseCase updatePhotoUseCase;
    private final UpdateUserRatingUseCase updateRatingUseCase;

    public UserViewModel(@NonNull Application application) {
        super(application);
        this.repository = UserRepositoryImpl.getInstance(application);
        this.loginUseCase = new LoginUseCase(repository);
        this.registerUseCase = new RegisterUseCase(repository);
        this.logoutUseCase = new LogoutUseCase(repository);
        this.getClientInfoUseCase = new GetClientInfoUseCase(repository);
        this.isAuthorizedUseCase = new IsAuthorizedUseCase(repository);
        this.updatePhotoUseCase = new UpdateUserPhotoUseCase(repository);
        this.updateRatingUseCase = new UpdateUserRatingUseCase(repository);
    }

    public LiveData<Boolean> login(String email, String password) { return loginUseCase.execute(email, password); }
    public LiveData<Boolean> register(String email, String password, String nickname) { return registerUseCase.execute(email, password, nickname); }
    public void logout() { logoutUseCase.execute(); }
    public boolean isAuthorized() { return isAuthorizedUseCase.execute(); }
    public LiveData<User> getClientInfo() { return getClientInfoUseCase.execute(); }
    public void updateAvatar(String photoUrl) { updatePhotoUseCase.execute(photoUrl); }
    public void updateUserRating(double delta) { updateRatingUseCase.execute(delta); }

    public void loginAsGuest() {
        User guest = new User("guest_" + System.currentTimeMillis(), "Гость", "", "", 0, 5.00);
        repository.saveClientInfo(guest);
    }
}
