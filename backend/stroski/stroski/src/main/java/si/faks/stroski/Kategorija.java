package si.faks.stroski;

import jakarta.persistence.*;

@Entity
@Table(name = "kategorije")
public class Kategorija {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Ime je obvezno, edinstveno in dolgo največ 30 znakov
    @Column(nullable = false, unique = true, length = 30)
    private String ime;

    public Kategorija() {}

    public Kategorija(String ime) {
        this.ime = ime;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIme() { return ime; }
    public void setIme(String ime) { this.ime = ime; }
}
