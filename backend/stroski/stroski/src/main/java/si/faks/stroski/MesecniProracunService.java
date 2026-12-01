package si.faks.stroski;

import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
public class MesecniProracunService {

    private final MesecniProracunRepository proracunRepository;
    private final StrosekRepository strosekRepository;

    public MesecniProracunService(MesecniProracunRepository proracunRepository, StrosekRepository strosekRepository) {

        this.proracunRepository = proracunRepository;
        this.strosekRepository = strosekRepository;

    }

    public Optional<MesecniProracun> pridobi(Integer leto, Integer mesec) {
        return proracunRepository.findByLetoAndMesec(leto, mesec);
    }

    public StanjeProracunaDto pridobiStanje(Integer leto, Integer mesec) {

        YearMonth obdobje = YearMonth.of(leto, mesec);

        List<Strosek> stroski = strosekRepository.findByDatumBetween(
            obdobje.atDay(1),
            obdobje.atEndOfMonth()
        );

        BigDecimal poraba = BigDecimal.ZERO;

        for (Strosek strosek : stroski) {
            poraba = poraba.add(BigDecimal.valueOf(strosek.getZnesek()));
        }

        MesecniProracun proracun = pridobi(leto, mesec).orElse(null);

        if (proracun == null) {
            return new StanjeProracunaDto(
                leto, mesec, null, poraba, null, false
            );
        }

        BigDecimal znesekProracuna = proracun.getZnesek();
        BigDecimal preostanek = znesekProracuna.subtract(poraba);
        boolean presezen = poraba.compareTo(znesekProracuna) > 0;

        return new StanjeProracunaDto(
            leto, mesec, znesekProracuna, poraba, preostanek, presezen
        );
    }

    @Transactional
    public MesecniProracun shrani(Integer leto, Integer mesec, BigDecimal znesek) {

        MesecniProracun proracun = proracunRepository.findByLetoAndMesec(leto, mesec).orElse(null);

        if (proracun == null) {
            proracun = new MesecniProracun();
            proracun.setLeto(leto);
            proracun.setMesec(mesec);
        }

        proracun.setZnesek(znesek);

        return proracunRepository.save(proracun);
    }
}