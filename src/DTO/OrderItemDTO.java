/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

import java.util.List;

public class OrderItemDTO {
    private String id;
    private String orderId;
    private String productId;
    private int qty;
    private double unitPrice;
    private double discount;
    private String productname;

    public OrderItemDTO() {}

    public OrderItemDTO(String orderId, String productId, int qty, double unitPrice) {
        this.orderId = orderId;
        this.productId = productId;
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.discount = 0;
    }

    public double getLineTotal() {
        return qty * unitPrice - discount;
    }

    // getter & setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getProductId() { return productId; }
    public void setproductId(String productId ) { this.productId = productId; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public String getProductName() {
        return productname;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setProductname(String productname) {
        this.productname = productname;
    }
}
