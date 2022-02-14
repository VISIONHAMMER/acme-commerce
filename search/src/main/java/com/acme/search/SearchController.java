package com.acme.search;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class SearchController {

    static final int MIN_TERM_LENGTH = 2;
    static final int MAX_TERM_LENGTH = 50;

    private final SearchRepository repository;

    public SearchController(SearchRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/search")
    public List<SearchResult> search(@RequestParam("q") String query) {
        String term = query.strip();
        if (term.length() < MIN_TERM_LENGTH || term.length() > MAX_TERM_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "q must have between " + MIN_TERM_LENGTH + " and " + MAX_TERM_LENGTH + " characters");
        }
        return repository.search(term);
    }
}
