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
public class TreatmentPackage {
    private String pkg_id;
    private String pkg_name;
    private String pkg_desc;
    private String pkg_imageURL;
    private int pkg_duration;
    private double pkg_price;
    private String pkg_availability;
    private List<String> pkg_includes;
    private boolean status;
}