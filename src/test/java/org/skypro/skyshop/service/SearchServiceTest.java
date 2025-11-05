package org.skypro.skyshop.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.model.article.Article;
import org.skypro.skyshop.model.product.Product;
import org.skypro.skyshop.model.product.TestProduct;
import org.skypro.skyshop.model.search.SearchResult;
import org.skypro.skyshop.model.search.Searchable;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SearchServiceTest {

    @Mock
    private StorageService storageService;

    @InjectMocks
    private SearchService searchService;

    private Product milkProduct;
    private Product breadProduct;
    private Article acerArticle;


    @BeforeEach
    void setUp() {

        milkProduct = new TestProduct("Молоко", 80, UUID.randomUUID());
        breadProduct = new TestProduct("Хлеб", 50, UUID.randomUUID());
        acerArticle = new Article("Acer", "Игровой ноутбук", UUID.randomUUID());
    }

    // Сценарий 1: Поиск когда StorageService пустой.
    @Test
    void whenStorageEmpty_thenReturnsEmptyList() {
        when(storageService.getAllSearchable()).thenReturn(Collections.emptyList());

        List<SearchResult> result = searchService.search("Молоко");

        assertTrue(result.isEmpty(), "Поиск в пустом хранилище должен вернуть пустой список");

        verify(storageService, times(1)).getAllSearchable();
    }

    // Сценарий 2: Поиск когда нет совпадений.
    @Test
    void whenNoMatches_thenReturnsEmptyList() {
        List<Searchable> allItems = Arrays.asList(milkProduct, breadProduct, acerArticle);
        when(storageService.getAllSearchable()).thenReturn(allItems);

        List<SearchResult> result = searchService.search("Компьютер");

        assertTrue(result.isEmpty(), "Нет результатов для несуществующего товара");

        verify(storageService, times(1)).getAllSearchable();
    }

    // Сценарий 3: Поиск существующего товара
    @Test
    void whenMatchingItemsExist_thenReturnsFilteredResults() {
        List<Searchable> allItems = Arrays.asList(milkProduct, breadProduct, acerArticle);
        when(storageService.getAllSearchable()).thenReturn(allItems);

        List<SearchResult> result = searchService.search("Мол");

        assertEquals(1, result.size(), "Должен найти один товар с Мол");
        assertFalse(result.isEmpty(), "Результат не должен быть пустым");

        SearchResult foundResult = result.get(0);
        assertEquals(milkProduct.getId().toString(), foundResult.getId());
        assertEquals(milkProduct.getSearchTerm(), foundResult.getName());

        verify(storageService, times(1)).getAllSearchable();
    }
}
