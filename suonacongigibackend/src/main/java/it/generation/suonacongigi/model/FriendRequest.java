package it.generation.suonacongigi.model;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "friend_requests")
@Data // <--- FONDAMENTALE: genera automaticamente getStatus() e setStatus()
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FriendRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @ManyToOne
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    @Column(nullable = false)
    private String status; // Sarà "PENDING", "ACCEPTED" o "REJECTED"
}