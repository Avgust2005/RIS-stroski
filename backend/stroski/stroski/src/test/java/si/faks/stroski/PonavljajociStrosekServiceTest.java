package si.faks.stroski;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.faks.stroski.PonavljajociStrosek;
import si.faks.stroski.PonavljajociStrosekRepository;
import si.faks.stroski.StrosekRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PonavljajociStrosekServiceTest {

    @Mock
    private PonavljajociStrosekRepository ponavljajociRepo;

    @Mock
    private StrosekRepository strosekRepo;

    @InjectMocks
    private PonavljajociStrosekService service;

    private PonavljajociStrosek narocnina;

    // Priprava vzorčne naročnine pred vsakim testom
    @BeforeEach
    void setUp() {
        narocnina = new PonavljajociStrosek();
        narocnina.setId(1L);
        narocnina.setNaziv("Spotify");
        narocnina.setZnesek(10.99);
        narocnina.setKategorija("Zabava");
        narocnina.setPogostost("MESECNO");
        narocnina.setNaslednjiDatum(LocalDate.now());
        narocnina.setAktiven(true);
    }

    // 1. POZITIVEN TEST: Uspešno shranjevanje veljavne naročnine
    @Test
    @DisplayName("Shrani veljaven ponavljajoči se strošek")
    void dodaj_veljavenStrosek_shraniNarocnino() {
        when(ponavljajociRepo.save(narocnina)).thenReturn(narocnina);

        PonavljajociStrosek rezultat = service.dodaj(narocnina);

        assertEquals("Spotify", rezultat.getNaziv());
        assertTrue(rezultat.isAktiven());
        verify(ponavljajociRepo, times(1)).save(narocnina);
    }

    // 2. NEGATIVEN TEST: Neveljaven znesek (<= 0) vrže napako
    @Test
    @DisplayName("Zavrne ponavljajoči se strošek z negativnim zneskom")
    void dodaj_negativenZnesek_vrzeNapako() {
        narocnina.setZnesek(-10.0);

        assertThrows(IllegalArgumentException.class, () -> service.dodaj(narocnina));
        verify(ponavljajociRepo, never()).save(any());
    }

    // 3. NEGATIVEN TEST: Preklop statusa za neobstoječ ID vrže napako
    @Test
    @DisplayName("Vrže napako pri preklopu statusa za neobstoječ ID")
    void preklopiStatus_neobstojecId_vrzeNapako() {
        when(ponavljajociRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.preklopiStatus(99L));
        verify(ponavljajociRepo, never()).save(any());
    }

    // 4. POZITIVEN TEST: Obdelava zapadle naročnine ustvari strošek in premakne datum
    @Test
    @DisplayName("Obdela zapadlo naročnino in premakne datum za 1 mesec")
    void obdelajZapadleStroske_zapadlaNarocnina_ustvariStrosek() {
        LocalDate danes = LocalDate.now();
        when(ponavljajociRepo.findByAktivenTrueAndNaslednjiDatumLessThanEqual(danes))
                .thenReturn(List.of(narocnina));

        int ustvarjeni = service.obdelajZapadleStroske();

        assertEquals(1, ustvarjeni);
        assertEquals(danes.plusMonths(1), narocnina.getNaslednjiDatum());
        verify(strosekRepo, times(1)).save(any());
    }
}