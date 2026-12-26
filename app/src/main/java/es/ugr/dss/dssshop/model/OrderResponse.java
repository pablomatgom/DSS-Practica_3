package es.ugr.dss.dssshop.model;

import java.util.List;

/**
 * Confirmación del servidor con lo que realmente se cobró, calculado con los precios reales.
 * */
public class OrderResponse {

    private String username;
    private double total;
    private List<Line> items;

    public String getUsername() {
        return username;
    }

    public double getTotal() {
        return total;
    }

    public List<Line> getItems() {
        return items;
    }

    /**
     * Una línea del recibo. Sus campos se rellenan al leer el JSON del servidor.
     * */
    public static class Line {
        private long productId;
        private String name;
        private int quantity;
        private double unitPrice;
        private double subtotal;

        public String getName() {
            return name;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getSubtotal() {
            return subtotal;
        }
    }
}
