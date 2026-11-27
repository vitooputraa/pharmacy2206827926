package apap.ti.pharmacy2206827926.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestockItemDTO {
    private String medicineId;
    private Integer stockAmount;
}