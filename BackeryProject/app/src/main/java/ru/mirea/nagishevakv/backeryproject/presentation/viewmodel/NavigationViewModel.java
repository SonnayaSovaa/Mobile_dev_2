package ru.mirea.nagishevakv.backeryproject.presentation.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class NavigationViewModel extends ViewModel {
    private final MutableLiveData<String> currentScreen = new MutableLiveData<>("CATALOG");

    public LiveData<String> getCurrentScreen() { return currentScreen; }
    public void navigateTo(String screen) { currentScreen.setValue(screen); }
}
