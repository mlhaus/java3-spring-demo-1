package edu.kirkwood.service;

import edu.kirkwood.model.Shoe;
import edu.kirkwood.model.Tag;

/** What a result card shows for one shoe line. */
public record ShoeCard(Integer id, String name, String athleteName, String imageUrl, String badge,
                       String years, long modelCount) {

    static ShoeCard from(Shoe shoe) {
        return new ShoeCard(
                shoe.getId(),
                shoe.getName(),
                shoe.getAthlete().getFullName(),
                shoe.getFeaturedImageUrl(),
                badgeOf(shoe),
                YearRange.format(shoe.getFirstYear(), shoe.getLatestYear()),
                shoe.getModelCount());
    }

    /** The label of the tag on this shoe, or null when it has none. */
    static String badgeOf(Shoe shoe) {
        return shoe.getTags().stream().map(Tag::getLabel).findFirst().orElse(null);
    }
}
