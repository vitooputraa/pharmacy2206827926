package apap.ti.pharmacy2206827926.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateStockDTO {
    private String id;
    private String name;
    private Integer currentStock;
    private Integer addedStock;
}