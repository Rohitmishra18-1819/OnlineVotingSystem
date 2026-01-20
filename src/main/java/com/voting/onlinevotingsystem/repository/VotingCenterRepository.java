package com.voting.onlinevotingsystem.repository;

import com.voting.onlinevotingsystem.entity.Otp;
import com.voting.onlinevotingsystem.entity.VotingCenter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VotingCenterRepository extends JpaRepository<VotingCenter,Long> {

}
