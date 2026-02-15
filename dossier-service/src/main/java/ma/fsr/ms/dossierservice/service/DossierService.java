package ma.fsr.ms.dossierservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DossierService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${patient.service.url}")
    private String patientServiceUrl;

    @Value("${rendezvous.service.url}")
    private String rendezvousServiceUrl;

    @Value("${consultation.service.url}")
    private String consultationServiceUrl;

    /**
     * Get patient dossier with all rendez-vous and their consultations
     * @param patientId the patient ID
     * @return aggregated dossier as Map
     */
    public Map<String, Object> getDossierPatient(Long patientId) {
        Map<String, Object> dossier = new HashMap<>();

        // 1. Fetch patient
        Object patient = getPatient(patientId);
        if (patient == null) {
            throw new RuntimeException("Patient introuvable : id = " + patientId + ".");
        }
        dossier.put("patient", patient);

        // 2. Fetch rendez-vous of patient
        List<Map<String, Object>> rendezVousList = getRendezVousByPatientId(patientId);
        dossier.put("rendezVous", rendezVousList);

        // 3. Fetch consultations for each rendez-vous
        List<Object> allConsultations = new ArrayList<>();
        for (Map<String, Object> rdv : rendezVousList) {
            Long rdvId = Long.valueOf(rdv.get("id").toString());
            List<Object> consultations = getConsultationsByRendezVousId(rdvId);
            allConsultations.addAll(consultations);
        }
        dossier.put("consultations", allConsultations);

        return dossier;
    }

    // Simple REST call to get patient
    private Object getPatient(Long patientId) {
        try {
            String url = patientServiceUrl + "/internal/api/v1/patients/" + patientId;
            return restTemplate.getForObject(url, Object.class);
        } catch (Exception e) {
            return null;
        }
    }

    // Simple REST call to get rendez-vous by patient ID
    private List<Map<String, Object>> getRendezVousByPatientId(Long patientId) {
        try {
            String url = rendezvousServiceUrl + "/internal/api/v1/rendezvous/patient/" + patientId;
            List<Map<String, Object>> result = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            ).getBody();
            return result != null ? result : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // Simple REST call to get consultations by rendez-vous ID
    private List<Object> getConsultationsByRendezVousId(Long rendezVousId) {
        try {
            String url = consultationServiceUrl + "/internal/api/v1/consultations/rendezvous/" + rendezVousId;
            List<Object> result = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Object>>() {}
            ).getBody();
            return result != null ? result : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
