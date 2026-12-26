package com.college.attendance.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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
	private AuditLogService auditLog;

	@Autowired
	private CourseClassRepo crepo;
	@Autowired
	private PromotionRepo prepo;
	//This method called automatically by @EnableSchedulig 
	//corn (second,minute,hour,date,month)
	//it runs automatically when assigned value is satisfied.
	@Transactional
	@Scheduled(cron="0 0 0 1 6 *")
	public boolean promoteStudents() {
		List<CourseClassEnity> classes=crepo.findAll();
		
		LocalDate today = LocalDate.now();
		Optional<PromotionEnity> lastPromotion = prepo.findTopByOrderByYearDesc();
		if(lastPromotion.isPresent()) { //check any date is present
			LocalDate nextDate = lastPromotion.get().getYear();
			if(today.isBefore(nextDate)) {
				return false;
			}	
		}
		
		prepo.deleteAll();
		PromotionEnity promotion = new PromotionEnity();
		promotion.setYear(LocalDate.of(LocalDate.now().getYear()+1, 5, 1));
		prepo.save(promotion);
		auditLog.record("CREATE", "Promotion", promotion.getId(), "year=" + promotion.getYear());
		for(CourseClassEnity cls: classes) {
			
			int maxYear=0;
			
			if(cls.getCourseType()==CourseClassEnity.CourseType.PG) {
				maxYear=2;
			}
			else {
				maxYear=3;
			}
			//if class comes over year that class is delete depend on Course type
			if(cls.getYear()>=maxYear) {
				crepo.deleteById(cls.getId());
				auditLog.record("DELETE", "CourseClass", cls.getId(), "Removed completed class during annual promotion");
			}
			//otherwise class year is updated
			else {
				cls.setYear(cls.getYear()+1);
				crepo.save(cls);
				auditLog.record("UPDATE", "CourseClass", cls.getId(), "Promoted to year=" + cls.getYear());
			}
		}
		
		return true;
		
		
		
	}
	
	public LocalDate year() {
		PromotionEnity e=prepo.findAll().stream().iterator().next();
		return e.getYear();
	}
}
