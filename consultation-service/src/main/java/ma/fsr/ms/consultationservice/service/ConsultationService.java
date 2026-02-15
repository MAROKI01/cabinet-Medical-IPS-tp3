package ma.fsr.ms.consultationservice.service;

import ma.fsr.ms.consultationservice.model.Consultation;
import ma.fsr.ms.consultationservice.repository.ConsultationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${rendezvous.service.url}")
    private String rendezvousServiceUrl;

    public ConsultationService(ConsultationRepository consultationRepository) {
        this.consultationRepository = consultationRepository;
    }

    // 1. Get all consultations
    public List<Consultation> getAllConsultations() {
        return consultationRepository.findAll();
    }

    // 2. Get consultation by ID
    public Consultation getConsultationById(Long id) {
        return consultationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consultation introuvable : id = " + id + "."));
    }

    // 3. Get consultations by rendez-vous ID
    public List<Consultation> getConsultationsByRendezVousId(Long rendezVousId) {
        return consultationRepository.findByRendezVousId(rendezVousId);
    }

    // 4. Create consultation (with validations)
    public Consultation createConsultation(Consultation consultation) {
        validateConsultation(consultation);
        return consultationRepository.save(consultation);
    }

    // 5. Update consultation
    public Consultation updateConsultation(Long id, Consultation consultationDetails) {
        // Check existence first
        Consultation existingConsultation = getConsultationById(id);

        // Update fields
        existingConsultation.setDateConsultation(consultationDetails.getDateConsultation());
        existingConsultation.setRapport(consultationDetails.getRapport());
        existingConsultation.setRendezVousId(consultationDetails.getRendezVousId());

        // Re-validate before saving
        validateConsultation(existingConsultation);
        return consultationRepository.save(existingConsultation);
    }

    // 6. Delete consultation
    public void deleteConsultation(Long id) {
        if (!consultationRepository.existsById(id)) {
            throw new RuntimeException("Consultation introuvable : id = " + id + ".");
        }
        consultationRepository.deleteById(id);
    }

    // --- Validation Rules Implementation ---
    private void validateConsultation(Consultation consultation) {
        // Rule: La date de consultation est obligatoire
        if (consultation.getDateConsultation() == null) {
            throw new RuntimeException("La date de consultation est obligatoire.");
        }

        // Rule: Le rendez-vous doit exister
        if (consultation.getRendezVousId() == null) {
            throw new RuntimeException("L'identifiant du rendez-vous est obligatoire.");
        }

        LocalDateTime rdvDate = getRendezVousDate(consultation.getRendezVousId());
        if (rdvDate == null) {
            throw new RuntimeException("Rendez-vous introuvable : id = " + consultation.getRendezVousId() + ".");
        }

        // Rule: La date de consultation doit être >= date du rendez-vous
        if (consultation.getDateConsultation().isBefore(rdvDate)) {
            throw new RuntimeException("La date de consultation ne peut pas être antérieure à la date du rendez-vous.");
        }

        // Rule: Le rapport doit avoir au moins 10 caractères
        if (consultation.getRapport() == null || consultation.getRapport().length() < 10) {
            throw new RuntimeException("Le rapport doit contenir au moins 10 caractères.");
        }
    }

    // Simple REST call to get rendez-vous date
    private LocalDateTime getRendezVousDate(Long rendezVousId) {
        try {
            String url = rendezvousServiceUrl + "/internal/api/v1/rendezvous/" + rendezVousId;
            Map<String, Object> rdv = restTemplate.getForObject(url, Map.class);
            if (rdv != null && rdv.get("dateRendezVous") != null) {
                return LocalDateTime.parse(rdv.get("dateRendezVous").toString());
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
