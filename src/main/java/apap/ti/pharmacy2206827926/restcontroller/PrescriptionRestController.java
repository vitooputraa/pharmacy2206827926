package apap.ti.pharmacy2206827926.restcontroller;

import apap.ti.pharmacy2206827926.dto.MedicineStatisticDTO;
import apap.ti.pharmacy2206827926.model.Medicine;
import apap.ti.pharmacy2206827926.model.MedicineQuantity;
import apap.ti.pharmacy2206827926.model.Patient;
import apap.ti.pharmacy2206827926.model.Pharmacist;
import apap.ti.pharmacy2206827926.model.Prescription;
import apap.ti.pharmacy2206827926.service.PrescriptionService;
import apap.ti.pharmacy2206827926.util.FormatHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prescription")
@RequiredArgsConstructor
public class PrescriptionRestController {

    private final PrescriptionService prescriptionService;
    private final FormatHelper formatHelper;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'+00:00'");

    // Fitur 14: GET /api/prescription/statistic?month={month}&year={year}
    @GetMapping("/statistic")
    public ResponseEntity<?> getMedicationUsageStatistic(
            @RequestParam("month") int month,
            @RequestParam("year") int year) {
        List<MedicineStatisticDTO> stats = prescriptionService.getTopMedicineUsage(month, year);

        List<String> labels = stats.stream().map(MedicineStatisticDTO::getMedicineName).toList();
        List<Integer> data = stats.stream().map(MedicineStatisticDTO::getTotalQuantity).toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("month", month);
        response.put("year", year);
        response.put("labels", labels);
        response.put("data", data);
        response.put("items", stats);

        return ResponseEntity.ok(response);
    }

    // Fitur Bonus 2: GET /api/prescription/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getPrescriptionDetailApi(@PathVariable("id") String id) {
        try {
            Prescription p = prescriptionService.getPrescriptionById(id);
            Patient patient = p.getPatient();
            Pharmacist pharmacist = p.getPharmacist();

            Map<String, Object> patientMap = new LinkedHashMap<>();
            patientMap.put("id", patient.getId());
            patientMap.put("nik", patient.getNik());
            patientMap.put("birthDate", patient.getBirthDate() != null ? patient.getBirthDate().toString() : null);
            patientMap.put("name", patient.getName());
            patientMap.put("email", patient.getEmail());
            patientMap.put("gender", patient.getGender());
            patientMap.put("createdAt", formatHelper.formatDateTime(patient.getCreatedDate()));
            patientMap.put("updatedAt", formatHelper.formatDateTime(patient.getUpdatedDate()));
            patientMap.put("createdBy", patient.getCreatedBy());
            patientMap.put("updatedBy", patient.getUpdatedBy());

            Map<String, Object> pharmacistMap = null;
            if (pharmacist != null) {
                pharmacistMap = new LinkedHashMap<>();
                pharmacistMap.put("id", pharmacist.getId());
                pharmacistMap.put("name", pharmacist.getName());
                pharmacistMap.put("email", pharmacist.getEmail());
                pharmacistMap.put("gender", pharmacist.getGender());
                pharmacistMap.put("createdAt", formatHelper.formatDateTime(pharmacist.getCreatedDate()));
                pharmacistMap.put("updatedAt", formatHelper.formatDateTime(pharmacist.getUpdatedDate()));
            }

            List<Map<String, Object>> mqList = new ArrayList<>();
            for (MedicineQuantity mq : p.getMedicineQuantities()) {
                Medicine med = mq.getMedicine();
                Map<String, Object> medMap = new LinkedHashMap<>();
                medMap.put("id", med.getId());
                medMap.put("name", med.getName());
                medMap.put("price", med.getPrice());
                medMap.put("stock", med.getStock());
                medMap.put("description", med.getDescription());
                medMap.put("createdAt", med.getCreatedDate() != null
                        ? med.getCreatedDate().atOffset(ZoneOffset.UTC).format(ISO_FORMATTER)
                        : null);
                medMap.put("updatedAt", med.getUpdatedDate() != null
                        ? med.getUpdatedDate().atOffset(ZoneOffset.UTC).format(ISO_FORMATTER)
                        : null);
                medMap.put("createdBy", med.getCreatedBy());
                medMap.put("updatedBy", med.getUpdatedBy());

                Map<String, Object> mqMap = new LinkedHashMap<>();
                mqMap.put("id", mq.getId());
                mqMap.put("quantity", mq.getQuantity());
                mqMap.put("fulfilledQty", mq.getFulfilledQty());
                mqMap.put("medicine", medMap);
                mqList.add(mqMap);
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("id", p.getId());
            result.put("totalPrice", p.getTotalPrice());
            result.put("status", prescriptionService.getStatusLabel(p.getStatus()));
            result.put("createdAt", formatHelper.formatDateTime(p.getCreatedDate()));
            result.put("updatedAt", formatHelper.formatDateTime(p.getUpdatedDate()));
            result.put("createdBy", p.getCreatedBy());
            result.put("updatedBy", p.getUpdatedBy());
            result.put("patient", patientMap);
            result.put("pharmacist", pharmacistMap);
            result.put("medicineQuantityList", mqList);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Showing prescription details");
            response.put("result", result);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("error", "Prescription ID not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }
}