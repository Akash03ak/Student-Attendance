package com.college.attendance.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.Objects;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.college.attendance.entity.AttendanceEntity;
import com.college.attendance.entity.StudentEntity;
import com.college.attendance.repository.AttendanceRepo;


@Service
public class AttendanceService {
	
	
	private final AttendanceRepo ar;
	private final StudentService ss;
	private final AuditLogService auditLog;
	private final com.college.attendance.repository.UserRepo userRepo;

	public AttendanceService(AttendanceRepo ar, StudentService ss, AuditLogService auditLog, com.college.attendance.repository.UserRepo userRepo) {
		this.ar = ar;
		this.ss = ss;
		this.auditLog = auditLog;
		this.userRepo = userRepo;
	}

	@Transactional
	public void saveAttendance(Long classId, int hour,LocalDate date, List<Long> presentId) {
		
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		
		if(auth == null || !auth.isAuthenticated()) {
			throw new RuntimeException("Authentication failed!");
		}
		
		if(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")
				|| a.getAuthority().equals("ROLE_STAFF"))) {
		
		
			List<StudentEntity> stu = ss.getAll(classId);
			date = Objects.requireNonNullElseGet(date, LocalDate::now);
			final LocalDate attendanceDate = date;
			Set<Long> presentIds = presentId == null ? Set.of() : Set.copyOf(presentId);
			if (stu.isEmpty()) throw new IllegalArgumentException("No students found for the selected class.");
			if (stu.stream().anyMatch(s -> ar.existsByHourAndDateAndStudentId(hour, attendanceDate, s.getId()))) {
				throw new IllegalArgumentException("Attendance for this class, date, and hour has already been submitted.");
			}
			
			for(StudentEntity s: stu) {
				
				AttendanceEntity attendance=new AttendanceEntity();
				
				attendance.setDate(date);
				attendance.setHour(hour);
				attendance.setStudent(s);
				attendance.setStatus(presentIds.contains(s.getId()));
				
				ar.save(attendance);
			}
			auditLog.record("CREATE", "Attendance", "class=" + classId + ",date=" + date + ",hour=" + hour,
					"students=" + stu.size() + ",present=" + presentIds.size());
		}
		else {
			throw new RuntimeException("Authentication failed!");
		}
	}
	
	
	//Get Monthly report
	public List<Object[]> getMonthlyReport(Long studentId){
		return ar.getMonthlyReport(studentId,LocalDate.now().getYear());
	}


	//reset Attendance
	public void deleteById(Long classId) {
		if(classId == null) {
			throw new RuntimeException("Please Select the class!");
		}
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || auth.getAuthorities().stream()
				.noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_STAFF"))) {
			throw new RuntimeException("Authentication failed!");
		}
		if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_STAFF"))) {
			var staff = userRepo.findByUsername(auth.getName());
			if (staff == null || !classId.equals(staff.getClassId())) {
				throw new RuntimeException("You can reset attendance only for your assigned class.");
			}
		}
		ar.deleteAllAttendanceByClassId(classId);
		auditLog.record("DELETE", "Attendance", "class=" + classId, "Reset class attendance records");
	}

}
