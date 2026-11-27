package apap.ti.pharmacy2206827926.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateMedicineDTO {
    private String id;
    private String name;
    private Long price;
    private String description;
    private String createdBy;
    private String updatedBy;
}