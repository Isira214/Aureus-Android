package lk.somethingelse.aureus.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    private String ordertId;
    private String userId;
    private double totalAmount;
    private String status;
    private long orderDate;
    private List<OrderItem> orderItems;
    private Address shippingAddress;
    private Address billingAddress;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class  OrderItem{
        private String pId;
        private double unit_price;
        private int quantity;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Address{
        private String name;
        private String street;
        private String city;
        private String zipcode;
        private String phone;
    }
}
