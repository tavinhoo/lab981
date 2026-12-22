package com.lab981.model;

import java.util.List;

public final class ElectromagnetismReviewSession extends QuizSession<ElectromagnetismReviewSession.Question> {
    public enum Question implements QuizSession.Question {
        COULOMB("coulomb",1),FIELD("field",0),OHM("ohm",2),SERIES("series",1),PARALLEL("parallel",0),
        MAGNET("magnet",2),INDUCTION("induction",1),OPEN("open",0),TRANSFORMER("transformer",2);
        private final String key;
        private final int correctOption;
        Question(String key,int correctOption){this.key=key;this.correctOption=correctOption;}
        public String key(){return key;}
        public int correctOption(){return correctOption;}
    }
    public ElectromagnetismReviewSession(){super(List.of(Question.values()));}
}
