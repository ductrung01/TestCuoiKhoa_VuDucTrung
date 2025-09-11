package com.bookshop.model;

import java.util.ArrayList;
import java.util.List;

public class Order {
    public enum Status { NEW, COMPLETED, CANCELED }

    private Long id;
    private User user;
    private List<CartItem> items = new ArrayList<>();
    private Status status = Status.NEW;

    public Order() {}

    public Order(Long id, User user, List<CartItem> items, Status status) {
        this.id = id;
        this.user = user;
        if (items != null) this.items = items;
        if (status != null) this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
