package apap.ti.pharmacy2206827926.controller;

import apap.ti.pharmacy2206827926.dto.CreatePrescriptionDTO;
import apap.ti.pharmacy2206827926.dto.PrescriptionItemDTO;
import apap.ti.pharmacy2206827926.dto.ProcessPrescriptionDTO;
import apap.ti.pharmacy2206827926.dto.UpdatePrescriptionDTO;
import apap.ti.pharmacy2206827926.model.MedicineQuantity;
import apap.ti.pharmacy2206827926.model.Patient;
import apap.ti.pharmacy2206827926.model.Prescription;
import apap.ti.pharmacy2206827926.service.MedicineService;
import apap.ti.pharmacy2206827926.service.PatientService;
import apap.ti.pharmacy2206827926.service.PharmacistService;
import apap.ti.pharmacy2206827926.service.PrescriptionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final PatientService patientService;
    private final PharmacistService pharmacistService;
    private final MedicineService medicineService;

    public PrescriptionController(
            PrescriptionService prescriptionService,
            PatientService patientService,
            PharmacistService pharmacistService,
            MedicineService medicineService) {
        this.prescriptionService = prescriptionService;
        this.patientService = patientService;
        this.pharmacistService = pharmacistService;
        this.medicineService = medicineService;
    }

    // Fitur 8: Read All Prescription (filter status dilakukan di service)
    @GetMapping("/prescription")
    public String viewAllPrescriptions(
            @RequestParam(value = "status", required = false) Integer status,
            Model model) {
        List<Prescription> prescriptions = prescriptionService.getAllPrescriptions(status);
        model.addAttribute("prescriptions", prescriptions);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("activePage", "prescription");
        return "prescription/viewall-prescription";
    }

    // Fitur 9: Read Prescription Detail
    @GetMapping("/prescription/{id}")
    public String detailPrescription(@PathVariable("id") String id, Model model) {
        Prescription prescription = prescriptionService.getPrescriptionById(id);
        model.addAttribute("prescription", prescription);
        model.addAttribute("statusLabel", prescriptionService.getStatusLabel(prescription.getStatus()));
        model.addAttribute("activePage", "prescription");
        return "prescription/detail-prescription";
    }

    // Fitur 10: Form Find Patient by NIK
    @GetMapping("/prescription/add/find-patient")
    public String findPatientForm(Model model) {
        model.addAttribute("activePage", "prescription");
        return "prescription/find-patient";
    }

    // Fitur 10: Submit Find Patient by NIK
    @PostMapping("/prescription/add/find-patient")
    public String findPatientSubmit(@RequestParam("nik") String nik, Model model) {
        String trimmedNik = (nik != null) ? nik.trim() : "";
        Optional<Patient> patientOpt = patientService.findByNik(trimmedNik);
        model.addAttribute("activePage", "prescription");

        if (patientOpt.isPresent()) {
            model.addAttribute("patient", patientOpt.get());
            return "prescription/patient-found";
        } else {
            model.addAttribute("searchedNik", trimmedNik);
            return "prescription/patient-not-found";
        }
    }

    // Fitur 10a: Form Create Prescription for New Patient
    @GetMapping("/prescription/add")
    public String formAddPrescriptionNewPatient(
            @RequestParam(value = "nik", required = false) String nik,
            Model model) {
        CreatePrescriptionDTO dto = CreatePrescriptionDTO.builder()
                .nik(nik != null ? nik.trim() : "")
                .gender(false)
                .items(new ArrayList<>(List.of(PrescriptionItemDTO.builder().quantity(1).build())))
                .build();

        model.addAttribute("prescriptionDTO", dto);
        model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
        model.addAttribute("medicines", medicineService.getAllActiveMedicines());
        model.addAttribute("activePage", "prescription");
        return "prescription/form-add-prescription-new-patient";
    }

    // Fitur 10a: Submit Create Prescription for New Patient
    @PostMapping("/prescription/add")
    public String submitAddPrescriptionNewPatient(
            @ModelAttribute("prescriptionDTO") CreatePrescriptionDTO prescriptionDTO,
            Model model) {
        try {
            Prescription created = prescriptionService.createPrescriptionForNewPatient(prescriptionDTO);
            model.addAttribute("message", "Berhasil membuat resep obat " + created.getId() + " untuk pasien baru "
                    + created.getPatient().getName() + ".");
            model.addAttribute("backUrl", "/prescription");
            model.addAttribute("activePage", "prescription");
            return "response";
        } catch (IllegalArgumentException e) {
            if (prescriptionDTO.getItems() == null || prescriptionDTO.getItems().isEmpty()) {
                prescriptionDTO.setItems(new ArrayList<>(List.of(PrescriptionItemDTO.builder().quantity(1).build())));
            }
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
            model.addAttribute("medicines", medicineService.getAllActiveMedicines());
            model.addAttribute("activePage", "prescription");
            return "prescription/form-add-prescription-new-patient";
        }
    }

    // Fitur 10b: Form Create Prescription for Registered Patient
    @GetMapping("/prescription/add/{patientId}")
    public String formAddPrescriptionRegistered(@PathVariable("patientId") UUID patientId, Model model) {
        Patient patient = patientService.getById(patientId);
        CreatePrescriptionDTO dto = CreatePrescriptionDTO.builder()
                .patientId(patient.getId())
                .items(new ArrayList<>(List.of(PrescriptionItemDTO.builder().quantity(1).build())))
                .build();

        model.addAttribute("patient", patient);
        model.addAttribute("prescriptionDTO", dto);
        model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
        model.addAttribute("medicines", medicineService.getAllActiveMedicines());
        model.addAttribute("activePage", "prescription");
        return "prescription/form-add-prescription-registered";
    }

    // Fitur 10b: Submit Create Prescription for Registered Patient
    @PostMapping("/prescription/add/{patientId}")
    public String submitAddPrescriptionRegistered(
            @PathVariable("patientId") UUID patientId,
            @ModelAttribute("prescriptionDTO") CreatePrescriptionDTO prescriptionDTO,
            Model model) {
        try {
            Prescription created = prescriptionService.createPrescriptionForRegisteredPatient(patientId,
                    prescriptionDTO);
            model.addAttribute("message", "Berhasil membuat resep obat " + created.getId() + " untuk "
                    + created.getPatient().getName() + ".");
            model.addAttribute("backUrl", "/prescription");
            model.addAttribute("activePage", "prescription");
            return "response";
        } catch (IllegalArgumentException e) {
            Patient patient = patientService.getById(patientId);
            if (prescriptionDTO.getItems() == null || prescriptionDTO.getItems().isEmpty()) {
                prescriptionDTO.setItems(new ArrayList<>(List.of(PrescriptionItemDTO.builder().quantity(1).build())));
            }
            model.addAttribute("patient", patient);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
            model.addAttribute("medicines", medicineService.getAllActiveMedicines());
            model.addAttribute("activePage", "prescription");
            return "prescription/form-add-prescription-registered";
        }
    }

    // Fitur 11: Form Update Prescription
    @GetMapping("/prescription/{id}/update")
    public String formUpdatePrescription(@PathVariable("id") String id, Model model,
            RedirectAttributes redirectAttributes) {
        Prescription prescription = prescriptionService.getPrescriptionById(id);
        if (prescription.getStatus() != 0) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Prescription hanya dapat diubah apabila masih berstatus Created.");
            return "redirect:/prescription/" + id;
        }

        List<PrescriptionItemDTO> existingItems = new ArrayList<>();
        for (MedicineQuantity mq : prescription.getMedicineQuantities()) {
            existingItems.add(PrescriptionItemDTO.builder()
                    .medicineId(mq.getMedicine().getId())
                    .quantity(mq.getQuantity())
                    .build());
        }

        UpdatePrescriptionDTO dto = UpdatePrescriptionDTO.builder()
                .id(prescription.getId())
                .patientName(prescription.getPatient().getName())
                .updatedBy(prescription.getUpdatedBy())
                .items(existingItems)
                .build();

        model.addAttribute("prescriptionDTO", dto);
        model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
        model.addAttribute("medicines", medicineService.getAllActiveMedicines());
        model.addAttribute("activePage", "prescription");
        return "prescription/form-update-prescription";
    }

    // Fitur 11: Submit Update Prescription
    @PostMapping("/prescription/{id}/update")
    public String submitUpdatePrescription(
            @PathVariable("id") String id,
            @ModelAttribute("prescriptionDTO") UpdatePrescriptionDTO prescriptionDTO,
            Model model) {
        prescriptionDTO.setId(id);
        try {
            Prescription updated = prescriptionService.updatePrescription(prescriptionDTO);
            model.addAttribute("message", "Berhasil memperbarui resep obat " + updated.getId() + ".");
            model.addAttribute("backUrl", "/prescription/" + updated.getId());
            model.addAttribute("activePage", "prescription");
            return "response";
        } catch (IllegalArgumentException e) {
            Prescription existing = prescriptionService.getPrescriptionById(id);
            prescriptionDTO.setPatientName(existing.getPatient().getName());
            if (prescriptionDTO.getItems() == null || prescriptionDTO.getItems().isEmpty()) {
                prescriptionDTO.setItems(new ArrayList<>(List.of(PrescriptionItemDTO.builder().quantity(1).build())));
            }
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
            model.addAttribute("medicines", medicineService.getAllActiveMedicines());
            model.addAttribute("activePage", "prescription");
            return "prescription/form-update-prescription";
        }
    }

    // Fitur 12: Form Change Prescription Status (Mark as Done)
    @GetMapping("/prescription/{id}/mark-done")
    public String formProcessPrescription(@PathVariable("id") String id, Model model,
            RedirectAttributes redirectAttributes) {
        Prescription prescription = prescriptionService.getPrescriptionById(id);
        if (prescription.getStatus() != 0 && prescription.getStatus() != 1) {
            redirectAttributes.addFlashAttribute("errorMessage", "Prescription ini sudah selesai atau dibatalkan.");
            return "redirect:/prescription/" + id;
        }

        ProcessPrescriptionDTO processDTO = ProcessPrescriptionDTO.builder()
                .prescriptionId(prescription.getId())
                .pharmacistId(prescription.getPharmacist() != null ? prescription.getPharmacist().getId() : null)
                .build();

        model.addAttribute("prescription", prescription);
        model.addAttribute("processDTO", processDTO);
        model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
        model.addAttribute("activePage", "prescription");
        return "prescription/form-process-prescription";
    }

    // Fitur 12: Submit Change Prescription Status (Mark as Done)
    @PostMapping("/prescription/{id}/mark-done")
    public String submitProcessPrescription(
            @PathVariable("id") String id,
            @ModelAttribute("processDTO") ProcessPrescriptionDTO processDTO,
            Model model) {
        try {
            Prescription processed = prescriptionService.markPrescriptionAsDone(id, processDTO.getPharmacistId());
            String finalStatus = prescriptionService.getStatusLabel(processed.getStatus());
            model.addAttribute("message",
                    "Prescription " + processed.getId() + " berhasil diproses. Status saat ini: " + finalStatus + ".");
            model.addAttribute("backUrl", "/prescription/" + processed.getId());
            model.addAttribute("activePage", "prescription");
            return "response";
        } catch (IllegalArgumentException e) {
            Prescription prescription = prescriptionService.getPrescriptionById(id);
            model.addAttribute("prescription", prescription);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
            model.addAttribute("activePage", "prescription");
            return "prescription/form-process-prescription";
        }
    }

    // Fitur 13: Cancel Prescription
    @GetMapping("/prescription/{id}/delete")
    public String cancelPrescription(@PathVariable("id") String id, Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Prescription cancelled = prescriptionService.cancelPrescription(id);
            model.addAttribute("message", "Prescription " + cancelled.getId() + " berhasil dibatalkan (Cancelled).");
            model.addAttribute("backUrl", "/prescription/" + cancelled.getId());
            model.addAttribute("activePage", "prescription");
            return "response";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/prescription/" + id;
        }
    }

    // Fitur 14: Halaman Chart of Medication Usage Quantity
    @GetMapping("/prescription/statistic")
    public String viewPrescriptionStatistic(Model model) {
        LocalDate now = LocalDate.now();
        model.addAttribute("currentMonth", now.getMonthValue());
        model.addAttribute("currentYear", now.getYear());
        model.addAttribute("activePage", "prescription");
        return "prescription/statistic-prescription";
    }
}