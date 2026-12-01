package si.faks.stroski;

import org.springframework.stereotype.Service;
import si.faks.stroski.PonavljajociStrosek;
import si.faks.stroski.Strosek;
import si.faks.stroski.PonavljajociStrosekRepository;
import si.faks.stroski.StrosekRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class PonavljajociStrosekService {

    private final PonavljajociStrosekRepository ponavljajociRepo;
    private final StrosekRepository strosekRepo;

    public PonavljajociStrosekService(PonavljajociStrosekRepository ponavljajociRepo, StrosekRepository strosekRepo) {
        this.ponavljajociRepo = ponavljajociRepo;
        this.strosekRepo = strosekRepo;
    }

    public List<PonavljajociStrosek> pridobiVse() {
        return ponavljajociRepo.findAll();
    }

    public PonavljajociStrosek dodaj(PonavljajociStrosek ps) {
        if (ps.getZnesek() <= 0 || ps.getNaziv() == null || ps.getNaziv().isBlank() || ps.getNaslednjiDatum() == null) {
            throw new IllegalArgumentException("Vsa polja so obvezna, znesek pa mora biti večji od 0.");
        }
        ps.setAktiven(true);
        return ponavljajociRepo.save(ps);
    }

    public PonavljajociStrosek preklopiStatus(Long id) {
        PonavljajociStrosek ps = ponavljajociRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Ponavljajoči strošek ni najden."));
        ps.setAktiven(!ps.isAktiven());
        return ponavljajociRepo.save(ps);
    }

    public void izbrisi(Long id) {
        ponavljajociRepo.deleteById(id);
    }

    public int obdelajZapadleStroske() {
        LocalDate danes = LocalDate.now();
        List<PonavljajociStrosek> zapadli = ponavljajociRepo.findByAktivenTrueAndNaslednjiDatumLessThanEqual(danes);
        int stevecUstvarjenih = 0;

        for (PonavljajociStrosek ps : zapadli) {
            while (!ps.getNaslednjiDatum().isAfter(danes)) {
                Strosek novStrosek = new Strosek();
                novStrosek.setNaziv(ps.getNaziv() + " (naročnina)");
                novStrosek.setZnesek(ps.getZnesek());
                novStrosek.setKategorija(ps.getKategorija());
                novStrosek.setDatum(ps.getNaslednjiDatum());
                strosekRepo.save(novStrosek);
                stevecUstvarjenih++;

                if ("TEDENSKO".equalsIgnoreCase(ps.getPogostost())) {
                    ps.setNaslednjiDatum(ps.getNaslednjiDatum().plusWeeks(1));
                } else {
                    ps.setNaslednjiDatum(ps.getNaslednjiDatum().plusMonths(1));
                }
            }
            ponavljajociRepo.save(ps);
        }
        return stevecUstvarjenih;
    }
}