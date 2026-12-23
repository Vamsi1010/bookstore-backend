package store;

import jakarta.persistence.*;

@Entity
public class Account {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false, unique=true, length=32) String username;
    @Column(nullable=false) String passwordHash;
    boolean admin;
}
