package ma.fsr.ms.patientservice.service;

import ma.fsr.ms.patientservice.model.Patient;
import ma.fsr.ms.patientservice.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static java.lang.System.out;

@Service
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // 1. Get all patients [cite: 61]
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    // 2. Get patient by ID (Rule: Throw error if not found) [cite: 62, 73]
    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient introuvable: id = " + id));
    }

    // 3. Create patient (with validations) [cite: 69]
    public Patient createPatient(Patient patient) {
        validatePatient(patient);
        return patientRepository.save(patient);
    }

    // 4. Update patient [cite: 70]
    public Patient updatePatient(Long id, Patient patientDetails) {
        // Check existence first
        Patient existingPatient = getPatientById(id);

        // Update fields
        existingPatient.setNom(patientDetails.getNom());
        existingPatient.setPrenom(patientDetails.getPrenom());
        existingPatient.setEmail(patientDetails.getEmail());
        existingPatient.setTelephone(patientDetails.getTelephone());
        existingPatient.setDateNaissance(patientDetails.getDateNaissance());

        // Re-validate before saving
        validatePatient(existingPatient);
        return patientRepository.save(existingPatient);
    }

    // 5. Delete patient [cite: 71]
    public void deletePatient(Long id) {
        if (!patientRepository.existsById(id)) {
            throw new RuntimeException("Patient introuvable: id = " + id);
        }
        patientRepository.deleteById(id);
    }

    // --- Validation Rules Implementation  ---
    private void validatePatient(Patient patient) {
        // Rule: Le nom est obligatoire
        if (patient.getNom() == null || patient.getNom().trim().isEmpty()) {
            throw new RuntimeException("Le nom du patient est obligatoire.");
        }

        // Rule: Le téléphone est obligatoire
        if (patient.getTelephone() == null || patient.getTelephone().trim().isEmpty()) {
            throw new RuntimeException("Le téléphone du patient est obligatoire.");
        }

        // Rule: La date de naissance ne peut pas être dans le futur
        if (patient.getDateNaissance() != null && patient.getDateNaissance().isAfter(LocalDate.now())) {
            throw new RuntimeException("La date de naissance ne peut pas être future");
        }
    }
}