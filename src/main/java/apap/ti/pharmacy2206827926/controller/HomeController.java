package apap.ti.pharmacy2206827926.controller;

import apap.ti.pharmacy2206827926.repository.PatientRepository;
import apap.ti.pharmacy2206827926.repository.PrescriptionRepository;
import apap.ti.pharmacy2206827926.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PrescriptionRepository prescriptionRepository;
    private final MedicineService medicineService;
    private final PatientRepository patientRepository;

    @GetMapping("/")
    public String home(Model model) {
        // Status 0: Created, Status 1: Waiting for stock
        long prescriptionToProcess = prescriptionRepository.countByStatusIn(List.of(0, 1));
        long totalMedicine = medicineService.countActiveMedicines();
        long totalPatient = patientRepository.count();

        model.addAttribute("prescriptionToProcess", prescriptionToProcess);
        model.addAttribute("totalMedicine", totalMedicine);
        model.addAttribute("totalPatient", totalPatient);
        model.addAttribute("activePage", "home");
        return "home";
    }
}