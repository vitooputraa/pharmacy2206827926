package apap.ti.pharmacy2206827926.service;

import apap.ti.pharmacy2206827926.dto.CreateMedicineDTO;
import apap.ti.pharmacy2206827926.dto.RestockItemDTO;
import apap.ti.pharmacy2206827926.model.Medicine;
import apap.ti.pharmacy2206827926.model.Pharmacist;
import apap.ti.pharmacy2206827926.repository.MedicineRepository;
import apap.ti.pharmacy2206827926.repository.PrescriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicineServiceImplTest {

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private PharmacistService pharmacistService;

    @InjectMocks
    private MedicineServiceImpl medicineService;

    private Pharmacist samplePharmacist;
    private Medicine sampleMedicine;

    @BeforeEach
    void setUp() {
        samplePharmacist = Pharmacist.builder()
                .id(UUID.randomUUID())
                .name("Kurnia")
                .email("kurnia@apapmedika.id")
                .gender(false)
                .build();

        sampleMedicine = Medicine.builder()
                .id("MED001")
                .name("Paracetamol")
                .price(29000L)
                .stock(50)
                .description("Obat penurun demam")
                .createdBy("Kurnia")
                .updatedBy("Kurnia")
                .build();
    }

    @Test
    void createMedicine_success() {
        CreateMedicineDTO dto = CreateMedicineDTO.builder()
                .name("Ibuprofen")
                .price(18000L)
                .stock(25)
                .createdBy("Kurnia")
                .description("Pereda nyeri")
                .build();

        when(medicineRepository.existsByNameIgnoreCaseAndDeletedAtIsNull("Ibuprofen")).thenReturn(false);
        when(pharmacistService.getPharmacistByName("Kurnia")).thenReturn(samplePharmacist);
        when(medicineRepository.count()).thenReturn(0L);
        when(medicineRepository.existsById("MED001")).thenReturn(false);
        when(medicineRepository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));

        Medicine created = medicineService.createMedicine(dto);

        assertNotNull(created);
        assertEquals("MED001", created.getId());
        assertEquals("Ibuprofen", created.getName());
        assertEquals(18000L, created.getPrice());
        assertEquals(25, created.getStock());
        assertEquals("Kurnia", created.getCreatedBy());
        verify(medicineRepository, times(1)).save(any(Medicine.class));
    }

    @Test
    void createMedicine_duplicateName_throwsException() {
        CreateMedicineDTO dto = CreateMedicineDTO.builder()
                .name("Paracetamol")
                .price(29000L)
                .stock(10)
                .createdBy("Kurnia")
                .build();

        when(medicineRepository.existsByNameIgnoreCaseAndDeletedAtIsNull("Paracetamol")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> medicineService.createMedicine(dto));

        assertTrue(ex.getMessage().contains("sudah digunakan"));
        verify(medicineRepository, never()).save(any());
    }

    @Test
    void restockMedicines_aggregatesDuplicateRows() {
        List<RestockItemDTO> items = List.of(
                RestockItemDTO.builder().medicineId("MED001").stockAmount(10).build(),
                RestockItemDTO.builder().medicineId("MED001").stockAmount(15).build());

        when(medicineRepository.findByIdAndDeletedAtIsNull("MED001")).thenReturn(Optional.of(sampleMedicine));
        when(medicineRepository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));

        medicineService.restockMedicines(items);

        assertEquals(75, sampleMedicine.getStock());
        verify(medicineRepository, times(1)).save(sampleMedicine);
    }

    @Test
    void softDeleteMedicine_usedInActivePrescription_throwsException() {
        when(medicineRepository.findByIdAndDeletedAtIsNull("MED001")).thenReturn(Optional.of(sampleMedicine));
        when(prescriptionRepository.existsByStatusInAndMedicineQuantities_Medicine_Id(List.of(0, 1), "MED001"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> medicineService.softDeleteMedicine("MED001"));

        assertNull(sampleMedicine.getDeletedAt());
        verify(medicineRepository, never()).save(any());
    }

    @Test
    void softDeleteMedicine_success() {
        when(medicineRepository.findByIdAndDeletedAtIsNull("MED001")).thenReturn(Optional.of(sampleMedicine));
        when(prescriptionRepository.existsByStatusInAndMedicineQuantities_Medicine_Id(List.of(0, 1), "MED001"))
                .thenReturn(false);
        when(medicineRepository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));

        medicineService.softDeleteMedicine("MED001");

        assertNotNull(sampleMedicine.getDeletedAt());
        verify(medicineRepository, times(1)).save(sampleMedicine);
    }
}