package edu.kirkwood.service;

import java.util.List;
import java.util.stream.IntStream;

/**
 * The pagination row: the current page, the total, and a window of page numbers to show.
 *
 * @param current 1-based current page
 * @param total   total number of pages
 * @param numbers the page numbers to render, at most {@link #WINDOW} of them
 */
public record PageNav(int current, int total, List<Integer> numbers) {

    static final int WINDOW = 5;

    public static PageNav of(int current, int total) {
        int start = Math.max(1, Math.min(current - WINDOW / 2, total - WINDOW + 1));
        int end = Math.min(total, start + WINDOW - 1);
        return new PageNav(current, total, IntStream.rangeClosed(start, end).boxed().toList());
    }

    public boolean hasPrevious() {
        return current > 1;
    }

    public boolean hasNext() {
        return current < total;
    }
}
