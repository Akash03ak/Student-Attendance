package com.college.attendance.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.college.attendance.entity.CourseClassEnity;
import com.college.attendance.entity.PromotionEnity;
import com.college.attendance.repository.CourseClassRepo;
import com.college.attendance.repository.PromotionRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PromotionService {

	@Autowired
	private CourseClassRepo crepo;
	@Autowired
	private PromotionRepo prepo;
	//This method called automatically by @EnableScheduling 
	//corn (second,minute,hour,date,month)
	//it runs automatically when assigned value is satisfied.
	@Transactional
	@Scheduled(cron="0 0 0 1 6 *")
	public void promoteStudents() {
		List<CourseClassEnity> classes=crepo.findAll();
		boolean exists = prepo.existsByYear(LocalDate.now());
		if(!exists){
			prepo.deleteAll();
			PromotionEnity promotion = new PromotionEnity();
			promotion.setYear(LocalDate.now());
			prepo.save(promotion);
			for(CourseClassEnity cls: classes) {
				//if class comes over year 3 it deleted
				if(cls.getYear()==3) {
					crepo.deleteById(cls.getId());
				}
				//otherwise class year is updated
				else {
					cls.setYear(cls.getYear()+1);
					crepo.save(cls);
				}
			}
		}
		
	}
	
	public LocalDate year() {
		PromotionEnity e=prepo.findAll().stream().iterator().next();
		return e.getYear();
	}
}
