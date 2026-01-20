package com.voting.onlinevotingsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
@Entity
@Data
public class VotingCenter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;
}
