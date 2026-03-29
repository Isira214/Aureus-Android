package lk.somethingelse.aureus.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Category {
    private String cat_id;
    private String cat_name;
    private String cat_imageURL;
    private String cat_desc;
}
