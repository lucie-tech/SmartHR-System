package Smart_HR.Employee.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "departments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @OneToOne
    @JoinColumn(name = "manager_id")
    private User manager;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @OneToMany(mappedBy = "department")
    private List<User> employees;
}
