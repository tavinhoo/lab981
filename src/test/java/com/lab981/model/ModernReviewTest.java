package com.lab981.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ModernReviewTest {
    @Test void progressionAndReset(){
        var review=new ModernReviewSession();assertEquals(8,review.size());
        assertThrows(IllegalStateException.class,review::next);
        for(var question:ModernReviewSession.Question.values()){
            assertEquals(question,review.current());assertTrue(review.answer(question.correctOption()));review.next();
        }
        assertTrue(review.completed());assertEquals(8,review.score());review.reset();assertEquals(0,review.score());
        assertEquals(ModernReviewSession.Question.THRESHOLD,review.current());
    }
}
