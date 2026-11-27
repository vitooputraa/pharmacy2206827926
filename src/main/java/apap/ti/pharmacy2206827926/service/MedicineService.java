package apap.ti.pharmacy2206827926.service;

import apap.ti.pharmacy2206827926.dto.CreateMedicineDTO;
import apap.ti.pharmacy2206827926.dto.RestockItemDTO;
import apap.ti.pharmacy2206827926.dto.UpdateMedicineDTO;
import apap.ti.pharmacy2206827926.model.Medicine;

import java.util.List;

public interface MedicineService {
    List<Medicine> getAllActiveMedicines();

    Medicine getActiveMedicineById(String id);

    long countActiveMedicines();

    Medicine createMedicine(CreateMedicineDTO dto);

    Medicine updateMedicine(UpdateMedicineDTO dto);

    Medicine addSingleMedicineStock(String id, Integer addedStock);

    void restockMedicines(List<RestockItemDTO> items);

    void softDeleteMedicine(String id);
}