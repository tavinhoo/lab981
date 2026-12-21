package com.lab981.model;

import java.util.List;

/** Shared first-attempt scoring for guided lesson reviews. */
public class QuizSession<Q extends QuizSession.Question> {
    public interface Question {
        String key();
        int correctOption();
    }

    private final List<Q> questions;
    private int index;
    private int score;
    private boolean answered;

    protected QuizSession(List<Q> questions) {
        this.questions = List.copyOf(questions);
    }

    public Q current() {
        if (completed()) throw new IllegalStateException("review complete");
        return questions.get(index);
    }

    public int index() { return index; }
    public int size() { return questions.size(); }
    public int score() { return score; }
    public boolean answered() { return answered; }
    public boolean completed() { return index == size(); }

    public boolean answer(int option) {
        if (answered || completed()) throw new IllegalStateException("answer unavailable");
        if (option < 0 || option > 2) throw new IllegalArgumentException("range");
        answered = true;
        boolean correct = current().correctOption() == option;
        if (correct) score++;
        return correct;
    }

    public void next() {
        if (!answered || completed()) throw new IllegalStateException("answer required");
        answered = false;
        index++;
    }

    public void reset() {
        index = 0;
        score = 0;
        answered = false;
    }
}
