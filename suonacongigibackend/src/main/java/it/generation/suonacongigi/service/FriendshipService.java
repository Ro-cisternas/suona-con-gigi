package it.generation.suonacongigi.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import it.generation.suonacongigi.model.User;
import it.generation.suonacongigi.repository.user.UserRepository;
import it.generation.suonacongigi.dto.friend.FriendDTO;
import org.springframework.transaction.annotation.Transactional;
import it.generation.suonacongigi.model.FriendRequest;
import it.generation.suonacongigi.repository.FriendRequestRepository;

@Service
public class FriendshipService {

    @Autowired
    private FriendRequestRepository requestRepository;
    @Autowired
    private UserRepository userRepository;

    @Transactional
public void acceptFriendRequest(Long requestId) {
    // 1. Recupera la richiesta
    FriendRequest request = requestRepository.findById(requestId)
        .orElseThrow(() -> new RuntimeException("Richiesta non trovata con ID: " + requestId));

    // 2. Aggiorna lo stato
    request.setStatus("ACCEPTED");
    requestRepository.save(request);

    // 3. Recupera gli utenti in modo esplicito (per evitare sessioni Hibernate chiuse)
    User sender = userRepository.findById(request.getSender().getId())
        .orElseThrow(() -> new RuntimeException("Mittente non trovato"));
    User receiver = userRepository.findById(request.getReceiver().getId())
        .orElseThrow(() -> new RuntimeException("Destinatario non trovato"));

    // 4. Fondamentale: Inizializza le liste se sono null nel database
    if (sender.getFriends() == null) sender.setFriends(new HashSet<>());
    if (receiver.getFriends() == null) receiver.setFriends(new HashSet<>());

    // 5. Crea il legame bilaterale
    sender.getFriends().add(receiver);
    receiver.getFriends().add(sender);

    // 6. Salva entrambi gli utenti (aggiorna la tabella di join ManyToMany)
    userRepository.save(sender);
    userRepository.save(receiver);
}
    @Transactional
    public void sendFriendRequest(Long senderId, Long receiverId) {
        if (senderId.equals(receiverId)) {
            throw new RuntimeException("Non puoi inviare una richiesta a te stesso.");
        }

        // 1. Verifica se sono GIÀ AMICI (controllando la relazione nel modello User)
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Mittente non trovato"));
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("Destinatario non trovato"));

        if (sender.getFriends().contains(receiver)) {
            throw new RuntimeException("Siete già nella stessa Crew! 🤝");
        }

        // 2. Verifica se esiste una richiesta PENDENTE (in qualsiasi direzione)
        // Usiamo il metodo con lo status 'PENDING'
        boolean pending = requestRepository.existsBySenderIdAndReceiverIdAndStatus(senderId, receiverId, "PENDING") || 
                        requestRepository.existsBySenderIdAndReceiverIdAndStatus(receiverId, senderId, "PENDING");
    
        if (pending) {
            throw new RuntimeException("C'è già una richiesta in attesa di risposta.");
        }

        // 3. Crea e salva la richiesta
        FriendRequest request = new FriendRequest();
        request.setSender(sender);
        request.setReceiver(receiver);
        request.setStatus("PENDING");

        requestRepository.save(request);
    }
    // 3. LISTA AMICI
    @Transactional(readOnly = true) 
    public Set<FriendDTO> getUserFriends(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Utente non trovato"));

        Set<FriendDTO> friendsDto = new HashSet<>();
    
        for (User f : user.getFriends()) {
            friendsDto.add(new FriendDTO(f.getId(), f.getUsername()));
            }
    
        return friendsDto; // Qui il compilatore è certo che non sia null
    }
    @Transactional(readOnly = true)
    public List<FriendDTO> getPendingRequests(Long userId) {
        // Recupera le richieste dove l'utente loggato è il destinatario (Receiver)
        List<FriendRequest> requests = requestRepository.findByReceiverIdAndStatus(userId, "PENDING");
    
        return requests.stream()
            .map(req -> new FriendDTO(
                req.getId(), // ID della richiesta (serve per poter cliccare "Accetta")
                req.getSender().getUsername() // Nome di chi ha inviato l'invito
            ))
            .toList();
    }

    @Transactional
    public void rejectRequest(Long requestId) {
    // 1. Controlliamo se NON esiste per lanciare l'errore
        if (!requestRepository.existsById(requestId)) {
            throw new RuntimeException("Richiesta non trovata");
        }
    
    // 2. Se arriviamo qui, la richiesta esiste e possiamo cancellarla
        requestRepository.deleteById(requestId);
    }
}