package edu.kirkwood.service;

/** Formats the span of years a shoe line covers, as shown on cards and the detail view. */
final class YearRange {

    private YearRange() {
    }

    /** "2019—2025", a single year when both are equal, or an empty string when unknown. */
    static String format(Integer first, Integer last) {
        if (first == null) {
            return "";
        }
        return first.equals(last) ? first.toString() : first + "—" + last;
    }
}
