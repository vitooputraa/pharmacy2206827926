package apap.ti.pharmacy2206827926.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicineStatisticDTO {
    private String medicineId;
    private String medicineName;
    private Integer totalQuantity;
}