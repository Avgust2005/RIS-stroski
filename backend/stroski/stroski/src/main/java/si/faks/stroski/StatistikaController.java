package si.faks.stroski;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Map;

@RestController
@RequestMapping("/api/statistika")
@CrossOrigin(origins = "*")
public class StatistikaController {

    private final StatistikaService statistikaService;

    public StatistikaController(StatistikaService statistikaService) {
        this.statistikaService = statistikaService;
    }

    // GET http://localhost:8080/api/statistika?leto=2026&mesec=11
    @GetMapping
    public StatistikaDto vrniStatistiko(@RequestParam int leto, @RequestParam int mesec) {
        if (mesec < 1 || mesec > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mesec mora biti med 1 in 12.");
        }
        return statistikaService.izracunaj(leto, mesec);
    }

    // N-2: GET http://localhost:8080/api/statistika/obdobje?od=2026-11&do=2027-01
    @GetMapping("/obdobje")
    public ResponseEntity<?> pridobiStatistikoZaObdobje(
            @RequestParam(required = false) String od,
            @RequestParam(required = false, name = "do") String doMesec) {

        // SK-5: Manjkajoč začetni ali končni mesec
        if (od == null || od.isBlank() || doMesec == null || doMesec.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("napaka", "Izberite začetni in končni mesec."));
        }

        try {
            YearMonth odMeseca = YearMonth.parse(od);
            YearMonth doMeseca = YearMonth.parse(doMesec);

            // Klic Vidove metode (ki preveri še vrstni red in omejitev 12 mesecev)
            StatistikaObdobjeDto rezultat = statistikaService.izracunajObdobje(odMeseca, doMeseca);
            return ResponseEntity.ok(rezultat);

        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("napaka", "Neveljaven format meseca. Uporabite obliko LLLL-MM (npr. 2026-11)."));
        } catch (IllegalArgumentException e) {
            // SK-4 (začetni > končni) in SK-6 (> 12 mesecev)
            return ResponseEntity.badRequest()
                    .body(Map.of("napaka", e.getMessage()));
        }
    }
}