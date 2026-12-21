package com.lab981.model;

import java.util.List;

public final class ThermalReviewSession extends QuizSession<ThermalReviewSession.Question> {
    public enum Question implements QuizSession.Question {
        MIX("mix",1), MELT("melt",0), GAS("gas",2), ENGINE("engine",1), PENDULUM("pendulum",0),
        WAVE("wave",2), ECHO("echo",1), REFRACTION("refraction",0), LENS("lens",2);
        private final String key;
        private final int correctOption;
        Question(String key,int correctOption) { this.key=key;this.correctOption=correctOption; }
        public String key(){return key;}
        public int correctOption(){return correctOption;}
    }
    public ThermalReviewSession(){super(List.of(Question.values()));}
}
