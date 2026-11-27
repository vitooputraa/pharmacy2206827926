package apap.ti.pharmacy2206827926.controller;

import apap.ti.pharmacy2206827926.dto.*;
import apap.ti.pharmacy2206827926.model.Medicine;
import apap.ti.pharmacy2206827926.service.MedicineService;
import apap.ti.pharmacy2206827926.service.PharmacistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;

@Controller
@RequiredArgsConstructor
public class MedicineController {

    private final MedicineService medicineService;
    private final PharmacistService pharmacistService;

    // Fitur 2: Read All Medicine
    @GetMapping("/medicine")
    public String viewAllMedicines(Model model) {
        model.addAttribute("medicines", medicineService.getAllActiveMedicines());
        model.addAttribute("activePage", "medicine");
        return "medicine/viewall-medicine";
    }

    // Fitur 3: Form Create Medicine
    @GetMapping("/medicine/add")
    public String formAddMedicine(Model model) {
        model.addAttribute("medicineDTO", CreateMedicineDTO.builder().stock(0).build());
        model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
        model.addAttribute("activePage", "medicine");
        return "medicine/form-add-medicine";
    }

    // Fitur 3: Submit Create Medicine
    @PostMapping("/medicine/add")
    public String submitAddMedicine(@ModelAttribute("medicineDTO") CreateMedicineDTO medicineDTO, Model model) {
        try {
            Medicine created = medicineService.createMedicine(medicineDTO);
            model.addAttribute("message",
                    "Berhasil menambahkan data obat " + created.getName() + " (" + created.getId() + ").");
            model.addAttribute("backUrl", "/medicine");
            model.addAttribute("activePage", "medicine");
            return "response";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
            model.addAttribute("activePage", "medicine");
            return "medicine/form-add-medicine";
        }
    }

    // Fitur 4: Read Medicine Detail
    @GetMapping("/medicine/{id}")
    public String detailMedicine(@PathVariable("id") String id, Model model) {
        Medicine medicine = medicineService.getActiveMedicineById(id);
        model.addAttribute("medicine", medicine);
        model.addAttribute("activePage", "medicine");
        return "medicine/detail-medicine";
    }

    // Fitur 5: Form Update Medicine
    @GetMapping("/medicine/{id}/update")
    public String formUpdateMedicine(@PathVariable("id") String id, Model model) {
        Medicine medicine = medicineService.getActiveMedicineById(id);
        UpdateMedicineDTO dto = UpdateMedicineDTO.builder()
                .id(medicine.getId())
                .name(medicine.getName())
                .price(medicine.getPrice())
                .description(medicine.getDescription())
                .createdBy(medicine.getCreatedBy())
                .updatedBy(medicine.getUpdatedBy())
                .build();

        model.addAttribute("medicineDTO", dto);
        model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
        model.addAttribute("activePage", "medicine");
        return "medicine/form-update-medicine";
    }

    // Fitur 5: Submit Update Medicine
    @PostMapping("/medicine/update")
    public String submitUpdateMedicine(@ModelAttribute("medicineDTO") UpdateMedicineDTO medicineDTO, Model model) {
        try {
            Medicine updated = medicineService.updateMedicine(medicineDTO);
            model.addAttribute("message",
                    "Berhasil memperbarui data obat " + updated.getName() + " (" + updated.getId() + ").");
            model.addAttribute("backUrl", "/medicine/" + updated.getId());
            model.addAttribute("activePage", "medicine");
            return "response";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pharmacists", pharmacistService.getAllPharmacists());
            model.addAttribute("activePage", "medicine");
            return "medicine/form-update-medicine";
        }
    }

    // Fitur 6a: Form Restock Medicines (awal dibuka 0 row)
    @GetMapping("/medicine/restock")
    public String formRestockMedicines(Model model) {
        RestockMedicineFormDTO restockForm = RestockMedicineFormDTO.builder()
                .items(new ArrayList<>())
                .build();
        model.addAttribute("restockForm", restockForm);
        model.addAttribute("medicines", medicineService.getAllActiveMedicines());
        model.addAttribute("activePage", "medicine");
        return "medicine/form-restock-medicine";
    }

    // Fitur 6a: Tambah 1 Row pada Form Restock Medicines
    @PostMapping(value = "/medicine/restock", params = "addRow")
    public String addRestockRow(@ModelAttribute("restockForm") RestockMedicineFormDTO restockForm, Model model) {
        if (restockForm.getItems() == null) {
            restockForm.setItems(new ArrayList<>());
        }
        restockForm.getItems().add(RestockItemDTO.builder().stockAmount(0).build());
        model.addAttribute("medicines", medicineService.getAllActiveMedicines());
        model.addAttribute("activePage", "medicine");
        return "medicine/form-restock-medicine";
    }

    // Fitur 6a: Hapus Row Tertentu pada Form Restock Medicines
    @PostMapping(value = "/medicine/restock", params = "removeRow")
    public String removeRestockRow(
            @ModelAttribute("restockForm") RestockMedicineFormDTO restockForm,
            @RequestParam("removeRow") int rowIndex,
            Model model) {
        if (restockForm.getItems() != null && rowIndex >= 0 && rowIndex < restockForm.getItems().size()) {
            restockForm.getItems().remove(rowIndex);
        }
        model.addAttribute("medicines", medicineService.getAllActiveMedicines());
        model.addAttribute("activePage", "medicine");
        return "medicine/form-restock-medicine";
    }

    // Fitur 6a: Submit Restock Medicines
    @PostMapping("/medicine/restock")
    public String submitRestockMedicines(@ModelAttribute("restockForm") RestockMedicineFormDTO restockForm,
            Model model) {
        try {
            medicineService.restockMedicines(restockForm.getItems());
            model.addAttribute("message", "Berhasil melakukan restock obat.");
            model.addAttribute("backUrl", "/medicine");
            model.addAttribute("activePage", "medicine");
            return "response";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("medicines", medicineService.getAllActiveMedicines());
            model.addAttribute("activePage", "medicine");
            return "medicine/form-restock-medicine";
        }
    }

    // Fitur 6b: Form Update Stock 1 Medicine
    @GetMapping("/medicine/{id}/update-stock")
    public String formUpdateSingleStock(@PathVariable("id") String id, Model model) {
        Medicine medicine = medicineService.getActiveMedicineById(id);
        UpdateStockDTO dto = UpdateStockDTO.builder()
                .id(medicine.getId())
                .name(medicine.getName())
                .currentStock(medicine.getStock())
                .addedStock(0)
                .build();

        model.addAttribute("stockDTO", dto);
        model.addAttribute("activePage", "medicine");
        return "medicine/form-update-stock";
    }

    // Fitur 6b: Submit Update Stock 1 Medicine
    @PostMapping("/medicine/{id}/update-stock")
    public String submitUpdateSingleStock(
            @PathVariable("id") String id,
            @ModelAttribute("stockDTO") UpdateStockDTO stockDTO,
            Model model) {
        try {
            Medicine updated = medicineService.addSingleMedicineStock(id, stockDTO.getAddedStock());
            model.addAttribute("message", "Berhasil menambahkan stok obat " + updated.getName() + ". Stok saat ini: "
                    + updated.getStock() + ".");
            model.addAttribute("backUrl", "/medicine/" + updated.getId());
            model.addAttribute("activePage", "medicine");
            return "response";
        } catch (IllegalArgumentException e) {
            Medicine medicine = medicineService.getActiveMedicineById(id);
            stockDTO.setId(medicine.getId());
            stockDTO.setName(medicine.getName());
            stockDTO.setCurrentStock(medicine.getStock());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("activePage", "medicine");
            return "medicine/form-update-stock";
        }
    }

    // Fitur 7: Soft Delete Medicine
    @GetMapping("/medicine/{id}/delete")
    public String deleteMedicine(@PathVariable("id") String id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Medicine medicine = medicineService.getActiveMedicineById(id);
            medicineService.softDeleteMedicine(id);
            model.addAttribute("message",
                    "Berhasil menghapus data obat " + medicine.getName() + " (" + medicine.getId() + ").");
            model.addAttribute("backUrl", "/medicine");
            model.addAttribute("activePage", "medicine");
            return "response";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/medicine/" + id;
        }
    }
}