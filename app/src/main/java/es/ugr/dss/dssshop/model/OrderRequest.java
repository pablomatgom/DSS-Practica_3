package es.ugr.dss.dssshop.model;

import java.util.List;

/**
 * Pedido que se envía a POST /api/orders. Solo lleva ids y cantidades, porque los
 * precios no se envían y el servidor los lee de su base de datos.
 *
 * El JSON es una lista items, y cada línea tiene productId y quantity.
 */
public class OrderRequest {

    private final List<Line> items;

    public OrderRequest(List<Line> items) {
        this.items = items;
    }

    /**
     * Una línea del pedido, con el id del producto y la cantidad.
     * */
    public static class Line {
        private final long productId;
        private final int quantity;

        public Line(long productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
}
