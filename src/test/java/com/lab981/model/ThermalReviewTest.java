package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ThermalReviewTest {
    @Test void progressionAndReset() {
        var session=new ThermalReviewSession();
        assertEquals(9,session.size());
        assertThrows(IllegalStateException.class,session::next);
        for(var question:ThermalReviewSession.Question.values()) {
            assertEquals(question,session.current());
            assertTrue(session.answer(question.correctOption()));
            session.next();
        }
        assertTrue(session.completed());
        assertEquals(9,session.score());
        session.reset();
        assertEquals(0,session.score());
        assertEquals(ThermalReviewSession.Question.MIX,session.current());
    }
}
