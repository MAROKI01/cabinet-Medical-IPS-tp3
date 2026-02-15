package ma.fsr.ms.rendezvousservice.service;

import ma.fsr.ms.rendezvousservice.model.RendezVous;
import ma.fsr.ms.rendezvousservice.model.StatutRendezVous;
import ma.fsr.ms.rendezvousservice.repository.RendezVousRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RendezVousService {

    private final RendezVousRepository rendezVousRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${patient.service.url}")
    private String patientServiceUrl;

    @Value("${medecin.service.url}")
    private String medecinServiceUrl;

    public RendezVousService(RendezVousRepository rendezVousRepository) {
        this.rendezVousRepository = rendezVousRepository;
    }

    // 1. Get all rendez-vous
    public List<RendezVous> getAllRendezVous() {
        return rendezVousRepository.findAll();
    }

    // 2. Get rendez-vous by ID
    public RendezVous getRendezVousById(Long id) {
        return rendezVousRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rendez-vous introuvable : id = " + id + "."));
    }

    // 3. Get rendez-vous by patient ID
    public List<RendezVous> getRendezVousByPatientId(Long patientId) {
        return rendezVousRepository.findByPatientId(patientId);
    }

    // 4. Get rendez-vous by medecin ID
    public List<RendezVous> getRendezVousByMedecinId(Long medecinId) {
        return rendezVousRepository.findByMedecinId(medecinId);
    }

    // 5. Create rendez-vous (with validations)
    public RendezVous createRendezVous(RendezVous rendezVous) {
        // Set default statut if not provided
        if (rendezVous.getStatut() == null) {
            rendezVous.setStatut(StatutRendezVous.PLANIFIE);
        }
        validateRendezVous(rendezVous);
        return rendezVousRepository.save(rendezVous);
    }

    // 6. Update rendez-vous
    public RendezVous updateRendezVous(Long id, RendezVous rendezVousDetails) {
        // Check existence first
        RendezVous existingRendezVous = getRendezVousById(id);

        // Update fields
        existingRendezVous.setDateRendezVous(rendezVousDetails.getDateRendezVous());
        existingRendezVous.setPatientId(rendezVousDetails.getPatientId());
        existingRendezVous.setMedecinId(rendezVousDetails.getMedecinId());
        existingRendezVous.setStatut(rendezVousDetails.getStatut());

        // Re-validate before saving
        validateRendezVous(existingRendezVous);
        return rendezVousRepository.save(existingRendezVous);
    }

    // 7. Update statut only
    public RendezVous updateStatut(Long id, StatutRendezVous statut) {
        RendezVous existingRendezVous = getRendezVousById(id);
        if (statut == null) {
            throw new RuntimeException("Le statut du rendez-vous est obligatoire.");
        }
        existingRendezVous.setStatut(statut);
        return rendezVousRepository.save(existingRendezVous);
    }

    // 8. Delete rendez-vous
    public void deleteRendezVous(Long id) {
        if (!rendezVousRepository.existsById(id)) {
            throw new RuntimeException("Rendez-vous introuvable : id = " + id + ".");
        }
        rendezVousRepository.deleteById(id);
    }

    // --- Validation Rules Implementation ---
    private void validateRendezVous(RendezVous rendezVous) {
        // Rule: La date du rendez-vous est obligatoire
        if (rendezVous.getDateRendezVous() == null) {
            throw new RuntimeException("La date du rendez-vous est obligatoire.");
        }

        // Rule: La date doit être dans le futur
        if (rendezVous.getDateRendezVous().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("La date du rendez-vous doit être dans le futur.");
        }

        // Rule: Le patient doit exister
        if (rendezVous.getPatientId() == null) {
            throw new RuntimeException("L'identifiant du patient est obligatoire.");
        }
        if (!patientExists(rendezVous.getPatientId())) {
            throw new RuntimeException("Patient introuvable : id = " + rendezVous.getPatientId() + ".");
        }

        // Rule: Le médecin doit exister
        if (rendezVous.getMedecinId() == null) {
            throw new RuntimeException("L'identifiant du médecin est obligatoire.");
        }
        if (!medecinExists(rendezVous.getMedecinId())) {
            throw new RuntimeException("Médecin introuvable : id = " + rendezVous.getMedecinId() + ".");
        }
    }

    // Simple REST call to check if patient exists
    private boolean patientExists(Long patientId) {
        try {
            String url = patientServiceUrl + "/internal/api/v1/patients/" + patientId;
            restTemplate.getForObject(url, Object.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Simple REST call to check if medecin exists
    private boolean medecinExists(Long medecinId) {
        try {
            String url = medecinServiceUrl + "/internal/api/v1/medecins/" + medecinId;
            restTemplate.getForObject(url, Object.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
