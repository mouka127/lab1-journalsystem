package se.kth.journal.user.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "practitioners")
@NoArgsConstructor
@AllArgsConstructor
public class Practitioner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String title;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;
}
