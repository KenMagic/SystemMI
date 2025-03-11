package pjto.SystemMI.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "reset_token")
public class ResetToken {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String token;

    private LocalDateTime expirationDateTime;

    private Long userId;

    public ResetToken(String token,
                      LocalDateTime expirationDateTime,
                      Long userId) {
        this.token = token;
        this.expirationDateTime = expirationDateTime;
        this.userId = userId;
    }
}
