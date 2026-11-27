package apap.ti.pharmacy2206827926.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestockMedicineFormDTO {
    @Builder.Default
    private List<RestockItemDTO> items = new ArrayList<>();
}