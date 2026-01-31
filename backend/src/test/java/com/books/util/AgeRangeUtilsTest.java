package com.books.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class AgeRangeUtilsTest {
    @Test
    void parseRangeShouldHandleChineseSuffix() {
        int[] r = AgeRangeUtils.parseRange("6-8岁");
        Assertions.assertArrayEquals(new int[]{6, 8}, r);
    }

    @Test
    void matchScoreShouldBeHighWhenOverlap() {
        double score = AgeRangeUtils.matchScore("6-8岁", "7-9岁");
        Assertions.assertTrue(score > 0.4);
    }

    @Test
    void matchScoreShouldBeZeroWhenFar() {
        double score = AgeRangeUtils.matchScore("3-5岁", "13-15岁");
        Assertions.assertEquals(0.0, score, 1e-9);
    }

    @Test
    void matchScoreShouldBeNeutralWhenMissing() {
        double score = AgeRangeUtils.matchScore(null, "6-8岁");
        Assertions.assertEquals(0.5, score, 1e-9);
    }
}

