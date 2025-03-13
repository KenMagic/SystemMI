package pjto.SystemMI.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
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
    @Column(nullable = false)
    @Past(message = "Date of Birth must be in the past")
   private LocalDate dateOfBirth;

    @Column(nullable = false)
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone number must be 10-15 digits")
   private String phone;

    private String address;

    private String department;

    @Column(nullable = false)
   private String gender;

    private String note;

    public User(String username, String fullName, Role role, String password) {
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.password = password;
        this.created = LocalDateTime.now();
        this.status = Status.Activate;
    }
}