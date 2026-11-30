package edu.kirkwood.service;

import edu.kirkwood.java3springdemolp.service.FilterOptions;
import edu.kirkwood.model.League;
import edu.kirkwood.model.Shoe;
import edu.kirkwood.model.ShoeModel;
import edu.kirkwood.model.Tag;
import edu.kirkwood.repository.LeagueRepository;
import edu.kirkwood.repository.ShoeModelRepository;
import edu.kirkwood.repository.ShoeRepository;
import edu.kirkwood.repository.TagRepository;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Read-only queries behind the results page and the detail view. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShoeService {

    private final ShoeRepository shoes;
    private final ShoeModelRepository models;
    private final LeagueRepository leagues;
    private final TagRepository tags;

    public static final int PAGE_SIZE = 12;

    /**
     * Runs a search. A page number past the end returns the last page instead of an empty one.
     */
    public Page<ShoeCard> search(ShoeSearchCriteria criteria) {
        Specification<Shoe> spec = ShoeSpecifications.from(criteria);
        Page<Shoe> page = shoes.findAll(spec, pageRequest(criteria, criteria.page()));
        if (page.getTotalPages() > 0 && criteria.page() > page.getTotalPages()) {
            page = shoes.findAll(spec, pageRequest(criteria, page.getTotalPages()));
        }
        return page.map(ShoeCard::from);
    }

    private static PageRequest pageRequest(ShoeSearchCriteria criteria, int page) {
        return PageRequest.of(page - 1, PAGE_SIZE, criteria.sort().toSort());
    }

    public FilterOptions filterOptions() {
        return new FilterOptions(
                models.findDecades(),
                leagues.findAllByOrderByAbbreviationAsc().stream().map(League::getAbbreviation).toList(),
                tags.findAllByOrderByLabelAsc().stream().map(Tag::getLabel).toList());
    }
}