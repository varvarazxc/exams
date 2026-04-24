package com.example.flashcardexam;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.example.flashcardexam.model.Flashcard;
import com.example.flashcardexam.model.ExamResult;
import com.example.flashcardexam.repository.FirebaseRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExamViewModel extends AndroidViewModel {
    private final FirebaseRepository repository;
    private final MutableLiveData<List<Flashcard>> allCards = new MutableLiveData<>();
    private final MutableLiveData<List<Flashcard>> shuffledQuestions = new MutableLiveData<>();
    private final MutableLiveData<Integer> currentIndex = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> correctCount = new MutableLiveData<>(0);
    private final MutableLiveData<Map<String, String>> userAnswers = new MutableLiveData<>(new HashMap<>());
    private final MutableLiveData<Boolean> examFinished = new MutableLiveData<>(false);
    private final MutableLiveData<ExamResult> examResult = new MutableLiveData<>();

    private String currentCategory;

    public ExamViewModel(@NonNull Application application) {
        super(application);
        repository = new FirebaseRepository();
    }

    public void loadExam(String category) {
        currentCategory = category;
        repository.getAllFlashcardsForExam(category).addOnSuccessListener(cards -> {
            allCards.setValue(cards);
            List<Flashcard> shuffled = new ArrayList<>(cards);
            Collections.shuffle(shuffled);
            shuffledQuestions.setValue(shuffled);
            currentIndex.setValue(0);
            correctCount.setValue(0);
            userAnswers.setValue(new HashMap<>());
            examFinished.setValue(false);
        });
    }

    public Flashcard getCurrentCard() {
        List<Flashcard> list = shuffledQuestions.getValue();
        Integer index = currentIndex.getValue();
        if (list != null && index != null && index < list.size()) {
            return list.get(index);
        }
        return null;
    }

    public void submitAnswer(String userAnswer) {
        Flashcard current = getCurrentCard();
        if (current == null) return;

        String trimmedAnswer = userAnswer != null ? userAnswer.trim().toLowerCase() : "";
        boolean isCorrect = trimmedAnswer.equals(current.getAnswer().trim().toLowerCase());

        Map<String, String> answers = new HashMap<>(userAnswers.getValue());
        answers.put(current.getQuestion(), userAnswer);
        userAnswers.setValue(answers);

        if (isCorrect) {
            Integer currentCorrect = correctCount.getValue();
            correctCount.setValue((currentCorrect != null ? currentCorrect : 0) + 1);
        }

        Integer index = currentIndex.getValue();
        List<Flashcard> list = shuffledQuestions.getValue();
        if (index != null && list != null && index + 1 < list.size()) {
            currentIndex.setValue(index + 1);
        } else {
            finishExam();
        }
    }

    private void finishExam() {
        examFinished.setValue(true);
        List<String> wrongQuestions = new ArrayList<>();
        List<Flashcard> list = shuffledQuestions.getValue();
        Map<String, String> answers = userAnswers.getValue();

        if (list != null && answers != null) {
            for (Flashcard card : list) {
                String userAns = answers.get(card.getQuestion());
                if (userAns == null || !userAns.trim().toLowerCase().equals(card.getAnswer().trim().toLowerCase())) {
                    wrongQuestions.add(card.getQuestion());
                }
            }
        }

        int total = (list != null) ? list.size() : 0;
        int correct = correctCount.getValue() != null ? correctCount.getValue() : 0;

        ExamResult result = new ExamResult();
        result.setCategory(currentCategory);
        result.setCorrectCount(correct);
        result.setTotalCount(total);
        result.setWrongQuestions(wrongQuestions);

        examResult.setValue(result);
        repository.saveExamResult(result);
    }

    public MutableLiveData<Integer> getCurrentIndex() { return currentIndex; }
    public MutableLiveData<Integer> getCorrectCount() { return correctCount; }
    public MutableLiveData<Boolean> getExamFinished() { return examFinished; }
    public MutableLiveData<ExamResult> getExamResult() { return examResult; }
    public MutableLiveData<List<Flashcard>> getShuffledQuestions() { return shuffledQuestions; }

    public void retryExam() {
        loadExam(currentCategory);
    }
}