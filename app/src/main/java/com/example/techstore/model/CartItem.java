package com.example.techstore.model;

/** Позиция корзины (таблица cart + данные товара). */
public class CartItem {
    public long id;
    public long productId;
    public String productName;
    public String categoryName;
    public double price;
    public int quantity;
    public int stock;

    public double getSum() {
        return price * quantity;
    }
}
