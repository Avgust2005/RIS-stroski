package si.faks.stroski;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service // Pove Springu, da ta razred vsebuje poslovno logiko.
public class StrosekService {

    private final StrosekRepository strosekRepository;
    private final KategorijaRepository kategorijaRepository; // UZ-5

    // Odvisnost injiciramo preko konstruktorja (najboljša praksa).
    public StrosekService(StrosekRepository strosekRepository, KategorijaRepository kategorijaRepository) {
        this.strosekRepository = strosekRepository;
        this.kategorijaRepository = kategorijaRepository; // UZ-5
    }

    // CREATE (Dodajanje)
    public Strosek dodajStrosek(Strosek strosek) {
        preveriKategorijo(strosek.getKategorija()); // UZ-5
        return strosekRepository.save(strosek);
    }

    // READ (Pridobivanje vseh)
    public List<Strosek> vrniVseStroske() {
        return strosekRepository.findAll();
    }

    // READ (Pridobivanje enega)
    public Strosek vrniStrosekPoIdu(Long id) {
        // Obravnava napake, če podatek ne obstaja
        return strosekRepository.findById(id).orElseThrow(() -> new RuntimeException("Strošek ni najden!"));
    }

    // UPDATE (Posodabljanje)
    public Strosek posodobiStrosek(Long id, Strosek posodobljenStrosek) {
        preveriKategorijo(posodobljenStrosek.getKategorija()); // UZ-5
        Strosek obstojeci = vrniStrosekPoIdu(id); // Najprej preverimo, če obstaja
        obstojeci.setNaziv(posodobljenStrosek.getNaziv());
        obstojeci.setZnesek(posodobljenStrosek.getZnesek());
        obstojeci.setKategorija(posodobljenStrosek.getKategorija());
        obstojeci.setDatum(posodobljenStrosek.getDatum());
        return strosekRepository.save(obstojeci);
    }

    // DELETE (Brisanje)
    public void izbrisiStrosek(Long id) {
        strosekRepository.deleteById(id);
    }

    // UZ-5: strošek lahko ima samo kategorijo, ki obstaja v seznamu kategorij (SK-7)
    private void preveriKategorijo(String kategorija) {
        if (kategorija == null || !kategorijaRepository.existsByImeIgnoreCase(kategorija.trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Izbrana kategorija ne obstaja.");
        }
    }
}