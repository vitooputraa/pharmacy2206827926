package apap.ti.pharmacy2206827926.config;

import apap.ti.pharmacy2206827926.model.Medicine;
import apap.ti.pharmacy2206827926.model.Patient;
import apap.ti.pharmacy2206827926.model.Pharmacist;
import apap.ti.pharmacy2206827926.repository.MedicineRepository;
import apap.ti.pharmacy2206827926.repository.PatientRepository;
import apap.ti.pharmacy2206827926.repository.PharmacistRepository;
import lombok.RequiredArgsConstructor;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final PharmacistRepository pharmacistRepository;
    private final MedicineRepository medicineRepository;
    private final PatientRepository patientRepository;

    @Override
    @Transactional
    public void run(String... args) {
        seedPharmacists();
        seedMedicines();
        seedPatients();
    }

    private void seedPharmacists() {
        Faker faker = new Faker(new Locale("id", "ID"));
        int targetCount = (pharmacistRepository.count() == 0) ? 5 : 2;
        int created = 0;
        int attempts = 0;

        while (created < targetCount && attempts < 20) {
            attempts++;
            String fullName = faker.name().firstName() + " " + faker.name().lastName();
            String email = faker.internet().emailAddress(fullName.toLowerCase().replaceAll("\\s+", "."));

            if (!pharmacistRepository.existsByEmailIgnoreCase(email)) {
                Pharmacist pharmacist = Pharmacist.builder()
                        .name(fullName)
                        .email(email)
                        .gender(faker.bool().bool())
                        .createdBy(fullName)
                        .updatedBy(fullName)
                        .build();
                pharmacistRepository.save(pharmacist);
                created++;
            }
        }
    }

    private void seedMedicines() {
        if (medicineRepository.count() > 0) {
            return;
        }

        String defaultCreator = pharmacistRepository.findAll().stream()
                .findFirst()
                .map(Pharmacist::getName)
                .orElse("System Admin");

        List<Medicine> medicines = List.of(
                Medicine.builder()
                        .id("MED001")
                        .name("Paracetamol")
                        .price(29000L)
                        .stock(50)
                        .description("Obat pereda nyeri dan penurun demam untuk dewasa dan anak.")
                        .createdBy(defaultCreator)
                        .updatedBy(defaultCreator)
                        .build(),
                Medicine.builder()
                        .id("MED002")
                        .name("Bodrex")
                        .price(15000L)
                        .stock(60)
                        .description("Obat sakit kepala dan meringankan gejala flu.")
                        .createdBy(defaultCreator)
                        .updatedBy(defaultCreator)
                        .build(),
                Medicine.builder()
                        .id("MED003")
                        .name("OBH Combi")
                        .price(25000L)
                        .stock(40)
                        .description("Sirup obat batuk berdahak dan melegakan tenggorokan.")
                        .createdBy(defaultCreator)
                        .updatedBy(defaultCreator)
                        .build(),
                Medicine.builder()
                        .id("MED004")
                        .name("Amoxicillin")
                        .price(35000L)
                        .stock(30)
                        .description("Antibiotik spektrum luas untuk infeksi bakteri sesuai resep dokter.")
                        .createdBy(defaultCreator)
                        .updatedBy(defaultCreator)
                        .build());

        medicineRepository.saveAll(medicines);
    }

    private void seedPatients() {
        if (patientRepository.count() > 0) {
            return;
        }

        String defaultCreator = pharmacistRepository.findAll().stream()
                .findFirst()
                .map(Pharmacist::getName)
                .orElse("System Admin");

        List<Patient> patients = List.of(
                Patient.builder()
                        .nik("3275938472948127")
                        .name("Upin")
                        .email("upin@apapmedika.id")
                        .gender(false)
                        .birthDate(LocalDate.of(2021, 1, 15))
                        .createdBy(defaultCreator)
                        .updatedBy(defaultCreator)
                        .build(),
                Patient.builder()
                        .nik("3275938472948128")
                        .name("Tok Dalang")
                        .email("tokdalang@apapmedika.id")
                        .gender(false)
                        .birthDate(LocalDate.of(1962, 8, 17))
                        .createdBy(defaultCreator)
                        .updatedBy(defaultCreator)
                        .build());

        patientRepository.saveAll(patients);
    }
}