package si.faks.stroski;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.TreeMap;

@Service
public class StatistikaService {

    private final StrosekRepository strosekRepository;

    public StatistikaService(StrosekRepository strosekRepository) {
        this.strosekRepository = strosekRepository;
    }

    public StatistikaDto izracunaj(int leto, int mesec) {
        YearMonth izbraniMesec = YearMonth.of(leto, mesec);
        LocalDate prviDan = izbraniMesec.atDay(1);
        LocalDate zadnjiDan = izbraniMesec.atEndOfMonth();

        // 1. Iz baze preberemo samo stroške izbranega meseca
        List<Strosek> stroski = strosekRepository.findByDatumBetween(prviDan, zadnjiDan);

        // 2. Skupna vsota vseh stroškov v mesecu
        double skupaj = 0;
        for (Strosek s : stroski) {
            skupaj = skupaj + s.getZnesek();
        }

        // 3. Vsota za vsak dan v mesecu (dan brez stroškov ima vsoto 0)
        List<StatistikaDto.DnevnaPoraba> dnevi = new ArrayList<>();
        for (int dan = 1; dan <= izbraniMesec.lengthOfMonth(); dan++) {
            double vsotaDneva = 0;
            for (Strosek s : stroski) {
                if (s.getDatum().getDayOfMonth() == dan) {
                    vsotaDneva = vsotaDneva + s.getZnesek();
                }
            }
            dnevi.add(new StatistikaDto.DnevnaPoraba(dan, naDveDecimalki(vsotaDneva)));
        }

        // 4. Vsota za vsako kategorijo (ključ = ime kategorije, vrednost = vsota)
        Map<String, Double> vsotePoKategorijah = new HashMap<>();
        for (Strosek s : stroski) {
            String kategorija = urediIme(s.getKategorija());
            double dosedanjaVsota = vsotePoKategorijah.getOrDefault(kategorija, 0.0);
            vsotePoKategorijah.put(kategorija, dosedanjaVsota + s.getZnesek());
        }

        // 5. Za vsako kategorijo izračunamo še delež v odstotkih
        List<StatistikaDto.PorabaKategorije> kategorije = new ArrayList<>();
        for (String kategorija : vsotePoKategorijah.keySet()) {
            double znesek = vsotePoKategorijah.get(kategorija);
            double delez = znesek / skupaj * 100;
            kategorije.add(new StatistikaDto.PorabaKategorije(
                    kategorija, naDveDecimalki(znesek), naEnoDecimalko(delez)));
        }

        return new StatistikaDto(leto, mesec, naDveDecimalki(skupaj), dnevi, kategorije);
    }

    public StatistikaObdobjeDto izracunajObdobje(
        YearMonth odMeseca, YearMonth doMeseca) {

        // Preverimo ali je obdobje veljavno
        if (odMeseca == null || doMeseca == null) {
            throw new IllegalArgumentException("Izberite začetni in končni mesec.");
        }

        if (odMeseca.isAfter(doMeseca)) {
            throw new IllegalArgumentException(
                    "Začetni mesec ne sme biti za končnim.");
        }

        long steviloMesecev = ChronoUnit.MONTHS.between(odMeseca, doMeseca) + 1;

        if (steviloMesecev > 12) {
            throw new IllegalArgumentException(
                    "Izberete lahko največ 12 mesecev.");
        }

        // LinkedHashMap ohrani vrstni red mesecev
        Map<String, BigDecimal> vsotePoMesecih = new LinkedHashMap<>();

        // Vključimo tudi mesece ki nimajo stroškov
        for (int i = 0; i < steviloMesecev; i++) {
            String mesec = odMeseca.plusMonths(i).toString();
            vsotePoMesecih.put(mesec, BigDecimal.ZERO);
        }

        // Kategorije uredimo po imenu
        Map<String, BigDecimal> vsotePoKategorijah = new TreeMap<>();

        List<Strosek> stroski = strosekRepository.findByDatumBetween(
                odMeseca.atDay(1),
                doMeseca.atEndOfMonth());

        BigDecimal skupaj = BigDecimal.ZERO;

        // Vsak strošek prištejemo skupni in mesečni in kategorijski porabi.
        for (Strosek strosek : stroski) {
            BigDecimal znesek = BigDecimal.valueOf(strosek.getZnesek());
            skupaj = skupaj.add(znesek);

            String mesec = YearMonth.from(strosek.getDatum()).toString();
            BigDecimal dosedanjaMesecnaPoraba = vsotePoMesecih.get(mesec);
            vsotePoMesecih.put(mesec, dosedanjaMesecnaPoraba.add(znesek));

            String kategorija = urediIme(strosek.getKategorija());
            BigDecimal dosedanjaPorabaKategorije =
                    vsotePoKategorijah.getOrDefault(kategorija, BigDecimal.ZERO);
            vsotePoKategorijah.put(
                    kategorija, dosedanjaPorabaKategorije.add(znesek));
        }

        // Iz vsot pripravimo seznama za rezultat
        List<StatistikaObdobjeDto.MesecnaPoraba> meseci = new ArrayList<>();

        for (String mesec : vsotePoMesecih.keySet()) {
            meseci.add(new StatistikaObdobjeDto.MesecnaPoraba(
                    mesec, vsotePoMesecih.get(mesec)));
        }

        List<StatistikaObdobjeDto.PorabaKategorije> kategorije =
                new ArrayList<>();

        for (String kategorija : vsotePoKategorijah.keySet()) {
            kategorije.add(new StatistikaObdobjeDto.PorabaKategorije(
                    kategorija, vsotePoKategorijah.get(kategorija)));
        }

        return new StatistikaObdobjeDto(
                odMeseca.toString(),
                doMeseca.toString(),
                skupaj,
                meseci,
                kategorije);
    }

    // "  hrana " in "Hrana" postaneta isto ime: "Hrana"
    private String urediIme(String kategorija) {
        if (kategorija == null || kategorija.isBlank()) {
            return "Brez kategorije";
        }
        String ime = kategorija.trim().toLowerCase();
        return ime.substring(0, 1).toUpperCase() + ime.substring(1);
    }

    private double naDveDecimalki(double vrednost) {
        return Math.round(vrednost * 100) / 100.0;   // 12.345 -> 12.35
    }

    private double naEnoDecimalko(double vrednost) {
        return Math.round(vrednost * 10) / 10.0;     // 66.666 -> 66.7
    }
}
