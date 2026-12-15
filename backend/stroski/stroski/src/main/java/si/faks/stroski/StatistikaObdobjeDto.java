package si.faks.stroski;

import java.math.BigDecimal;
import java.util.List;

// Rezultati statistike za izbrano obdobje.
public record StatistikaObdobjeDto(
        String odMeseca,
        String doMeseca,
        BigDecimal skupaj,
        List<MesecnaPoraba> meseci,
        List<PorabaKategorije> kategorije
) {
    public record MesecnaPoraba(String mesec, BigDecimal znesek) {}

    public record PorabaKategorije(String kategorija, BigDecimal znesek) {}
}