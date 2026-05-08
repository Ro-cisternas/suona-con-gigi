package it.generation.suonacongigi.repository;
import java.util.List;
import java.util.Optional;
import it.generation.suonacongigi.model.FriendRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {

    // Verifica se esiste una richiesta PENDENTE tra i due utenti (in entrambe le direzioni)
    // Questo evita duplicati se A invita B o se B invita A mentre c'è già una richiesta attiva
    boolean existsBySenderIdAndReceiverIdAndStatus(Long senderId, Long receiverId, String status);

    // Recupera la richiesta specifica per poterla accettare/rifiutare
    Optional<FriendRequest> findBySenderIdAndReceiverId(Long senderId, Long receiverId);

    // Sezione "Richieste Ricevute" (es. status = 'PENDING')
    List<FriendRequest> findByReceiverIdAndStatus(Long receiverId, String status);

    // Sezione "Richieste Inviate" (per mostrare all'utente a chi ha scritto)
    List<FriendRequest> findBySenderIdAndStatus(Long senderId, String status);

    // Utility per trovare una richiesta tramite il suo ID unico
    Optional<FriendRequest> findById(Long id);

    //Cancella una richiesta (es. dopo accettazione o rifiuto)
    void deleteById(Long id);
}