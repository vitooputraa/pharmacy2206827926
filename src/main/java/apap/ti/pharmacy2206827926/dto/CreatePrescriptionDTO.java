package apap.ti.pharmacy2206827926.dto;

import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePrescriptionDTO {
    // Pharmacist yang menginput resep (createdBy)
    private String createdBy;

    // Untuk Registered Patient
    private UUID patientId;

    // Untuk New Patient
    private String name;
    private String nik;
    private String email;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    // true: Perempuan (Female), false: Laki-Laki (Male)
    private Boolean gender;

    @Builder.Default
    private List<PrescriptionItemDTO> items = new ArrayList<>();
}