package com.example.flashcardexam;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.flashcardexam.model.Category;
import com.example.flashcardexam.model.Flashcard;
import com.example.flashcardexam.repository.FirebaseRepository;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class MainActivity extends AppCompatActivity {
    private Button btnPsychology, btnProgramming, btnGeography, btnAddCards;
    private FirebaseRepository repository;
    private String selectedCategory = null;
    private TextView tvHint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Настройка Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        repository = new FirebaseRepository();

        btnPsychology = findViewById(R.id.btnPsychology);
        btnProgramming = findViewById(R.id.btnProgramming);
        btnGeography = findViewById(R.id.btnGeography);
        btnAddCards = findViewById(R.id.btnAddCards);
        tvHint = findViewById(R.id.tvHint);

        btnPsychology.setOnClickListener(v -> startExam(Category.PSYCHOLOGY));
        btnProgramming.setOnClickListener(v -> startExam(Category.PROGRAMMING));
        btnGeography.setOnClickListener(v -> startExam(Category.GEOGRAPHY));
        btnAddCards.setOnClickListener(v -> showAddCardDialog());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void startExam(Category category) {
        selectedCategory = category.getDisplayName();
        repository.getAllFlashcardsForExam(selectedCategory).addOnSuccessListener(cards -> {
            if (cards == null || cards.size() < 1) {
                Toast.makeText(this, "Сначала добавь карточки в эту категорию", Toast.LENGTH_SHORT).show();
                tvHint.setVisibility(View.VISIBLE);
            } else {
                tvHint.setVisibility(View.GONE);
                ExamActivity.start(this, selectedCategory);
            }
        });
    }

    private void showAddCardDialog() {
        String[] categories = {"Психология", "Программирование", "География"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Выбери категорию")
                .setItems(categories, (dialog, which) -> {
                    String cat = categories[which];
                    showAddCardForm(cat);
                }).show();
    }

    private void showAddCardForm(String category) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_card, null);
        EditText etQuestion = dialogView.findViewById(R.id.etQuestion);
        EditText etAnswer = dialogView.findViewById(R.id.etAnswer);

        new AlertDialog.Builder(this)
                .setTitle("Добавить карточку в " + category)
                .setView(dialogView)
                .setPositiveButton("Сохранить", (d, which) -> {
                    String q = etQuestion.getText().toString().trim();
                    String a = etAnswer.getText().toString().trim();
                    if (!q.isEmpty() && !a.isEmpty()) {
                        Flashcard card = new Flashcard(q, a, category);
                        repository.addFlashcard(card).addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Карточка добавлена", Toast.LENGTH_SHORT).show();
                        }).addOnFailureListener(e -> {
                            Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
                    } else {
                        Toast.makeText(this, "Заполни оба поля", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}