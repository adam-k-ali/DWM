package com.adamkali.dwm.guide;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits a wrapped topic body into two-page spreads. Topics with a recipe pass 0 right rows, because the
 * recipe fills the right page.
 */
@Environment(EnvType.CLIENT)
public final class FieldGuideBodyPaginator {
    private FieldGuideBodyPaginator() {
    }

    /**
     * Lines {@code start..start+left} go on the left page and the next {@code right} lines on the right page.
     */
    public record Spread(int start, int left, int right) {
        public int end() {
            return start + left + right;
        }
    }

    public static List<Spread> paginate(int lineCount, int leftRows, int rightRows) {
        int leftMax = Math.max(1, leftRows);
        int rightMax = Math.max(0, rightRows);
        int lines = Math.max(0, lineCount);
        List<Spread> spreads = new ArrayList<>();
        int start = 0;
        do {
            int left = Math.min(leftMax, lines - start);
            int right = Math.min(rightMax, lines - start - left);
            spreads.add(new Spread(start, left, right));
            start += left + right;
        } while (start < lines);
        return List.copyOf(spreads);
    }
}
