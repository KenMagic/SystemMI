package pjto.SystemMI.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
@ToString
@Entity
@Getter
@Setter
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String fullName;

    private String email;

    private LocalDateTime created;

   @Enumerated(EnumType.STRING)
    private Status status;

   private LocalDate dateOfBirth;

   private String phone;

   private String address;

   private String department;

   private String gender;

   private String note;
    public User(String username, String email, String fullName, Role role, String password) {
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.password = password;
        this.created = LocalDateTime.now();
        this.status = Status.Activate;
    }
}