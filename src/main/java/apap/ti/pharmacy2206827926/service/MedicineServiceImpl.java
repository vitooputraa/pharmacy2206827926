package apap.ti.pharmacy2206827926.service;

import apap.ti.pharmacy2206827926.dto.CreateMedicineDTO;
import apap.ti.pharmacy2206827926.dto.RestockItemDTO;
import apap.ti.pharmacy2206827926.dto.UpdateMedicineDTO;
import apap.ti.pharmacy2206827926.model.Medicine;
import apap.ti.pharmacy2206827926.model.Pharmacist;
import apap.ti.pharmacy2206827926.repository.MedicineRepository;
import apap.ti.pharmacy2206827926.repository.PrescriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MedicineServiceImpl implements MedicineService {

    private final MedicineRepository medicineRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PharmacistService pharmacistService;

    @Override
    public List<Medicine> getAllActiveMedicines() {
        return medicineRepository.findByDeletedAtIsNullOrderByIdAsc();
    }

    @Override
    public Medicine getActiveMedicineById(String id) {
        return medicineRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new IllegalArgumentException("Obat dengan ID " + id + " tidak ditemukan."));
    }

    @Override
    public long countActiveMedicines() {
        return medicineRepository.countByDeletedAtIsNull();
    }

    @Override
    @Transactional
    public Medicine createMedicine(CreateMedicineDTO dto) {
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("Nama obat wajib diisi.");
        }
        String trimmedName = dto.getName().trim();

        if (medicineRepository.existsByNameIgnoreCaseAndDeletedAtIsNull(trimmedName)) {
            throw new IllegalArgumentException("Nama obat " + trimmedName + " sudah digunakan");
        }
        if (dto.getPrice() == null || dto.getPrice() < 1000L) {
            throw new IllegalArgumentException("Harga obat minimal Rp 1,000.");
        }
        if (dto.getStock() == null || dto.getStock() < 0) {
            throw new IllegalArgumentException("Stok obat tidak boleh negatif.");
        }

        Pharmacist creator = pharmacistService.getPharmacistByName(dto.getCreatedBy());
        String newId = generateNextMedicineId();

        Medicine medicine = Medicine.builder()
                .id(newId)
                .name(trimmedName)
                .price(dto.getPrice())
                .stock(dto.getStock())
                .description(dto.getDescription() != null ? dto.getDescription().trim() : "")
                .createdBy(creator.getName())
                .updatedBy(creator.getName())
                .build();

        return medicineRepository.save(medicine);
    }

    @Override
    @Transactional
    public Medicine updateMedicine(UpdateMedicineDTO dto) {
        Medicine existing = getActiveMedicineById(dto.getId());

        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("Nama obat wajib diisi.");
        }
        String trimmedName = dto.getName().trim();

        if (medicineRepository.existsByNameIgnoreCaseAndIdNotAndDeletedAtIsNull(trimmedName, existing.getId())) {
            throw new IllegalArgumentException("Nama obat " + trimmedName + " sudah digunakan");
        }
        if (dto.getPrice() == null || dto.getPrice() < 1000L) {
            throw new IllegalArgumentException("Harga obat minimal Rp 1,000.");
        }

        Pharmacist updater = pharmacistService.getPharmacistByName(dto.getUpdatedBy());

        existing.setName(trimmedName);
        existing.setPrice(dto.getPrice());
        existing.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : "");
        existing.setUpdatedBy(updater.getName());

        return medicineRepository.save(existing);
    }

    @Override
    @Transactional
    public Medicine addSingleMedicineStock(String id, Integer addedStock) {
        Medicine medicine = getActiveMedicineById(id);
        if (addedStock == null || addedStock < 1) {
            throw new IllegalArgumentException("Jumlah stok yang ditambahkan minimal 1.");
        }
        medicine.setStock(medicine.getStock() + addedStock);
        return medicineRepository.save(medicine);
    }

    @Override
    @Transactional
    public void restockMedicines(List<RestockItemDTO> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Tidak ada obat yang di-restock!");
        }

        Map<String, Integer> aggregatedRestock = new LinkedHashMap<>();
        for (RestockItemDTO item : items) {
            if (item.getMedicineId() == null || item.getMedicineId().isBlank()) {
                throw new IllegalArgumentException("Silakan pilih obat pada setiap baris restock.");
            }
            if (item.getStockAmount() == null || item.getStockAmount() < 1) {
                throw new IllegalArgumentException("Setiap restock amount harus bernilai minimal 1.");
            }
            aggregatedRestock.merge(item.getMedicineId().trim(), item.getStockAmount(), Integer::sum);
        }

        for (Map.Entry<String, Integer> entry : aggregatedRestock.entrySet()) {
            Medicine medicine = getActiveMedicineById(entry.getKey());
            medicine.setStock(medicine.getStock() + entry.getValue());
            medicineRepository.save(medicine);
        }
    }

    @Override
    @Transactional
    public void softDeleteMedicine(String id) {
        Medicine medicine = getActiveMedicineById(id);

        // Status 0 = Created, Status 1 = Waiting for stock
        boolean usedInActivePrescription = prescriptionRepository
                .existsByStatusInAndMedicineQuantities_Medicine_Id(List.of(0, 1), medicine.getId());

        if (usedInActivePrescription) {
            throw new IllegalArgumentException(
                    "Obat " + medicine.getName()
                            + " tidak dapat dihapus karena masih digunakan pada Prescription berstatus Created atau Waiting for stock.");
        }

        medicine.setDeletedAt(LocalDateTime.now());
        medicineRepository.save(medicine);
    }

    private String generateNextMedicineId() {
        long nextNumber = medicineRepository.count() + 1;
        String candidate = String.format("MED%03d", nextNumber);
        while (medicineRepository.existsById(candidate)) {
            nextNumber++;
            candidate = String.format("MED%03d", nextNumber);
        }
        return candidate;
    }
}