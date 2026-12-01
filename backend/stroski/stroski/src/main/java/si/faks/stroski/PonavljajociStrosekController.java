package si.faks.stroski;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.faks.stroski.PonavljajociStrosek;
import si.faks.stroski.PonavljajociStrosekService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ponavljajoci-stroski")
@CrossOrigin(origins = "*")
public class PonavljajociStrosekController {

    private final PonavljajociStrosekService service;

    public PonavljajociStrosekController(PonavljajociStrosekService service) {
        this.service = service;
    }

    @GetMapping
    public List<PonavljajociStrosek> getAll() {
        return service.pridobiVse();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody PonavljajociStrosek ps) {
        try {
            return ResponseEntity.ok(service.dodaj(ps));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("napaka", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public PonavljajociStrosek toggleStatus(@PathVariable Long id) {
        return service.preklopiStatus(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.izbrisi(id);
    }

    @PostMapping("/generiraj")
    public Map<String, Integer> generirajZapadle() {
        int ustvarjeni = service.obdelajZapadleStroske();
        return Map.of("ustvarjeni", ustvarjeni);
    }
}