package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ElectromagnetismReviewTest {
    @Test void completeAndReset(){
        var session=new ElectromagnetismReviewSession();
        assertEquals(9,session.size());
        assertThrows(IllegalStateException.class,session::next);
        for(var question:ElectromagnetismReviewSession.Question.values()){
            assertEquals(question,session.current());assertTrue(session.answer(question.correctOption()));session.next();
        }
        assertTrue(session.completed());assertEquals(9,session.score());
        session.reset();assertEquals(0,session.score());assertEquals(ElectromagnetismReviewSession.Question.COULOMB,session.current());
    }
}
