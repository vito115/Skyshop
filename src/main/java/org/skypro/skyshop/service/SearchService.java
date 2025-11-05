package org.skypro.skyshop.service;

import org.skypro.skyshop.model.search.SearchResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service

public class SearchService {

    private final StorageService storageService;

    public SearchService(StorageService storageService) {
        this.storageService = storageService;
    }

    public List<SearchResult> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return storageService.getAllSearchable().stream()
                    .map(SearchResult::fromSearchable)
                    .collect(Collectors.toList());
        }

        String lowerCaseQuery = query.toLowerCase().trim();

        return storageService.getAllSearchable().stream()
                .filter(item -> {
                    String searchTerm = item.getSearchTerm();
                    return searchTerm != null &&
                            searchTerm.toLowerCase().contains(lowerCaseQuery);
                })
                .map(SearchResult::fromSearchable)
                .collect(Collectors.toList());
    }
}
