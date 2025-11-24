package br.com.fiap.blink_test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blink")
@CrossOrigin(origins = "*")
public class BlinkController {

    @Autowired
    private BlinkDetectionService blinkDetectionService;

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Backend funcionando!");
    }

    @PostMapping("/detect")
    public ResponseEntity<BlinkDetectionResponse> detectBlink(
            @RequestBody BlinkDetectionRequest request) {
        
        try {
            BlinkDetectionResponse response = blinkDetectionService.detectBlink(
                request.getImage(),
                request.getThreshold()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/save-session")
    public ResponseEntity<Void> saveSession(
            @RequestBody BlinkSessionDTO session) {
        // TODO: Salvar no banco de dados
        System.out.println("Sessão recebida: " + session.getBlinkCount() + " piscadas");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/history/{userId}")
    public ResponseEntity<?> getHistory(@PathVariable String userId) {
        // TODO: Buscar histórico do banco
        return ResponseEntity.ok().build();
    }
}