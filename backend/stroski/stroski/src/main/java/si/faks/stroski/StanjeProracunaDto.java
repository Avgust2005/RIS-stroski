package si.faks.stroski;

import java.math.BigDecimal;

public record StanjeProracunaDto(
    int leto,
    int mesec,
    BigDecimal proracun,
    BigDecimal poraba,
    BigDecimal preostanek,
    boolean presezen
) {
}