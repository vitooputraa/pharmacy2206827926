package apap.ti.pharmacy2206827926.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePrescriptionDTO {
    private String id;
    private String patientName;
    private String updatedBy;

    @Builder.Default
    private List<PrescriptionItemDTO> items = new ArrayList<>();
}