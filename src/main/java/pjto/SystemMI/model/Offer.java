package pjto.SystemMI.model;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "offers")
public class Offer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidate_name", nullable = false)
    private String candidateName;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "approver", nullable = false)
    private String approver;

    @Column(name = "department")
    private String department;

    @Column(name = "notes")
    private String notes;

    @Column(name = "status")
    private String status;
}
