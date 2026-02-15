package ma.fsr.ms.dossierservice.web;

import ma.fsr.ms.dossierservice.service.DossierService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/internal/api/v1/dossiers")
public class DossierController {

    private final DossierService dossierService;

    public DossierController(DossierService dossierService) {
        this.dossierService = dossierService;
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<Map<String, Object>> getDossierPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(dossierService.getDossierPatient(patientId));
    }
}
