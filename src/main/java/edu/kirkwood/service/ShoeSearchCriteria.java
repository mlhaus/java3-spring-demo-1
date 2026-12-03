package edu.kirkwood.service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * A validated search request. Build it with {@link #of}, which turns raw query-string values into
 * safe ones and falls back to defaults instead of failing.
 *
 * @param q      search text, or null
 * @param decade first year of a decade (1990, 2000, ...), or null
 * @param league league abbreviation, or null
 * @param tag    tag label, or null
 * @param sort   sort order, never null
 * @param page   1-based page number, at least 1
 */
public record ShoeSearchCriteria(String q, Integer decade, String league, String tag, ShoeSort sort, int page) {

    static final int MAX_QUERY_LENGTH = 100;

    public static ShoeSearchCriteria of(String q, String decade, String league, String tag, String sort,
                                        String page) {
        String text = clean(q);
        if (text != null && text.length() > MAX_QUERY_LENGTH) {
            text = text.substring(0, MAX_QUERY_LENGTH).trim();
        }
        Integer year = parse(decade);
        Integer pageNumber = parse(page);
        return new ShoeSearchCriteria(
                text,
                year == null ? null : Math.floorDiv(year, 10) * 10,
                clean(league),
                clean(tag),
                ShoeSort.from(sort),
                pageNumber == null || pageNumber < 1 ? 1 : pageNumber);
    }

    /** The same search on another page. */
    public ShoeSearchCriteria withPage(int newPage) {
        return new ShoeSearchCriteria(q, decade, league, tag, sort, newPage);
    }

    /** A link to the given page of this search, leaving out parameters that are at their default. */
    public String urlForPage(int targetPage) {
        List<String> params = new ArrayList<>();
        add(params, "q", q);
        add(params, "decade", decade);
        add(params, "league", league);
        add(params, "tag", tag);
        add(params, "sort", sort == ShoeSort.LATEST ? null : sort.param());
        add(params, "page", targetPage > 1 ? targetPage : null);
        return params.isEmpty() ? "/shoes" : "/shoes?" + String.join("&", params);
    }

    private static void add(List<String> params, String name, Object value) {
        if (value != null) {
            params.add(name + "=" + URLEncoder.encode(value.toString(), StandardCharsets.UTF_8));
        }
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static Integer parse(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
