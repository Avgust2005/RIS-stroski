package si.faks.stroski;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit testi za KategorijaService (UZ-5: Upravljanje kategorij stroškov).
 *
 * Baze ne uporabljamo: repozitorije zamenjamo z lažnimi objekti (@Mock),
 * ki jim sami povemo, kaj naj vrnejo. Tako testiramo samo logiko servisa.
 */
@ExtendWith(MockitoExtension.class) // vklopi Mockito za @Mock in @InjectMocks
class KategorijaServiceTest {

    @Mock
    private KategorijaRepository kategorijaRepository;

    @Mock
    private StrosekRepository strosekRepository;

    @Mock
    private PonavljajociStrosekRepository ponavljajociRepository;

    // Pravi servis, v katerega Mockito vstavi zgornje tri lažne repozitorije
    @InjectMocks
    private KategorijaService kategorijaService;

    @Test
    @DisplayName("Dodajanje: veljavno ime se shrani")
    void dodaj_veljavnoIme_shraniKategorijo() {
        // Priprava: "Hrana" še ne obstaja, save vrne kategorijo, ki jo dobi
        when(kategorijaRepository.existsByImeIgnoreCase("Hrana")).thenReturn(false);
        when(kategorijaRepository.save(any(Kategorija.class))).thenAnswer(klic -> klic.getArgument(0));

        // Izvedba
        Kategorija rezultat = kategorijaService.dodaj("Hrana");

        // Preverjanje: kategorija ima pravo ime in je bila shranjena
        assertEquals("Hrana", rezultat.getIme());
        verify(kategorijaRepository).save(any(Kategorija.class));
    }

    @Test
    @DisplayName("Dodajanje: prazno ime vrne napako 400")
    void dodaj_praznoIme_vrzeNapako400() {
        // Izvedba in preverjanje: pričakujemo napako
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> kategorijaService.dodaj(""));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        // nič se ne sme shraniti
        verify(kategorijaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Dodajanje: ime, ki že obstaja, vrne napako 409")
    void dodaj_obstojeceIme_vrzeNapako409() {
        // Priprava: "Hrana" že obstaja
        when(kategorijaRepository.existsByImeIgnoreCase("Hrana")).thenReturn(true);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> kategorijaService.dodaj("Hrana"));

        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        verify(kategorijaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Brisanje: neuporabljena kategorija se izbriše")
    void izbrisi_neuporabljenaKategorija_seIzbrise() {
        // Priprava: kategorija z id 1 obstaja, ne uporablja je noben strošek ali naročnina
        Kategorija darila = new Kategorija("Darila");
        when(kategorijaRepository.findById(1L)).thenReturn(Optional.of(darila));
        when(strosekRepository.countByKategorijaIgnoreCase("Darila")).thenReturn(0L);
        when(ponavljajociRepository.countByKategorijaIgnoreCase("Darila")).thenReturn(0L);

        // Izvedba
        kategorijaService.izbrisi(1L);

        // Preverjanje: kategorija je bila izbrisana
        verify(kategorijaRepository).delete(darila);
    }

    @Test
    @DisplayName("Brisanje: kategorija v uporabi vrne napako 409 in se ne izbriše")
    void izbrisi_uporabljenaKategorija_vrzeNapako409() {
        // Priprava: kategorijo "Hrana" uporabljata 2 stroška
        Kategorija hrana = new Kategorija("Hrana");
        when(kategorijaRepository.findById(2L)).thenReturn(Optional.of(hrana));
        when(strosekRepository.countByKategorijaIgnoreCase("Hrana")).thenReturn(2L);
        when(ponavljajociRepository.countByKategorijaIgnoreCase("Hrana")).thenReturn(0L);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> kategorijaService.izbrisi(2L));

        // Preverjanje: napaka 409 in brisanja ni bilo
        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        verify(kategorijaRepository, never()).delete(any());
    }
}