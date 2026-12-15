package si.faks.stroski;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatistikaObdobjeTest {

    @Mock
    private StrosekRepository strosekRepository;

    @InjectMocks
    private StatistikaService statistikaService;

    private StatistikaController statistikaController;

    @BeforeEach
    void setUp() {
        statistikaController = new StatistikaController(statistikaService);
    }

    private Strosek ustvariStrosek(String naziv, double znesek, String kategorija, LocalDate datum) {
        Strosek s = new Strosek();
        s.setNaziv(naziv);
        s.setZnesek(znesek);
        s.setKategorija(kategorija);
        s.setDatum(datum);
        return s;
    }

    // SK-1 & SK-2: Poraba po mesecih (tudi 0 €), prehod čez leto in poraba po kategorijah
    @Test
    @DisplayName("SK-1 & SK-2: Izračuna skupno porabo, mesece čez novo leto (tudi 0 €) in kategorije")
    void izracunajObdobje_prehodCezLetoInKategorije_vrnePravilneVsote() {
        YearMonth od = YearMonth.of(2026, 11);
        YearMonth doMeseca = YearMonth.of(2027, 1);

        List<Strosek> vzorcniStroski = List.of(
                ustvariStrosek("Trgovina", 100.0, "Hrana", LocalDate.of(2026, 11, 10)),
                ustvariStrosek("Kosilo", 50.0, "  hrana ", LocalDate.of(2026, 11, 20)),
                ustvariStrosek("Gorivo", 80.0, "Prevoz", LocalDate.of(2026, 12, 15))
        );

        when(strosekRepository.findByDatumBetween(od.atDay(1), doMeseca.atEndOfMonth()))
                .thenReturn(vzorcniStroski);

        StatistikaObdobjeDto rezultat = statistikaService.izracunajObdobje(od, doMeseca);

        // Skupaj = 230.0
        assertEquals(0, BigDecimal.valueOf(230.0).compareTo(rezultat.skupaj()));

        // 3 meseci v pravilnem vrstnem redu (november 150, december 80, januar 0)
        assertEquals(3, rezultat.meseci().size());
        assertEquals("2026-11", rezultat.meseci().get(0).mesec());
        assertEquals(0, BigDecimal.valueOf(150.0).compareTo(rezultat.meseci().get(0).znesek()));
        assertEquals("2026-12", rezultat.meseci().get(1).mesec());
        assertEquals(0, BigDecimal.valueOf(80.0).compareTo(rezultat.meseci().get(1).znesek()));
        assertEquals("2027-01", rezultat.meseci().get(2).mesec());
        assertEquals(0, BigDecimal.ZERO.compareTo(rezultat.meseci().get(2).znesek()));

        // 2 kategoriji urejeni po abecedi (Hrana 150, Prevoz 80)
        assertEquals(2, rezultat.kategorije().size());
        assertEquals("Hrana", rezultat.kategorije().get(0).kategorija());
        assertEquals(0, BigDecimal.valueOf(150.0).compareTo(rezultat.kategorije().get(0).znesek()));
        assertEquals("Prevoz", rezultat.kategorije().get(1).kategorija());
        assertEquals(0, BigDecimal.valueOf(80.0).compareTo(rezultat.kategorije().get(1).znesek()));
    }

    // SK-3: Obdobje brez stroškov
    @Test
    @DisplayName("SK-3: Obdobje brez stroškov vrne skupno porabo 0 in prazne kategorije")
    void izracunajObdobje_brezStroskov_vrneNic() {
        YearMonth od = YearMonth.of(2026, 5);
        YearMonth doMeseca = YearMonth.of(2026, 6);

        when(strosekRepository.findByDatumBetween(od.atDay(1), doMeseca.atEndOfMonth()))
                .thenReturn(List.of());

        StatistikaObdobjeDto rezultat = statistikaService.izracunajObdobje(od, doMeseca);

        assertEquals(0, BigDecimal.ZERO.compareTo(rezultat.skupaj()));
        assertEquals(2, rezultat.meseci().size());
        assertEquals(0, BigDecimal.ZERO.compareTo(rezultat.meseci().get(0).znesek()));
        assertTrue(rezultat.kategorije().isEmpty());
    }

    // SK-4: Napačen vrstni red mesecev (začetni po končnem) -> HTTP 400
    @Test
    @DisplayName("SK-4: Začetni mesec po končnem vrne napako HTTP 400")
    void api_zacetniPoKoncnem_vrneBadRequest() {
        ResponseEntity<?> odziv = statistikaController.pridobiStatistikoZaObdobje("2026-12", "2026-11");

        assertEquals(HttpStatus.BAD_REQUEST, odziv.getStatusCode());
        assertEquals("Začetni mesec ne sme biti za končnim.", ((Map<?, ?>) odziv.getBody()).get("napaka"));
        verifyNoInteractions(strosekRepository);
    }

    // SK-5: Manjkajoče obdobje -> HTTP 400
    @Test
    @DisplayName("SK-5: Manjkajoči začetni ali končni mesec vrne napako HTTP 400")
    void api_manjkajociMesec_vrneBadRequest() {
        ResponseEntity<?> odziv = statistikaController.pridobiStatistikoZaObdobje("2026-11", "");

        assertEquals(HttpStatus.BAD_REQUEST, odziv.getStatusCode());
        assertEquals("Izberite začetni in končni mesec.", ((Map<?, ?>) odziv.getBody()).get("napaka"));
        verifyNoInteractions(strosekRepository);
    }

    // SK-6: Predolgo obdobje (13 mesecev) -> HTTP 400
    @Test
    @DisplayName("SK-6: Obdobje daljše od 12 mesecev (13 mesecev) vrne napako HTTP 400")
    void api_predolgoObdobje_vrneBadRequest() {
        ResponseEntity<?> odziv = statistikaController.pridobiStatistikoZaObdobje("2026-01", "2027-01");

        assertEquals(HttpStatus.BAD_REQUEST, odziv.getStatusCode());
        assertEquals("Izberete lahko največ 12 mesecev.", ((Map<?, ?>) odziv.getBody()).get("napaka"));
        verifyNoInteractions(strosekRepository);
    }
}