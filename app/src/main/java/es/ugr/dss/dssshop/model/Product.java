package es.ugr.dss.dssshop.model;

/**
 * Producto de la tienda, tal y como lo envía y lo recibe el servidor de la Práctica 1.
 * */
public class Product {
    private Long id;

    private String name;

    private double price;

    private int stock;

    // Dirección de la imagen, o null si el producto no tiene
    private String imageUrl;

    /**
     * Para crear un producto nuevo, sin id, porque lo asigna el servidor.
     * */
    public Product(String name, double price, int stock, String imageUrl) {
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.imageUrl = imageUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getStock() {
        return stock;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }
}
