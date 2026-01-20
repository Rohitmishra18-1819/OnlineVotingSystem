package com.voting.onlinevotingsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
@Entity
@Data
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String candidateName;

    @Column(nullable = false)
    private String party;

    @Column(nullable = false)
    private int totalVotes = 0;
}
