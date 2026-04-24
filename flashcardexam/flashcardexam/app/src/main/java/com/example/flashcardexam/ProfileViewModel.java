package com.example.flashcardexam;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.flashcardexam.repository.FirebaseRepository;

public class ProfileViewModel extends AndroidViewModel {
    private final FirebaseRepository repository;
    private final MutableLiveData<Long> testsPassed = new MutableLiveData<>(0L);

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        repository = new FirebaseRepository();
        loadTestsPassed();
    }

    private void loadTestsPassed() {
        repository.getTestsPassedCount().addOnSuccessListener(count -> {
            testsPassed.setValue(count);
        });
    }

    public LiveData<Long> getTestsPassed() {
        return testsPassed;
    }
}