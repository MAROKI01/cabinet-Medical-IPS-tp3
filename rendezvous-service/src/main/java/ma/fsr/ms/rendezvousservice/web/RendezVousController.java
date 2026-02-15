package ma.fsr.ms.rendezvousservice.web;

import ma.fsr.ms.rendezvousservice.model.RendezVous;
import ma.fsr.ms.rendezvousservice.model.StatutRendezVous;
import ma.fsr.ms.rendezvousservice.service.RendezVousService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/internal/api/v1/rendezvous")
public class RendezVousController {

    private final RendezVousService rendezVousService;

    public RendezVousController(RendezVousService rendezVousService) {
        this.rendezVousService = rendezVousService;
    }

    @GetMapping
    public List<RendezVous> getAllRendezVous() {
        return rendezVousService.getAllRendezVous();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RendezVous> getRendezVousById(@PathVariable Long id) {
        return ResponseEntity.ok(rendezVousService.getRendezVousById(id));
    }

    @GetMapping("/patient/{patientId}")
    public List<RendezVous> getRendezVousByPatientId(@PathVariable Long patientId) {
        return rendezVousService.getRendezVousByPatientId(patientId);
    }

    @GetMapping("/medecin/{medecinId}")
    public List<RendezVous> getRendezVousByMedecinId(@PathVariable Long medecinId) {
        return rendezVousService.getRendezVousByMedecinId(medecinId);
    }

    @PostMapping
    public ResponseEntity<RendezVous> createRendezVous(@RequestBody RendezVous rendezVous) {
        return new ResponseEntity<>(rendezVousService.createRendezVous(rendezVous), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RendezVous> updateRendezVous(@PathVariable Long id, @RequestBody RendezVous rendezVous) {
        return ResponseEntity.ok(rendezVousService.updateRendezVous(id, rendezVous));
    }

    @PatchMapping("/{id}/statut")
    public ResponseEntity<RendezVous> updateStatut(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String statutStr = body.get("statut");
        StatutRendezVous statut = StatutRendezVous.valueOf(statutStr);
        return ResponseEntity.ok(rendezVousService.updateStatut(id, statut));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRendezVous(@PathVariable Long id) {
        rendezVousService.deleteRendezVous(id);
        return ResponseEntity.noContent().build();
    }
}
