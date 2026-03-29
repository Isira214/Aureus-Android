package lk.somethingelse.aureus.model;

import com.google.firebase.firestore.Exclude;

import java.util.List;
import java.util.jar.Attributes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {
    @Getter(onMethod_ = {@Exclude})
    @Setter(onMethod_ = {@Exclude})
    private String documentId;
    private String pid;
    private int qty;

    public CartItem(String pid, int qty) {
        this.pid = pid;
        this.qty = qty;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Attribute {
        private String name;
        private String value;
    }

}
