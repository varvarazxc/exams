package com.example.flashcardexam.repository;

import android.util.Log;
import com.example.flashcardexam.model.Flashcard;
import com.example.flashcardexam.model.ExamResult;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseRepository {
    private static final String TAG = "FirebaseRepo";
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    public FirebaseRepository() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    public Task<FirebaseUser> register(String email, String password) {
        return auth.createUserWithEmailAndPassword(email, password)
                .continueWith(task -> {
                    if (task.isSuccessful() && auth.getCurrentUser() != null) {
                        createUserProfile(auth.getCurrentUser().getUid());
                        return auth.getCurrentUser();
                    }
                    throw task.getException();
                });
    }

    public Task<FirebaseUser> login(String email, String password) {
        return auth.signInWithEmailAndPassword(email, password)
                .continueWith(task -> {
                    if (task.isSuccessful()) {
                        return auth.getCurrentUser();
                    }
                    throw task.getException();
                });
    }

    public void logout() {
        auth.signOut();
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    private void createUserProfile(String uid) {
        DocumentReference userRef = db.collection("users").document(uid);
        Map<String, Object> userData = new HashMap<>();
        userData.put("email", auth.getCurrentUser().getEmail());
        userData.put("testsPassed", 0L);
        userData.put("createdAt", FieldValue.serverTimestamp());
        userRef.set(userData).addOnFailureListener(e -> Log.e(TAG, "Ошибка создания профиля", e));
    }

    public Task<Void> addFlashcard(Flashcard flashcard) {
        if (getCurrentUser() == null) return null;
        return db.collection("users")
                .document(getCurrentUser().getUid())
                .collection("flashcards")
                .add(flashcard)
                .continueWith(task -> null);
    }

    public Task<List<Flashcard>> getAllFlashcardsForExam(String category) {
        if (getCurrentUser() == null) return null;
        return db.collection("users")
                .document(getCurrentUser().getUid())
                .collection("flashcards")
                .whereEqualTo("category", category)
                .get()
                .continueWith(task -> {
                    List<Flashcard> list = new ArrayList<>();
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            Flashcard card = doc.toObject(Flashcard.class);
                            card.setId(doc.getId());
                            list.add(card);
                        }
                    }
                    return list;
                });
    }

    public Task<Void> saveExamResult(ExamResult result) {
        if (getCurrentUser() == null) return null;
        result.setUserId(getCurrentUser().getUid());
        result.setDate(new Date());

        return db.collection("users")
                .document(getCurrentUser().getUid())
                .collection("examResults")
                .add(result)
                .continueWith(task -> {
                    incrementTestsPassed();
                    return null;
                });
    }

    private void incrementTestsPassed() {
        if (getCurrentUser() == null) return;
        db.collection("users").document(getCurrentUser().getUid())
                .update("testsPassed", FieldValue.increment(1))
                .addOnFailureListener(e -> Log.e(TAG, "Ошибка обновления счетчика", e));
    }

    public Task<Long> getTestsPassedCount() {
        if (getCurrentUser() == null) return null;
        return db.collection("users").document(getCurrentUser().getUid())
                .get()
                .continueWith(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        Long count = task.getResult().getLong("testsPassed");
                        return count != null ? count : 0L;
                    }
                    return 0L;
                });
    }
}