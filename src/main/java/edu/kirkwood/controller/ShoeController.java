package edu.kirkwood.web;

import edu.kirkwood.service.PageNav;
import edu.kirkwood.service.ShoeCard;
import edu.kirkwood.service.ShoeSearchCriteria;
import edu.kirkwood.service.ShoeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class ShoeController {

    private final ShoeService shoeService;

    /** The results page. Every parameter is optional and invalid values fall back to defaults. */
    @GetMapping("/shoes")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String decade,
                       @RequestParam(required = false) String league,
                       @RequestParam(required = false) String tag,
                       @RequestParam(required = false) String sort,
                       @RequestParam(required = false) String page,
                       Model model) {
        ShoeSearchCriteria requested = ShoeSearchCriteria.of(q, decade, league, tag, sort, page);
        Page<ShoeCard> results = shoeService.search(requested);
        // The service may have moved us back to the last page, so link from the page actually shown.
        ShoeSearchCriteria criteria = requested.withPage(results.getNumber() + 1);

        model.addAttribute("criteria", criteria);
        model.addAttribute("cards", results.getContent());
        model.addAttribute("total", results.getTotalElements());
        model.addAttribute("nav", PageNav.of(criteria.page(), results.getTotalPages()));
        model.addAttribute("options", shoeService.filterOptions());
        return "shoes/list";
    }
}