package com.lab981.model;

import java.util.List;

/** One attempt per question; an answer must be checked before advancing. */
public final class ReviewSession {
    public enum Question {
        MEASUREMENT("measurement", 1), WALK("walk", 2), REFERENCE("reference", 0),
        UNIFORM("uniform", 1), ACCELERATION("acceleration", 2), VERTICAL("vertical", 0),
        PROJECTILE("projectile", 2), CIRCULAR("circular", 1);

        private final String key;
        private final int correctOption;
        Question(String key, int correctOption) {
            this.key = key;
            this.correctOption = correctOption;
        }
        public String key() { return key; }
        public int correctOption() { return correctOption; }
    }

    private final List<Question> questions = List.of(Question.values());
    private int index;
    private int score;
    private boolean answered;

    public Question current() {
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
