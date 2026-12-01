package si.faks.stroski;

import org.springframework.data.jpa.repository.JpaRepository;
import si.faks.stroski.PonavljajociStrosek;
import java.time.LocalDate;
import java.util.List;

public interface PonavljajociStrosekRepository extends JpaRepository<PonavljajociStrosek, Long> {
    List<PonavljajociStrosek> findByAktivenTrueAndNaslednjiDatumLessThanEqual(LocalDate datum);

    List<PonavljajociStrosek> findByKategorijaIgnoreCase(String kategorija);

    long countByKategorijaIgnoreCase(String kategorija);
}