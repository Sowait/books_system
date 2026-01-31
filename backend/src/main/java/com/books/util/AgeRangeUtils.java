package com.books.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AgeRangeUtils {
    private static final Pattern NUMBER_PATTERN = Pattern.compile("\\d+");

    private AgeRangeUtils() {
    }

    public static int[] parseRange(String ageRange) {
        if (ageRange == null) return null;
        String s = ageRange.trim();
        if (s.isEmpty()) return null;

        Matcher matcher = NUMBER_PATTERN.matcher(s);
        List<Integer> nums = new ArrayList<>();
        while (matcher.find()) {
            nums.add(Integer.parseInt(matcher.group()));
        }

        if (nums.isEmpty()) return null;
        if (nums.size() == 1) {
            int v = nums.get(0);
            return new int[]{v, v};
        }

        int a = nums.get(0);
        int b = nums.get(1);
        return new int[]{Math.min(a, b), Math.max(a, b)};
    }

    public static double matchScore(String userAgeRange, String bookAgeRange) {
        int[] u = parseRange(userAgeRange);
        int[] b = parseRange(bookAgeRange);
        if (u == null || b == null) return 0.5;

        int uMin = u[0];
        int uMax = u[1];
        int bMin = b[0];
        int bMax = b[1];

        int overlap = Math.max(0, Math.min(uMax, bMax) - Math.max(uMin, bMin) + 1);
        if (overlap > 0) {
            int union = Math.max(uMax, bMax) - Math.min(uMin, bMin) + 1;
            double jaccard = union > 0 ? overlap / (double) union : 1.0;
            double score = 0.15 + 0.85 * jaccard;
            return clamp01(score);
        }

        int gap;
        if (uMax < bMin) {
            gap = bMin - uMax;
        } else if (bMax < uMin) {
            gap = uMin - bMax;
        } else {
            gap = 0;
        }

        if (gap == 1) return 0.18;
        if (gap == 2) return 0.08;
        return 0.0;
    }

    private static double clamp01(double v) {
        if (v < 0.0) return 0.0;
        if (v > 1.0) return 1.0;
        return v;
    }
}

