package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReviewSessionTest {
    @Test void scoringAndCompletion() {
        ReviewSession session = new ReviewSession();
        assertThrows(IllegalStateException.class, session::next);
        assertFalse(session.answer(0));
        assertThrows(IllegalStateException.class, () -> session.answer(1));
        session.next();
        while (!session.completed()) {
            assertTrue(session.answer(session.current().correctOption()));
            session.next();
        }
        assertEquals(8, session.size());
        assertEquals(7, session.score());
        assertThrows(IllegalStateException.class, session::current);
        session.reset();
        assertEquals(0, session.score());
        assertEquals(ReviewSession.Question.MEASUREMENT, session.current());
        assertFalse(session.answered());
        assertThrows(IllegalArgumentException.class, () -> session.answer(3));
    }
}
