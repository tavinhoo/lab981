package com.lab981.model;

import java.util.List;

public final class ModernReviewSession extends QuizSession<ModernReviewSession.Question> {
    public enum Question implements QuizSession.Question {
        THRESHOLD("threshold",1),INTENSITY("intensity",0),FLUX("flux",2),SPECTRUM("spectrum",1),ABSORPTION("absorption",0),
        CLOCK("clock",2),DECAY("decay",1),RANDOM("random",0);
        private final String key;
        private final int correctOption;
        Question(String key,int correctOption){this.key=key;this.correctOption=correctOption;}
        public String key(){return key;}
        public int correctOption(){return correctOption;}
    }
    public ModernReviewSession(){super(List.of(Question.values()));}
}
