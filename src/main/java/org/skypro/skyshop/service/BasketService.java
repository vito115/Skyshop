package org.skypro.skyshop.service;

import org.skypro.skyshop.exception.NoSuchProductException;
import org.skypro.skyshop.model.basket.BasketItem;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.skypro.skyshop.model.product.Product;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service

public class BasketService {

    private final ProductBasket basket;
    private final StorageService storageService;

    public BasketService(ProductBasket basket, StorageService storageService) {
        this.basket = basket;
        this.storageService = storageService;
    }

    public Optional<Product> addProductToBasket(UUID id) {
        Optional<Product> product = storageService.getProductById(id);

        if (product.isEmpty()) {
            throw new NoSuchProductException("Продукта с id: " + id + " не существует");
        }
        basket.addProduct(id);
        return product;
    }

    public UserBasket getUserBasket() {
        Map<UUID, Integer> basketProducts = basket.getProducts();

        List<BasketItem> basketItems = basketProducts.entrySet().stream()
                .map(entry ->{
                    UUID productId = entry.getKey();
                    Integer quantity = entry.getValue();

                    Optional<Product> productOpt = storageService.getProductById(productId);

                    return productOpt.map(product -> new BasketItem(product, quantity));
                })
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        return new UserBasket(basketItems);
    }
}
