package pojos.ecommerce;

import java.util.List;

public class OrderRequest {
    private List<OrderDetail> orders;

    public List<OrderDetail> getOrders() { return orders; }
    public void setOrders(List<OrderDetail> orders) { this.orders = orders; }
}