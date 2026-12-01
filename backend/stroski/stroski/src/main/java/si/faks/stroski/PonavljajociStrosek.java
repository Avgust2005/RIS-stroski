package si.faks.stroski;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "ponavljajoci_stroski")
public class PonavljajociStrosek {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String naziv;
    private double znesek;
    private String kategorija;
    private String pogostost; // "TEDENSKO" ali "MESECNO"
    private LocalDate naslednjiDatum;
    private boolean aktiven = true;

    public PonavljajociStrosek() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNaziv() { return naziv; }
    public void setNaziv(String naziv) { this.naziv = naziv; }

    public double getZnesek() { return znesek; }
    public void setZnesek(double znesek) { this.znesek = znesek; }

    public String getKategorija() { return kategorija; }
    public void setKategorija(String kategorija) { this.kategorija = kategorija; }

    public String getPogostost() { return pogostost; }
    public void setPogostost(String pogostost) { this.pogostost = pogostost; }

    public LocalDate getNaslednjiDatum() { return naslednjiDatum; }
    public void setNaslednjiDatum(LocalDate naslednjiDatum) { this.naslednjiDatum = naslednjiDatum; }

    public boolean isAktiven() { return aktiven; }
    public void setAktiven(boolean aktiven) { this.aktiven = aktiven; }
}