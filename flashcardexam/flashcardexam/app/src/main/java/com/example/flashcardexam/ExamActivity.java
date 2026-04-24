package com.example.flashcardexam;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.flashcardexam.model.Flashcard;
import com.example.flashcardexam.model.ExamResult;

public class ExamActivity extends AppCompatActivity {
    private ExamViewModel viewModel;
    private TextView tvProgress, tvQuestion, tvWarning;
    private EditText etAnswer;
    private Button btnNext;
    private String category;

    public static void start(AppCompatActivity activity, String category) {
        Intent intent = new Intent(activity, ExamActivity.class);
        intent.putExtra("category", category);
        activity.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam);

        category = getIntent().getStringExtra("category");
        viewModel = new ViewModelProvider(this).get(ExamViewModel.class);

        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        etAnswer = findViewById(R.id.etAnswer);
        btnNext = findViewById(R.id.btnNext);
        tvWarning = findViewById(R.id.tvWarning);

        viewModel.loadExam(category);

        viewModel.getCurrentIndex().observe(this, index -> updateUI());
        viewModel.getExamFinished().observe(this, finished -> {
            if (finished) showResultDialog();
        });

        btnNext.setOnClickListener(v -> {
            String answer = etAnswer.getText().toString();
            if (answer.trim().isEmpty()) {
                tvWarning.setText("⚠️ Введи ответ перед тем, как продолжить");
                return;
            }
            viewModel.submitAnswer(answer);
            etAnswer.setText("");
            tvWarning.setText("⚠️ Нельзя подсмотреть ответы во время экзамена");
        });
    }

    private void updateUI() {
        Flashcard current = viewModel.getCurrentCard();
        Integer index = viewModel.getCurrentIndex().getValue();
        Integer total = viewModel.getShuffledQuestions().getValue() != null ?
                viewModel.getShuffledQuestions().getValue().size() : 0;

        if (current != null && index != null) {
            tvProgress.setText("Вопрос " + (index + 1) + " из " + total);
            tvQuestion.setText(current.getQuestion());
        }
    }

    private void showResultDialog() {
        ExamResult result = viewModel.getExamResult().getValue();
        if (result == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.fragment_result_dialog, null);
        TextView tvScore = dialogView.findViewById(R.id.tvScore);
        TextView tvWrongList = dialogView.findViewById(R.id.tvWrongList);
        Button btnRetry = dialogView.findViewById(R.id.btnRetry);

        tvScore.setText("Правильно: " + result.getCorrectCount() + " из " + result.getTotalCount());

        if (result.getWrongQuestions() != null && !result.getWrongQuestions().isEmpty()) {
            StringBuilder sb = new StringBuilder("❌ Ошибки в вопросах:\n\n");
            for (int i = 0; i < result.getWrongQuestions().size(); i++) {
                sb.append((i + 1)).append(". ").append(result.getWrongQuestions().get(i)).append("\n\n");
            }
            tvWrongList.setText(sb.toString());
            tvWrongList.setVisibility(View.VISIBLE);
        } else {
            tvWrongList.setText("🎉 Поздравляем! Нет ни одной ошибки!");
            tvWrongList.setVisibility(View.VISIBLE);
        }

        builder.setView(dialogView)
                .setCancelable(false);

        AlertDialog dialog = builder.create();
        btnRetry.setOnClickListener(v -> {
            viewModel.retryExam();
            dialog.dismiss();
        });
        dialog.show();
    }
}