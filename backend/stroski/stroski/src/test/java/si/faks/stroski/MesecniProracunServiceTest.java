package si.faks.stroski;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

//3 test
import java.time.LocalDate;
import java.util.List;

//4 test
import java.time.DateTimeException;

class MesecniProracunServiceTest {

    private MesecniProracunRepository proracunRepository;
    private StrosekRepository strosekRepository;
    private MesecniProracunService service;

    @BeforeEach
    void pripravi() {
        proracunRepository = mock(MesecniProracunRepository.class);
        strosekRepository = mock(StrosekRepository.class);
        service = new MesecniProracunService(proracunRepository, strosekRepository);
    }

    @Test
    void shrani_novProracun_shraniPodatke() {
        //pripravimo 11.2026 - proračun prazen
        when(proracunRepository.findByLetoAndMesec(2026, 11)).thenReturn(Optional.empty());

        //servis pošlje objekt repoziroriju - repozitorij shrani
        when(proracunRepository.save(any(MesecniProracun.class))).thenAnswer(klic -> klic.getArgument(0));

        //nastavimo proračun 500€
        MesecniProracun rezultat = service.shrani(2026, 11, new BigDecimal("500.00"));

        //preverjanje podatkov in klica shranjevanja.
        assertEquals(2026, rezultat.getLeto());
        assertEquals(11, rezultat.getMesec());
        assertEquals(new BigDecimal("500.00"), rezultat.getZnesek());
        verify(proracunRepository).save(rezultat);
    }

    @Test
    void shrani_obstojecProracun_posodobiZnesek() {
        //pripravimo - za 11.2026 že obstaja proračun 500€
        MesecniProracun obstojeci = new MesecniProracun();
        obstojeci.setLeto(2026);
        obstojeci.setMesec(11);
        obstojeci.setZnesek(new BigDecimal("500.00"));

        when(proracunRepository.findByLetoAndMesec(2026, 11)).thenReturn(Optional.of(obstojeci));
        when(proracunRepository.save(obstojeci)).thenReturn(obstojeci);

        //proračun spremenimo na 600 evrov
        MesecniProracun rezultat = service.shrani(2026, 11, new BigDecimal("600.00"));

        //servis uporabi isti objekt in spremeni njegov znesek
        assertSame(obstojeci, rezultat);
        assertEquals(new BigDecimal("600.00"), rezultat.getZnesek());
        assertEquals(2026, rezultat.getLeto());
        assertEquals(11, rezultat.getMesec());
        verify(proracunRepository).save(obstojeci);
    }

    @Test
    void pridobiStanje_presezenProracun_vrneOpozorilo() {
        //pripravimo - proračun je 500 evrov - stroška skupaj znašata 510 evrov.
        MesecniProracun proracun = new MesecniProracun();
        proracun.setLeto(2026);
        proracun.setMesec(11);
        proracun.setZnesek(new BigDecimal("500.00"));

        Strosek prvi = new Strosek("Nakup", 200.0, "Hrana", LocalDate.of(2026, 11, 5));
        Strosek drugi = new Strosek("Vozovnica", 310.0, "Prevoz", LocalDate.of(2026, 11, 10));

        when(proracunRepository.findByLetoAndMesec(2026, 11)).thenReturn(Optional.of(proracun));
        when(strosekRepository.findByDatumBetween(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))).thenReturn(List.of(prvi, drugi));

        //pridobimo stanje za november 2026.
        StanjeProracunaDto rezultat = service.pridobiStanje(2026, 11);

        // preverimo - poraba je 510, preostanek -10 in proračun je presežen
        assertEquals(0, rezultat.poraba().compareTo(new BigDecimal("510.00")));
        assertEquals(0, rezultat.preostanek().compareTo(new BigDecimal("-10.00")));
        assertTrue(rezultat.presezen());
    }

    @Test
    void pridobiStanje_neveljavenMesec_vrzeNapako() {
        //mesec 13 ne obstaja zato pričakujemo izjemo
        assertThrows(DateTimeException.class, () -> service.pridobiStanje(2026, 13));

        //ker ni veljavno servis ne dostopa do repozirtorija
        verifyNoInteractions(proracunRepository, strosekRepository);
    }
}