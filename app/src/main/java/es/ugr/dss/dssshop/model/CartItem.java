package es.ugr.dss.dssshop.model;

/** Una línea del carrito, con un producto y las unidades que se han elegido. */
public class CartItem {
    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /** Precio del producto multiplicado por la cantidad. */
    public double getSubtotal() {
        return product.getPrice() * quantity;
    }
}
