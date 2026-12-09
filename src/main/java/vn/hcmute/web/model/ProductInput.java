package vn.hcmute.web.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductInput {
    private String title;
    private int quantity;
    private String description;
    private double price;
    private String images;
    private Long categoryId;
}
