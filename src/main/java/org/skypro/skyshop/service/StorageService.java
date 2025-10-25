package org.skypro.skyshop.service;

import org.skypro.skyshop.model.article.Article;
import org.skypro.skyshop.model.product.Product;
import org.skypro.skyshop.model.product.TestProduct;
import org.skypro.skyshop.model.search.Searchable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service

public class StorageService {

    private final Map<UUID, Product> productMap;
    private final Map<UUID, Article> articleMap;

    public StorageService() {
        this.productMap = new HashMap<>();
        this.articleMap = new HashMap<>();
        initializeTestData();
    }

    public StorageService(Map<UUID, Product> productMap, Map<UUID, Article> articleMap) {
        this.productMap = productMap;
        this.articleMap = articleMap;
    }

    private void initializeTestData() {
        initializeTestProducts();
        initializeTestArticles();
    }

    private void initializeTestProducts() {
        addProduct(new TestProduct("Молоко", 80, UUID.randomUUID()));
        addProduct(new TestProduct("Хлеб", 50, UUID.randomUUID()));
        addProduct(new TestProduct("Вода", 40, UUID.randomUUID()));
        addProduct(new TestProduct("Авокадо", 120, UUID.randomUUID()));
        addProduct(new TestProduct("Дыня", 300, UUID.randomUUID()));
    }

    private void addProduct(Product product) {
        productMap.put(product.getId(), product);
    }

    private void initializeTestArticles() {
        addArticle(new Article("Acer", "Игровой ноутбук", UUID.randomUUID()));
        addArticle(new Article("Plov", "Кулинария", UUID.randomUUID()));
    }

    private void addArticle(Article article) {
        articleMap.put(article.getId(), article);
    }


    public Collection<Article> getAllArticles() {
        return Collections.unmodifiableCollection(articleMap.values());
    }

    public Collection<Product> getAllProducts() {
        return Collections.unmodifiableCollection(productMap.values());
    }

    public Collection<Searchable> getAllSearchables() {
        List<Searchable> allSearchables = new ArrayList<>();

        allSearchables.addAll(productMap.values());
        allSearchables.addAll(articleMap.values());

        return Collections.unmodifiableCollection(allSearchables);
    }

    public Optional<Product> getProductById(UUID id) {
        return Optional.ofNullable(productMap.get(id));
    }
}
