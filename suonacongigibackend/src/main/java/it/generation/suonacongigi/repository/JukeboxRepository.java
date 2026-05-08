package it.generation.suonacongigi.repository;

import org.springframework.stereotype.Repository;
import it.generation.suonacongigi.model.Jukebox;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


@Repository
public interface JukeboxRepository extends JpaRepository<Jukebox, Long> {

    // Metodi di ricerca personalizzati
    public List<Jukebox> findBySongName(String songName);
    public List<Jukebox> findByArtistName(String artistName);

    // Metodo per eliminare una canzone specifica
    @Transactional
    public void deleteBySongId(Long songId);
}
