package com.lab981.model;

import java.util.List;

/** One attempt per question; an answer must be checked before advancing. */
public final class ReviewSession extends QuizSession<ReviewSession.Question> {
    public enum Question implements QuizSession.Question {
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

    public ReviewSession() { super(List.of(Question.values())); }
}
