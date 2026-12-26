package com.college.attendance.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.college.attendance.entity.PromotionEnity;

public interface PromotionRepo extends JpaRepository<PromotionEnity,Long>{

	boolean existsByYear(LocalDate date);
	
	Optional<PromotionEnity> findTopByOrderByYearDesc();
}
