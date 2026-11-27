package apap.ti.pharmacy2206827926.dto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessPrescriptionDTO {
    private String prescriptionId;
    private UUID pharmacistId;
}