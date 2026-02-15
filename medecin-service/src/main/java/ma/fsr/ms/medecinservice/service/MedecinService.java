package ma.fsr.ms.medecinservice.service;

import ma.fsr.ms.medecinservice.model.Medecin;
import ma.fsr.ms.medecinservice.repository.MedecinRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MedecinService {

    private final MedecinRepository medecinRepository;

    public MedecinService(MedecinRepository medecinRepository) {
        this.medecinRepository = medecinRepository;
    }

    // 1. Get all medecins
    public List<Medecin> getAllMedecins() {
        return medecinRepository.findAll();
    }

    // 2. Get medecin by ID
    public Medecin getMedecinById(Long id) {
        return medecinRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Médecin introuvable : id = " + id + "."));
    }

    // 3. Create medecin (with validations)
    public Medecin createMedecin(Medecin medecin) {
        validateMedecin(medecin);
        return medecinRepository.save(medecin);
    }

    // 4. Update medecin
    public Medecin updateMedecin(Long id, Medecin medecinDetails) {
        // Check existence first
        Medecin existingMedecin = getMedecinById(id);

        // Update fields
        existingMedecin.setNom(medecinDetails.getNom());
        existingMedecin.setEmail(medecinDetails.getEmail());
        existingMedecin.setSpecialite(medecinDetails.getSpecialite());

        // Re-validate before saving
        validateMedecin(existingMedecin);
        return medecinRepository.save(existingMedecin);
    }

    // 5. Delete medecin
    public void deleteMedecin(Long id) {
        if (!medecinRepository.existsById(id)) {
            throw new RuntimeException("Médecin introuvable : id = " + id + ".");
        }
        medecinRepository.deleteById(id);
    }

    // --- Validation Rules Implementation ---
    private void validateMedecin(Medecin medecin) {
        // Rule: Le nom est obligatoire
        if (medecin.getNom() == null || medecin.getNom().trim().isEmpty()) {
            throw new RuntimeException("Le nom du médecin est obligatoire.");
        }

        // Rule: L'email est obligatoire
        if (medecin.getEmail() == null || medecin.getEmail().trim().isEmpty()) {
            throw new RuntimeException("L'email du médecin est obligatoire.");
        }

        // Rule: L'email doit contenir @
        if (!medecin.getEmail().contains("@")) {
            throw new RuntimeException("Email du médecin invalide.");
        }

        // Rule: La spécialité est obligatoire
        if (medecin.getSpecialite() == null || medecin.getSpecialite().trim().isEmpty()) {
            throw new RuntimeException("La spécialité du médecin est obligatoire.");
        }
    }
}
