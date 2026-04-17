package com.hapi.project_groove.model;

import androidx.fragment.app.FragmentActivity;

import java.util.ArrayList;

public class Product {

    private String itemId;
    private String title;
    private String artistName;
    private String quantity;
    private String price;

    public Product(String itemId, String title, String artistName, String quantity, String price) {
        this.itemId = itemId;
        this.title = title;
        this.artistName = artistName;
        this.quantity = quantity;
        this.price = price;
    }


    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtistName() {
        return artistName;
    }

    public void setArtistName(String artistName) {
        this.artistName = artistName;
    }

    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }
}
