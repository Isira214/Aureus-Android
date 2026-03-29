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
public class Product {
    private String pid;
    private String cat_id;
    private String prod_name;
    private String prod_desc;
    private List<String> prod_image;
    private double prod_price;
    private int prod_stock;
    private boolean status;
    private float rating;
    private List<Attribute> attributes;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Attribute {
        private String name;
        private String type;
        private List<String> value;
    }

}
