package edu.kirkwood.service;

import edu.kirkwood.model.Shoe;
import edu.kirkwood.model.ShoeModel;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/** Builds the WHERE clause for a shoe search, one condition per criterion that is present. */
public final class ShoeSpecifications {

    private static final char ESCAPE = '\\';

    private ShoeSpecifications() {
    }

    public static Specification<Shoe> from(ShoeSearchCriteria criteria) {
        List<Specification<Shoe>> specs = new ArrayList<>();
        if (criteria.q() != null) {
            specs.add(matchesText(criteria.q()));
        }
        if (criteria.decade() != null) {
            specs.add(hasModelInDecade(criteria.decade()));
        }
        if (criteria.league() != null) {
            specs.add(inLeague(criteria.league()));
        }
        if (criteria.tag() != null) {
            specs.add(hasTag(criteria.tag()));
        }
        return Specification.allOf(specs);
    }

    /** Case-insensitive "contains" on shoe name, athlete name or brand name. */
    static Specification<Shoe> matchesText(String text) {
        String pattern = "%" + escapeLike(text.toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), pattern, ESCAPE),
                cb.like(cb.lower(root.get("athlete").get("fullName")), pattern, ESCAPE),
                cb.like(cb.lower(root.get("brand").get("name")), pattern, ESCAPE));
    }

    /** The line has at least one model released between {@code decade} and {@code decade + 9}. */
    static Specification<Shoe> hasModelInDecade(int decade) {
        return (root, query, cb) -> {
            Subquery<Integer> models = query.subquery(Integer.class);
            Root<ShoeModel> model = models.from(ShoeModel.class);
            models.select(model.get("id")).where(
                    cb.equal(model.get("shoe"), root),
                    cb.between(model.get("releaseYear"), decade, decade + 9));
            return cb.exists(models);
        };
    }

    static Specification<Shoe> inLeague(String abbreviation) {
        return (root, query, cb) ->
                cb.equal(cb.upper(root.get("athlete").get("league").get("abbreviation")),
                        abbreviation.toUpperCase(Locale.ROOT));
    }

    static Specification<Shoe> hasTag(String label) {
        return (root, query, cb) ->
                cb.equal(cb.lower(root.join("tags").get("label")), label.toLowerCase(Locale.ROOT));
    }

    /** Makes the LIKE wildcards in user input match literally. */
    static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
