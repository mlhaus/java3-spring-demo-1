package edu.kirkwood.service;

import java.util.Arrays;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;

/**
 * The sort orders a visitor may choose. User input is only ever matched against these constants,
 * so it never reaches the ORDER BY clause directly.
 */
public enum ShoeSort {

    LATEST("latest", Sort.by(Order.desc("latestYear"), Order.asc("name").ignoreCase(), Order.asc("id"))),
    OLDEST("oldest", Sort.by(Order.asc("firstYear"), Order.asc("name").ignoreCase(), Order.asc("id"))),
    AZ("az", Sort.by(Order.asc("name").ignoreCase(), Order.asc("id"))),
    ZA("za", Sort.by(Order.desc("name").ignoreCase(), Order.asc("id")));

    private final String param;
    private final Sort sort;

    ShoeSort(String param, Sort sort) {
        this.param = param;
        this.sort = sort;
    }

    /** The value used in the {@code sort} query parameter. */
    public String param() {
        return param;
    }

    public Sort toSort() {
        return sort;
    }

    /** Returns the matching sort order, or {@link #LATEST} for anything unrecognised. */
    public static ShoeSort from(String value) {
        return Arrays.stream(values())
                .filter(s -> s.param.equalsIgnoreCase(value))
                .findFirst()
                .orElse(LATEST);
    }
}
