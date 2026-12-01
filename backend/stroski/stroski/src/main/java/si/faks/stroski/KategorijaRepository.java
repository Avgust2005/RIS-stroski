package si.faks.stroski;

import org.springframework.data.jpa.repository.JpaRepository;

public interface KategorijaRepository extends JpaRepository<Kategorija, Long> {

    // Ali kategorija s tem imenom že obstaja (ne glede na velike/male črke)
    boolean existsByImeIgnoreCase(String ime);
}
