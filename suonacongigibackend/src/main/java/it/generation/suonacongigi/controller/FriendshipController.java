package it.generation.suonacongigi.controller;

import it.generation.suonacongigi.dto.artist.ArtistResponse;
import it.generation.suonacongigi.dto.friend.FriendDTO;
import it.generation.suonacongigi.dto.genre.GenreResponse;
import it.generation.suonacongigi.dto.instrument.InstrumentResponse;
import it.generation.suonacongigi.dto.user.MusicalProfileResponse;
import it.generation.suonacongigi.dto.user.UserResponse;
import it.generation.suonacongigi.model.User;
import it.generation.suonacongigi.repository.user.UserRepository; 
import it.generation.suonacongigi.service.FriendshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/friends")
public class FriendshipController {

    @Autowired
    private FriendshipService friendshipService;

    // --- AGGIUNGI QUESTA RIGA ---
    @Autowired
    private UserRepository userRepository; 

    // 1. INVIA RICHIESTA
   @PostMapping("/request/{receiverUsername}") 
public ResponseEntity<String> sendRequest(
    @AuthenticationPrincipal Object principal, 
    @PathVariable String receiverUsername) { 

        try {
            Long currentUserId;
            if (principal instanceof User) {
                currentUserId = ((User) principal).getId();
            } else {
                String username = (principal instanceof String) ? (String) principal : principal.toString();
                User user = userRepository.findByUsernameIgnoreCase(username)
                    .orElseThrow(() -> new RuntimeException("Mittente non trovato"));
                currentUserId = user.getId();
            }

            // 3. Cerchiamo il destinatario nel DB tramite lo username ricevuto
            User receiver = userRepository.findByUsernameIgnoreCase(receiverUsername)
                .orElseThrow(() -> new RuntimeException("Utente '" + receiverUsername + "' non trovato"));

            // 4. Impediamo di auto-invitarsi (opzionale ma consigliato)
            if (currentUserId.equals(receiver.getId())) {
                return ResponseEntity.status(400).body("Non puoi invitare te stesso nella tua crew!");
            }

            // 5. Passiamo l'ID trovato al servizio (che così rimane invariato)
            friendshipService.sendFriendRequest(currentUserId, receiver.getId());
        
            return ResponseEntity.ok("Richiesta inviata a " + receiverUsername + "!");
    
        } catch (RuntimeException e) {
            // Gestiamo specificamente l'utente non trovato con un 404
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace(); 
            return ResponseEntity.status(500).body("Errore imprevisto: " + e.getMessage());
        }
    }
    
    // 2. LISTA AMICI (Usa il Token per identificarti)
    @GetMapping("/list")
    public ResponseEntity<Set<FriendDTO>> getMyFriends(Authentication authentication) {
        try {
            String username = authentication.getName(); 
            
            User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new RuntimeException("Utente non trovato"));
                
            Set<FriendDTO> friends = friendshipService.getUserFriends(user.getId());
            return ResponseEntity.ok(friends);
        } catch (Exception e) {
            e.printStackTrace(); 
            throw e; 
        }
    }
    @GetMapping("/requests/received")
    public ResponseEntity<List<FriendDTO>> getReceivedRequests(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new RuntimeException("Utente non trovato"));

        return ResponseEntity.ok(friendshipService.getPendingRequests(user.getId()));
    }

    @PutMapping("/accept/{requestId}")
    public ResponseEntity<String> acceptRequest(@PathVariable Long requestId) {
        try {
            friendshipService.acceptFriendRequest(requestId);
            return ResponseEntity.ok("Richiesta accettata con successo! Benvenuto nella Crew. 🎸");
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Errore durante l'accettazione: " + e.getMessage());
        }
    }
    @Transactional(readOnly = true)
    @GetMapping("/search")
    public ResponseEntity<UserResponse> getUserByUsername(@RequestParam String username) {
        return userRepository.findByUsernameIgnoreCase(username)
            .map(user -> {
                MusicalProfileResponse musicalProfileDTO = null;

                if (user.getMusicalProfile() != null) {
                    // 1. Mappatura Strumenti
                    Set<InstrumentResponse> instrumentDTOs = user.getMusicalProfile().getInstruments().stream()
                        .map(instr -> InstrumentResponse.builder()
                            .id(instr.getId())
                            .name(instr.getName())
                            .build())
                        .collect(Collectors.toSet());

                    // 2. Mappatura Generi
                    Set<GenreResponse> genreDTOs = user.getMusicalProfile().getGenres().stream()
                        .map(g -> GenreResponse.builder()
                            .id(g.getId())
                            .name(g.getName())
                            .build())
                        .collect(Collectors.toSet());

                    // 3. Mappatura Artisti/Miti (Risolve l'errore Artist vs ArtistResponse)
                    Set<ArtistResponse> artistDTOs = user.getMusicalProfile().getFavoriteArtists().stream()
                        .map(art -> ArtistResponse.builder()
                            .id(art.getId())
                            .name(art.getName())
                            .build())
                        .collect(Collectors.toSet());

                    musicalProfileDTO = MusicalProfileResponse.builder()
                        .bio(user.getMusicalProfile().getBio())
                        .instruments(instrumentDTOs)
                        .genres(genreDTOs)
                        .favoriteArtists(artistDTOs)
                        .build();
                }

                UserResponse resp = UserResponse.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .role(user.getRole().toString())
                    .profilePictureUrl(user.getProfilePictureUrl())
                    .musicalProfile(musicalProfileDTO)
                    .build();

                return ResponseEntity.ok(resp);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/reject/{requestId}")
    public ResponseEntity<String> rejectFriendRequest(@PathVariable Long requestId) {
        try {
            friendshipService.rejectRequest(requestId);
            return ResponseEntity.ok("Richiesta rifiutata correttamente");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                 .body("Errore nel rifiuto della richiesta: " + e.getMessage());
        }
    }
}