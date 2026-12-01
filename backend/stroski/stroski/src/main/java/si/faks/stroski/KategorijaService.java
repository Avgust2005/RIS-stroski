package si.faks.stroski;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class KategorijaService {

    private final KategorijaRepository kategorijaRepository;
    private final StrosekRepository strosekRepository;
    private final PonavljajociStrosekRepository ponavljajociRepository;

    public KategorijaService(KategorijaRepository kategorijaRepository,
                             StrosekRepository strosekRepository,
                             PonavljajociStrosekRepository ponavljajociRepository) {
        this.kategorijaRepository = kategorijaRepository;
        this.strosekRepository = strosekRepository;
        this.ponavljajociRepository = ponavljajociRepository;
    }

    // Vrne vse kategorije
    public List<Kategorija> vrniVse() {
        return kategorijaRepository.findAll();
    }

    // Doda novo kategorijo (SK-1, SK-2, SK-3)
    public Kategorija dodaj(String ime) {
        String novoIme = preveriIme(ime);

        if (kategorijaRepository.existsByImeIgnoreCase(novoIme)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kategorija s tem imenom že obstaja.");
        }

        return kategorijaRepository.save(new Kategorija(novoIme));
    }

    // Preimenuje kategorijo in novo ime zapiše tudi stroškom in naročninam (SK-4)
    @Transactional
    public Kategorija preimenuj(Long id, String ime) {
        Kategorija kategorija = najdi(id);
        String staroIme = kategorija.getIme();
        String novoIme = preveriIme(ime);

        // Če uporabnik ne spremeni samo velikih/malih črk, novo ime ne sme že obstajati
        if (!staroIme.equalsIgnoreCase(novoIme) && kategorijaRepository.existsByImeIgnoreCase(novoIme)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kategorija s tem imenom že obstaja.");
        }

        // Vsem stroškom s starim imenom nastavimo novo ime
        for (Strosek strosek : strosekRepository.findByKategorijaIgnoreCase(staroIme)) {
            strosek.setKategorija(novoIme);
            strosekRepository.save(strosek);
        }

        // Enako za naročnine
        for (PonavljajociStrosek narocnina : ponavljajociRepository.findByKategorijaIgnoreCase(staroIme)) {
            narocnina.setKategorija(novoIme);
            ponavljajociRepository.save(narocnina);
        }

        kategorija.setIme(novoIme);
        return kategorijaRepository.save(kategorija);
    }

    // Izbriše kategorijo, če je ne uporablja noben strošek ali naročnina (SK-5, SK-6)
    public void izbrisi(Long id) {
        Kategorija kategorija = najdi(id);

        long steviloStroskov = strosekRepository.countByKategorijaIgnoreCase(kategorija.getIme());
        long steviloNarocnin = ponavljajociRepository.countByKategorijaIgnoreCase(kategorija.getIme());
        long skupaj = steviloStroskov + steviloNarocnin;

        if (skupaj > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Kategorije ni mogoče izbrisati, ker jo uporablja " + skupaj + " stroškov.");
        }

        kategorijaRepository.delete(kategorija);
    }

    // Poišče kategorijo po id-ju; če je ni, vrže napako 404
    private Kategorija najdi(Long id) {
        Optional<Kategorija> kategorija = kategorijaRepository.findById(id);
        if (kategorija.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Kategorija ne obstaja.");
        }
        return kategorija.get();
    }

    // Preveri, da ime ni prazno ali predolgo, in odstrani presledke na začetku in koncu (SK-2)
    private String preveriIme(String ime) {
        if (ime == null || ime.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ime kategorije je obvezno.");
        }
        if (ime.trim().length() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ime kategorije je lahko dolgo največ 30 znakov.");
        }
        return ime.trim();
    }
}
