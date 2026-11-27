package apap.ti.pharmacy2206827926.service;

import apap.ti.pharmacy2206827926.dto.CreatePrescriptionDTO;
import apap.ti.pharmacy2206827926.dto.MedicineStatisticDTO;
import apap.ti.pharmacy2206827926.dto.PrescriptionItemDTO;
import apap.ti.pharmacy2206827926.dto.UpdatePrescriptionDTO;
import apap.ti.pharmacy2206827926.model.*;
import apap.ti.pharmacy2206827926.repository.MedicineRepository;
import apap.ti.pharmacy2206827926.repository.PatientRepository;
import apap.ti.pharmacy2206827926.repository.PrescriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;
    private final MedicineRepository medicineRepository;
    private final PharmacistService pharmacistService;
    private final PatientService patientService;

    public PrescriptionServiceImpl(
            PrescriptionRepository prescriptionRepository,
            PatientRepository patientRepository,
            MedicineRepository medicineRepository,
            PharmacistService pharmacistService,
            PatientService patientService) {
        this.prescriptionRepository = prescriptionRepository;
        this.patientRepository = patientRepository;
        this.medicineRepository = medicineRepository;
        this.pharmacistService = pharmacistService;
        this.patientService = patientService;
    }

    @Override
    public List<Prescription> getAllPrescriptions(Integer status) {
        if (status != null && status >= 0 && status <= 3) {
            return prescriptionRepository.findByStatusOrderByCreatedDateDesc(status);
        }
        return prescriptionRepository.findAllByOrderByCreatedDateDesc();
    }

    @Override
    public Prescription getPrescriptionById(String id) {
        return prescriptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prescription ID not found"));
    }

    @Override
    @Transactional
    public Prescription createPrescriptionForNewPatient(CreatePrescriptionDTO dto) {
        Pharmacist pharmacist = pharmacistService.getPharmacistByName(dto.getCreatedBy());
        validateNewPatientFields(dto);
        Map<String, Integer> mergedItems = validateAndMergeItems(dto.getItems());

        Patient newPatient = Patient.builder()
                .nik(dto.getNik().trim())
                .name(dto.getName().trim())
                .email(dto.getEmail().trim())
                .birthDate(dto.getBirthDate())
                .gender(dto.getGender())
                .createdBy(pharmacist.getName())
                .updatedBy(pharmacist.getName())
                .build();

        Patient savedPatient = patientRepository.save(newPatient);
        return buildAndSavePrescription(savedPatient, pharmacist.getName(), mergedItems);
    }

    @Override
    @Transactional
    public Prescription createPrescriptionForRegisteredPatient(UUID patientId, CreatePrescriptionDTO dto) {
        Patient patient = patientService.getById(patientId);
        Pharmacist pharmacist = pharmacistService.getPharmacistByName(dto.getCreatedBy());
        Map<String, Integer> mergedItems = validateAndMergeItems(dto.getItems());

        return buildAndSavePrescription(patient, pharmacist.getName(), mergedItems);
    }

    @Override
    @Transactional
    public Prescription updatePrescription(UpdatePrescriptionDTO dto) {
        Prescription prescription = getPrescriptionById(dto.getId());

        if (prescription.getStatus() != 0) {
            throw new IllegalArgumentException("Prescription hanya dapat diubah apabila masih berstatus Created.");
        }

        Pharmacist updater = pharmacistService.getPharmacistByName(dto.getUpdatedBy());
        Map<String, Integer> mergedItems = validateAndMergeItems(dto.getItems());

        prescription.getMedicineQuantities().clear();

        long totalPrice = 0L;
        for (Map.Entry<String, Integer> entry : mergedItems.entrySet()) {
            Medicine medicine = medicineRepository.findByIdAndDeletedAtIsNull(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Obat dengan ID " + entry.getKey() + " tidak ditemukan."));

            int qty = entry.getValue();
            totalPrice += medicine.getPrice() * qty;

            MedicineQuantity mq = MedicineQuantity.builder()
                    .medicine(medicine)
                    .prescription(prescription)
                    .quantity(qty)
                    .fulfilledQty(0)
                    .build();
            prescription.getMedicineQuantities().add(mq);
        }

        prescription.setTotalPrice(totalPrice);
        prescription.setUpdatedBy(updater.getName());

        return prescriptionRepository.save(prescription);
    }

    @Override
    @Transactional
    public Prescription markPrescriptionAsDone(String prescriptionId, UUID pharmacistId) {
        Prescription prescription = getPrescriptionById(prescriptionId);

        if (prescription.getStatus() != 0 && prescription.getStatus() != 1) {
            throw new IllegalArgumentException("Prescription dengan status " + getStatusLabel(prescription.getStatus())
                    + " tidak dapat diproses lagi.");
        }

        Pharmacist pharmacist = pharmacistService.getPharmacistById(pharmacistId);

        boolean allFulfilled = true;
        for (MedicineQuantity mq : prescription.getMedicineQuantities()) {
            int remainingNeeded = mq.getQuantity() - mq.getFulfilledQty();
            if (remainingNeeded > 0) {
                Medicine medicine = mq.getMedicine();
                int currentStock = medicine.getStock();
                int fulfilledNow = Math.min(remainingNeeded, currentStock);

                medicine.setStock(currentStock - fulfilledNow);
                medicineRepository.save(medicine);

                mq.setFulfilledQty(mq.getFulfilledQty() + fulfilledNow);
            }

            if (mq.getFulfilledQty() < mq.getQuantity()) {
                allFulfilled = false;
            }
        }

        prescription.setPharmacist(pharmacist);
        prescription.setUpdatedBy(pharmacist.getName());
        prescription.setStatus(allFulfilled ? 2 : 1); // 2: Done, 1: Waiting for stock

        return prescriptionRepository.save(prescription);
    }

    @Override
    @Transactional
    public Prescription cancelPrescription(String prescriptionId) {
        Prescription prescription = getPrescriptionById(prescriptionId);

        if (prescription.getStatus() != 0 && prescription.getStatus() != 1) {
            throw new IllegalArgumentException(
                    "Prescription hanya dapat dibatalkan apabila masih berstatus Created atau Waiting for stock.");
        }

        // Jika berstatus Waiting for stock (1), kembalikan stok yang sudah terpakai
        if (prescription.getStatus() == 1) {
            for (MedicineQuantity mq : prescription.getMedicineQuantities()) {
                int alreadyFulfilled = mq.getFulfilledQty() != null ? mq.getFulfilledQty() : 0;
                if (alreadyFulfilled > 0) {
                    Medicine medicine = mq.getMedicine();
                    medicine.setStock(medicine.getStock() + alreadyFulfilled);
                    medicineRepository.save(medicine);
                    mq.setFulfilledQty(0);
                }
            }
        }

        prescription.setStatus(3); // 3: Cancelled
        return prescriptionRepository.save(prescription);
    }

    @Override
    public List<MedicineStatisticDTO> getTopMedicineUsage(int month, int year) {
        List<Prescription> allPrescriptions = prescriptionRepository.findAll();
        Map<String, MedicineStatisticDTO> usageMap = new HashMap<>();

        for (Prescription p : allPrescriptions) {
            if (p.getStatus() == 3 || p.getCreatedDate() == null) {
                continue;
            }
            if (p.getCreatedDate().getMonthValue() == month && p.getCreatedDate().getYear() == year) {
                for (MedicineQuantity mq : p.getMedicineQuantities()) {
                    int qty = mq.getQuantity() != null ? mq.getQuantity() : 0;
                    if (qty <= 0) {
                        continue;
                    }
                    Medicine med = mq.getMedicine();
                    usageMap.compute(med.getId(), (id, existing) -> {
                        if (existing == null) {
                            return MedicineStatisticDTO.builder()
                                    .medicineId(med.getId())
                                    .medicineName(med.getName())
                                    .totalQuantity(qty)
                                    .build();
                        }
                        existing.setTotalQuantity(existing.getTotalQuantity() + qty);
                        return existing;
                    });
                }
            }
        }

        return usageMap.values().stream()
                .filter(stat -> stat.getTotalQuantity() > 0)
                .sorted(Comparator.comparingInt(MedicineStatisticDTO::getTotalQuantity).reversed())
                .limit(10)
                .toList();
    }

    @Override
    public String getStatusLabel(Integer status) {
        if (status == null)
            return "-";
        return switch (status) {
            case 0 -> "Created";
            case 1 -> "Waiting for stock";
            case 2 -> "Done";
            case 3 -> "Cancelled";
            default -> "Unknown";
        };
    }

    private void validateNewPatientFields(CreatePrescriptionDTO dto) {
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("Nama pasien wajib diisi.");
        }
        if (dto.getNik() == null || dto.getNik().isBlank()) {
            throw new IllegalArgumentException("NIK pasien wajib diisi.");
        }
        if (patientRepository.existsByNik(dto.getNik().trim())) {
            throw new IllegalArgumentException("NIK " + dto.getNik().trim() + " sudah terdaftar.");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email pasien wajib diisi.");
        }
        if (dto.getBirthDate() == null) {
            throw new IllegalArgumentException("Tanggal lahir pasien wajib diisi.");
        }
        if (dto.getGender() == null) {
            throw new IllegalArgumentException("Jenis kelamin pasien wajib dipilih.");
        }
    }

    private Map<String, Integer> validateAndMergeItems(List<PrescriptionItemDTO> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Minimal harus terdapat 1 obat yang diresepkan.");
        }

        Map<String, Integer> merged = new LinkedHashMap<>();
        for (PrescriptionItemDTO item : items) {
            if (item.getMedicineId() == null || item.getMedicineId().isBlank()) {
                throw new IllegalArgumentException("Silakan pilih obat pada setiap baris resep.");
            }
            if (item.getQuantity() == null || item.getQuantity() < 1) {
                throw new IllegalArgumentException("Kuantitas minimal untuk setiap obat yang diresepkan adalah 1.");
            }
            merged.merge(item.getMedicineId().trim(), item.getQuantity(), Integer::sum);
        }
        return merged;
    }

    private Prescription buildAndSavePrescription(Patient patient, String pharmacistName,
            Map<String, Integer> mergedItems) {
        int totalMedicineQty = mergedItems.values().stream().mapToInt(Integer::intValue).sum();
        String prescriptionId = generateUniquePrescriptionId(totalMedicineQty);

        Prescription prescription = Prescription.builder()
                .id(prescriptionId)
                .patient(patient)
                .pharmacist(null)
                .totalPrice(0L)
                .status(0)
                .createdBy(pharmacistName)
                .updatedBy(pharmacistName)
                .medicineQuantities(new ArrayList<>())
                .build();

        long totalPrice = 0L;
        for (Map.Entry<String, Integer> entry : mergedItems.entrySet()) {
            Medicine medicine = medicineRepository.findByIdAndDeletedAtIsNull(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Obat dengan ID " + entry.getKey() + " tidak ditemukan."));

            int qty = entry.getValue();
            totalPrice += medicine.getPrice() * qty;

            MedicineQuantity mq = MedicineQuantity.builder()
                    .medicine(medicine)
                    .prescription(prescription)
                    .quantity(qty)
                    .fulfilledQty(0)
                    .build();
            prescription.getMedicineQuantities().add(mq);
        }

        prescription.setTotalPrice(totalPrice);
        return prescriptionRepository.save(prescription);
    }

    private String generateUniquePrescriptionId(int totalMedicineQty) {
        int twoDigitQty = totalMedicineQty % 100;
        String qtyPart = String.format("%02d", twoDigitQty);

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        while (true) {
            String dayPart = now.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toUpperCase();
            String timePart = now.format(timeFormatter);
            String candidate = "RES" + qtyPart + dayPart + timePart;

            if (!prescriptionRepository.existsById(candidate)) {
                return candidate;
            }
            now = now.plusSeconds(1);
        }
    }
}