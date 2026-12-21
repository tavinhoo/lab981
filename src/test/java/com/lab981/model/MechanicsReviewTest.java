package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MechanicsReviewTest {
    @Test void completeAndResetMechanicsReview() {
        var session = new MechanicsReviewSession();
        assertEquals(9, session.size());
        assertThrows(IllegalStateException.class, session::next);
        for (var question : MechanicsReviewSession.Question.values()) {
            assertEquals(question, session.current());
            assertTrue(session.answer(question.correctOption()));
            assertThrows(IllegalStateException.class, () -> session.answer(0));
            session.next();
        }
        assertTrue(session.completed());
        assertEquals(9, session.score());
        session.reset();
        assertEquals(0, session.score());
        assertEquals(MechanicsReviewSession.Question.FORCE, session.current());
    }
}
