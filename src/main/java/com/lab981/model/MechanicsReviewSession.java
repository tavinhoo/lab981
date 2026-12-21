package com.lab981.model;

import java.util.List;

public final class MechanicsReviewSession extends QuizSession<MechanicsReviewSession.Question> {
    public enum Question implements QuizSession.Question {
        FORCE("force", 1), FRICTION("friction", 0), LEVER("lever", 2),
        WORK("work", 1), IMPULSE("impulse", 0), COLLISION("collision", 2),
        GRAVITY("gravity", 1), FLOAT("float", 0), PRESSURE("pressure", 2);

        private final String key;
        private final int correctOption;

        Question(String key, int correctOption) {
            this.key = key;
            this.correctOption = correctOption;
        }

        public String key() { return key; }
        public int correctOption() { return correctOption; }
    }

    public MechanicsReviewSession() { super(List.of(Question.values())); }
}
