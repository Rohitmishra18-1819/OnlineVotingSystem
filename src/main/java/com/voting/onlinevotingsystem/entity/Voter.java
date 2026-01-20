package com.voting.onlinevotingsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
@Entity
@Data
public class Voter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;   // 👈 PRIMARY KEY

    @Column(nullable = false, unique = true)
    private String studentId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String phone;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean registered;

    @Column(nullable = false)
    private boolean voted;
}
