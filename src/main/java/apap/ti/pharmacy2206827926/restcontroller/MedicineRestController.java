package apap.ti.pharmacy2206827926.restcontroller;

import apap.ti.pharmacy2206827926.dto.CreateMedicineDTO;
import apap.ti.pharmacy2206827926.model.Medicine;
import apap.ti.pharmacy2206827926.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/medicine")
@RequiredArgsConstructor
public class MedicineRestController {

    private final MedicineService medicineService;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'+00:00'");

    // Fitur Bonus 1: POST /api/medicine/create
    @PostMapping("/create")
    public ResponseEntity<?> createMedicineApi(@RequestBody CreateMedicineDTO requestDTO) {
        try {
            Medicine created = medicineService.createMedicine(requestDTO);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("id", created.getId());
            result.put("name", created.getName());
            result.put("price", created.getPrice());
            result.put("stock", created.getStock());
            result.put("description", created.getDescription());
            result.put("createdAt", created.getCreatedDate() != null
                    ? created.getCreatedDate().atOffset(ZoneOffset.UTC).format(ISO_FORMATTER)
                    : null);
            result.put("updatedAt", created.getUpdatedDate() != null
                    ? created.getUpdatedDate().atOffset(ZoneOffset.UTC).format(ISO_FORMATTER)
                    : null);
            result.put("createdBy", created.getCreatedBy());
            result.put("updatedBy", created.getUpdatedBy());

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Successfully added medication data.");
            response.put("result", result);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}