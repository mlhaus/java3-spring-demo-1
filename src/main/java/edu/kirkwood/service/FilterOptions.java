package edu.kirkwood.java3springdemolp.service;

import java.util.List;

/** The choices offered by the Decade, League and Tag dropdowns. */
public record FilterOptions(List<Integer> decades, List<String> leagues, List<String> tags) {
}
