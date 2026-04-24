package com.example.flashcardexam;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.flashcardexam.repository.FirebaseRepository;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends AndroidViewModel {
    private final FirebaseRepository repository;
    private final MutableLiveData<FirebaseUser> userLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        repository = new FirebaseRepository();
        userLiveData.setValue(repository.getCurrentUser());
    }

    public LiveData<FirebaseUser> register(String email, String password) {
        repository.register(email, password).addOnSuccessListener(user -> {
            userLiveData.setValue(user);
            errorLiveData.setValue(null);
        }).addOnFailureListener(e -> {
            userLiveData.setValue(null);
            errorLiveData.setValue(e.getMessage());
        });
        return userLiveData;
    }

    public LiveData<FirebaseUser> login(String email, String password) {
        repository.login(email, password).addOnSuccessListener(user -> {
            userLiveData.setValue(user);
            errorLiveData.setValue(null);
        }).addOnFailureListener(e -> {
            userLiveData.setValue(null);
            errorLiveData.setValue(e.getMessage());
        });
        return userLiveData;
    }

    public void logout() {
        repository.logout();
        userLiveData.setValue(null);
    }

    public boolean isUserLoggedIn() {
        return repository.getCurrentUser() != null;
    }

    public LiveData<FirebaseUser> getUser() {
        return userLiveData;
    }

    public LiveData<String> getError() {
        return errorLiveData;
    }
}