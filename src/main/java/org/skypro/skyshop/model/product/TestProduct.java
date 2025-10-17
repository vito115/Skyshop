package org.skypro.skyshop.model.product;

import java.util.UUID;


public class TestProduct extends Product {

    private int price;

    public TestProduct(String name, int price, UUID uuid) {
        super(name, uuid);
        this.price = price;
    }

    @Override
    public double getPrice() {
        return price;
    }

    @Override
    public boolean isSpecial() {
        return false;
    }
}
