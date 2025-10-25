package org.skypro.skyshop.model.basket;

import java.util.Collections;
import java.util.List;

public final class UserBasket {

    private final List<BasketItem> items;
    private final double total;

    public UserBasket(List<BasketItem> items) {
        this.items = Collections.unmodifiableList(List.copyOf(items));
        this.total = calculateTotal();
    }

    public List<BasketItem> getItems() {
        return items;
    }

    public double getTotal() {
        return total;
    }

    private double calculateTotal() {
        return items.stream()
                .mapToDouble(item -> item.product.getPrice() * item.getQuantity())
                .sum();
    }


}
