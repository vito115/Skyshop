package org.skypro.skyshop.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skypro.skyshop.exception.NoSuchProductException;
import org.skypro.skyshop.model.basket.BasketItem;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.skypro.skyshop.model.product.Product;
import org.skypro.skyshop.model.product.TestProduct;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BasketServiceTest {

    @Mock
    private StorageService storageService;

    @Mock
    private ProductBasket basket;

    @InjectMocks
    private BasketService basketService;

    private Product milkProduct;
    private Product breadProduct;
    private UUID milkId;
    private UUID breadId;
    private UUID nonExistentId;

    @BeforeEach
    void setUp() {
        milkId = UUID.randomUUID();
        breadId = UUID.randomUUID();
        nonExistentId = UUID.randomUUID();

        milkProduct = new TestProduct("Молоко", 80, milkId);
        breadProduct = new TestProduct("Хлеб", 50, breadId);
    }

    //Сценарий 1: Добавление несуществующего товара в корзину приводит к выбросу исключения
    @Test
    void whenAddNonExistentProduct_thenThrowsNoSuchProductException() {
        when(storageService.getProductById(nonExistentId)).thenReturn(Optional.empty());

        NoSuchProductException exception = assertThrows(NoSuchProductException.class,
                () -> basketService.addProductToBasket(nonExistentId));

        assertEquals("Продукта с id " + nonExistentId + " не существует", exception.getMessage());
        verify(storageService, times(1)).getProductById(nonExistentId);
        verify(basket, never()).addProduct(any(UUID.class));
    }

    //Сценарий 2: Добавление существующего товара вызывает метод addProduct у мока ProductBasket
    @Test
    void whenAddExistingProduct_thenCallsAddProductOnBasket() {
        when(storageService.getProductById(milkId)).thenReturn(Optional.of(milkProduct));

        Optional<Product> result = basketService.addProductToBasket(milkId);

        assertTrue(result.isPresent(), "Должен вернуть существующий продукт");
        assertEquals(milkProduct, result.get(), "Должен вернуть правильный продукт");
        verify(basket, times(1)).addProduct(milkId);
        verify(storageService, times(1)).getProductById(milkId);
    }

    // Сценарий 3: Метод getUserBasket возвращает пустую корзину, если ProductBasket пуст
    @Test
    void whenBasketEmpty_thenReturnsEmptyUserBasket() {
        when(basket.getProducts()).thenReturn(Collections.emptyMap());

        UserBasket result = basketService.getUserBasket();

        assertNotNull(result, "Корзина не должна быть null");
        assertTrue(result.getItems().isEmpty(), "Корзина должна быть пустой");
        verify(basket, times(1)).getProducts();
        verify(storageService, never()).getProductById(any(UUID.class));
    }

    // Сценарий 4: Метод getUserBasket возвращает подходящую корзину, если в ProductBasket есть товары
    @Test
    void whenBasketHasProducts_thenReturnsCorrectUserBasket() {
        Map<UUID, Integer> basketProducts = Map.of(
                milkId, 2,
                breadId, 1
        );

        when(basket.getProducts()).thenReturn(basketProducts);
        when(storageService.getProductById(milkId)).thenReturn(Optional.of(milkProduct));
        when(storageService.getProductById(breadId)).thenReturn(Optional.of(breadProduct));

        UserBasket result = basketService.getUserBasket();

        assertNotNull(result, "Корзина не должна быть Null");
        assertEquals(2, result.getItems().size(), "Должно быть 2 товара в корзине");

        List<BasketItem> items = result.getItems();

        BasketItem milkItem = items.stream()
                .filter(item -> item.getProduct().equals(milkProduct))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Молоко должно быть в корзине"));
        assertEquals(2, milkItem.getQuantity(), "Молоко должно быть в количестве 2");

        BasketItem breadItem = items.stream()
                .filter(item -> item.getProduct().equals(breadProduct))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Хлеб должен быть в корзине"));
        assertEquals(1, breadItem.getQuantity(), "Хлеб должен быть в количестве 1");

        verify(basket, times(1)).getProducts();
        verify(storageService, times(1)).getProductById(milkId);
        verify(storageService, times(1)).getProductById(breadId);
    }

}
