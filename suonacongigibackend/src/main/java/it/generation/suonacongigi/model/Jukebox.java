package it.generation.suonacongigi.model;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "jukeboxes")
@Data 
@NoArgsConstructor
@AllArgsConstructor
public class Jukebox {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long songId;

    private String songName;
    private String songMp3Url;
    private String artistName;

    @Column(name = "song_added_date")
    private LocalDateTime songAddedDate;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user; 
}
