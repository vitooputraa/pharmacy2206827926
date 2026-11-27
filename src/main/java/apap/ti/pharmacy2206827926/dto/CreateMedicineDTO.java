package apap.ti.pharmacy2206827926.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateMedicineDTO {
    private String name;
    private Long price;
    private Integer stock;
    private String createdBy;
    private String description;
}