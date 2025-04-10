package pjto.SystemMI.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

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

    @Nationalized
    @Column(nullable = false)
    private String fullName;
    @Column( unique = true)

    private String email;

    private LocalDateTime created;

    @Enumerated(EnumType.STRING)
    private Status status;

    private LocalDate dateOfBirth;
    @Column( unique = true)

    private String phone;

    private String address;

    private String department;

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
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private UserImage userImage;

    public User(String username, Role role, String fullName, String email, LocalDateTime created, Status status, LocalDate dateOfBirth, String phone, String address, String department, String gender, String note) {
        this.username = username;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.created = created;
        this.status = status;
        this.dateOfBirth = dateOfBirth;
        this.phone = phone;
        this.address = address;
        this.department = department;
        this.gender = gender;
        this.note = note;
    }
}