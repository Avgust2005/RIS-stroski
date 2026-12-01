package si.faks.stroski;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kategorije")
@CrossOrigin(origins = "*")
public class KategorijaController {

    private final KategorijaService kategorijaService;

    public KategorijaController(KategorijaService kategorijaService) {
        this.kategorijaService = kategorijaService;
    }

    // GET /api/kategorije
    @GetMapping
    public List<Kategorija> vrniVse() {
        return kategorijaService.vrniVse();
    }

    // POST /api/kategorije      telo: { "ime": "Hrana" }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Kategorija dodaj(@RequestBody Kategorija kategorija) {
        return kategorijaService.dodaj(kategorija.getIme());
    }

    // PUT /api/kategorije/1     telo: { "ime": "Transport" }
    @PutMapping("/{id}")
    public Kategorija preimenuj(@PathVariable Long id, @RequestBody Kategorija kategorija) {
        return kategorijaService.preimenuj(id, kategorija.getIme());
    }

    // DELETE /api/kategorije/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void izbrisi(@PathVariable Long id) {
        kategorijaService.izbrisi(id);
    }

    // Vsako napako iz servisa vrnemo kot { "sporocilo": "..." }, da jo frontend lahko prikaže
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> napaka(ResponseStatusException napaka) {
        return ResponseEntity.status(napaka.getStatusCode()).body(Map.of("sporocilo", napaka.getReason()));
    }
}
