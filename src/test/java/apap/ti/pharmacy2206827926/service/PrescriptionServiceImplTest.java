package apap.ti.pharmacy2206827926.service;

import apap.ti.pharmacy2206827926.dto.CreatePrescriptionDTO;
import apap.ti.pharmacy2206827926.dto.MedicineStatisticDTO;
import apap.ti.pharmacy2206827926.dto.PrescriptionItemDTO;
import apap.ti.pharmacy2206827926.model.*;
import apap.ti.pharmacy2206827926.repository.MedicineRepository;
import apap.ti.pharmacy2206827926.repository.PatientRepository;
import apap.ti.pharmacy2206827926.repository.PrescriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrescriptionServiceImplTest {

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private MedicineRepository medicineRepository;

    @Mock
    private PharmacistService pharmacistService;

    @Mock
    private PatientService patientService;

    @InjectMocks
    private PrescriptionServiceImpl prescriptionService;

    private Pharmacist pharmacist;
    private Patient patient;
    private Medicine paracetamol;
    private Medicine bodrex;

    @BeforeEach
    void setUp() {
        pharmacist = Pharmacist.builder()
                .id(UUID.randomUUID())
                .name("Dr Salih")
                .email("salih@apapmedika.id")
                .gender(true)
                .build();

        patient = Patient.builder()
                .id(UUID.randomUUID())
                .nik("3275938472948127")
                .name("Upin")
                .email("upin@apapmedika.id")
                .gender(false)
                .birthDate(LocalDate.of(2021, 1, 15))
                .build();

        paracetamol = Medicine.builder()
                .id("MED001")
                .name("Paracetamol")
                .price(20000L)
                .stock(10)
                .build();

        bodrex = Medicine.builder()
                .id("MED002")
                .name("Bodrex")
                .price(15000L)
                .stock(5)
                .build();
    }

    @Test
    void createPrescriptionForRegisteredPatient_mergesDuplicateItemsAndGenerates16CharId() {
        CreatePrescriptionDTO dto = CreatePrescriptionDTO.builder()
                .createdBy("Dr Salih")
                .items(List.of(
                        PrescriptionItemDTO.builder().medicineId("MED001").quantity(2).build(),
                        PrescriptionItemDTO.builder().medicineId("MED001").quantity(3).build(),
                        PrescriptionItemDTO.builder().medicineId("MED002").quantity(1).build()))
                .build();

        when(patientService.getById(patient.getId())).thenReturn(patient);
        when(pharmacistService.getPharmacistByName("Dr Salih")).thenReturn(pharmacist);
        when(prescriptionRepository.existsById(anyString())).thenReturn(false);
        when(medicineRepository.findByIdAndDeletedAtIsNull("MED001")).thenReturn(Optional.of(paracetamol));
        when(medicineRepository.findByIdAndDeletedAtIsNull("MED002")).thenReturn(Optional.of(bodrex));
        when(prescriptionRepository.save(any(Prescription.class))).thenAnswer(inv -> inv.getArgument(0));

        Prescription created = prescriptionService.createPrescriptionForRegisteredPatient(patient.getId(), dto);

        assertNotNull(created.getId());
        assertEquals(16, created.getId().length());
        assertTrue(created.getId().startsWith("RES06"));
        assertEquals(0, created.getStatus());
        assertEquals(2, created.getMedicineQuantities().size());
        assertEquals(115000L, created.getTotalPrice()); // (5 * 20,000) + (1 * 15,000)
    }

    @Test
    void markPrescriptionAsDone_sufficientStock_setsStatusDone() {
        Prescription prescription = Prescription.builder()
                .id("RES04FRI10:00:00")
                .patient(patient)
                .status(0)
                .totalPrice(80000L)
                .medicineQuantities(new ArrayList<>())
                .build();

        MedicineQuantity mq = MedicineQuantity.builder()
                .medicine(paracetamol)
                .prescription(prescription)
                .quantity(4)
                .fulfilledQty(0)
                .build();
        prescription.getMedicineQuantities().add(mq);

        when(prescriptionRepository.findById("RES04FRI10:00:00")).thenReturn(Optional.of(prescription));
        when(pharmacistService.getPharmacistById(pharmacist.getId())).thenReturn(pharmacist);
        when(prescriptionRepository.save(any(Prescription.class))).thenAnswer(inv -> inv.getArgument(0));

        Prescription result = prescriptionService.markPrescriptionAsDone("RES04FRI10:00:00", pharmacist.getId());

        assertEquals(2, result.getStatus());
        assertEquals(4, mq.getFulfilledQty());
        assertEquals(6, paracetamol.getStock());
        assertEquals(pharmacist, result.getPharmacist());
    }

    @Test
    void markPrescriptionAsDone_partialStock_setsStatusWaitingForStock() {
        Prescription prescription = Prescription.builder()
                .id("RES15FRI10:05:00")
                .patient(patient)
                .status(0)
                .totalPrice(300000L)
                .medicineQuantities(new ArrayList<>())
                .build();

        MedicineQuantity mq = MedicineQuantity.builder()
                .medicine(paracetamol)
                .prescription(prescription)
                .quantity(15)
                .fulfilledQty(0)
                .build();
        prescription.getMedicineQuantities().add(mq);

        when(prescriptionRepository.findById("RES15FRI10:05:00")).thenReturn(Optional.of(prescription));
        when(pharmacistService.getPharmacistById(pharmacist.getId())).thenReturn(pharmacist);
        when(prescriptionRepository.save(any(Prescription.class))).thenAnswer(inv -> inv.getArgument(0));

        Prescription result = prescriptionService.markPrescriptionAsDone("RES15FRI10:05:00", pharmacist.getId());

        assertEquals(1, result.getStatus());
        assertEquals(10, mq.getFulfilledQty());
        assertEquals(0, paracetamol.getStock());
    }

    @Test
    void cancelPrescription_waitingForStock_restoresStockAndSetsCancelled() {
        paracetamol.setStock(0);
        Prescription prescription = Prescription.builder()
                .id("RES15FRI10:05:00")
                .patient(patient)
                .status(1)
                .totalPrice(300000L)
                .medicineQuantities(new ArrayList<>())
                .build();

        MedicineQuantity mq = MedicineQuantity.builder()
                .medicine(paracetamol)
                .prescription(prescription)
                .quantity(15)
                .fulfilledQty(10)
                .build();
        prescription.getMedicineQuantities().add(mq);

        when(prescriptionRepository.findById("RES15FRI10:05:00")).thenReturn(Optional.of(prescription));
        when(prescriptionRepository.save(any(Prescription.class))).thenAnswer(inv -> inv.getArgument(0));

        Prescription cancelled = prescriptionService.cancelPrescription("RES15FRI10:05:00");

        assertEquals(3, cancelled.getStatus());
        assertEquals(0, mq.getFulfilledQty());
        assertEquals(10, paracetamol.getStock());
    }

    @Test
    void getTopMedicineUsage_filtersMonthYearAndExcludesCancelled() {
        Prescription validNov = Prescription.builder()
                .id("RES05FRI11:00:00")
                .status(2)
                .createdDate(LocalDateTime.of(2026, 11, 10, 11, 0))
                .medicineQuantities(List.of(
                        MedicineQuantity.builder().medicine(paracetamol).quantity(5).fulfilledQty(5).build(),
                        MedicineQuantity.builder().medicine(bodrex).quantity(2).fulfilledQty(2).build()))
                .build();

        Prescription cancelledNov = Prescription.builder()
                .id("RES09FRI12:00:00")
                .status(3)
                .createdDate(LocalDateTime.of(2026, 11, 12, 12, 0))
                .medicineQuantities(List.of(
                        MedicineQuantity.builder().medicine(bodrex).quantity(9).fulfilledQty(0).build()))
                .build();

        when(prescriptionRepository.findAll()).thenReturn(List.of(validNov, cancelledNov));

        List<MedicineStatisticDTO> stats = prescriptionService.getTopMedicineUsage(11, 2026);

        assertEquals(2, stats.size());
        assertEquals("Paracetamol", stats.get(0).getMedicineName());
        assertEquals(5, stats.get(0).getTotalQuantity());
        assertEquals("Bodrex", stats.get(1).getMedicineName());
        assertEquals(2, stats.get(1).getTotalQuantity());
    }
}