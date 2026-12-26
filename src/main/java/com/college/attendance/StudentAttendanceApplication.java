package com.college.attendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling//For automatically run the scheduled task
public class StudentAttendanceApplication {

	public static void main(String[] args) {
        SpringApplication.run(StudentAttendanceApplication.class, args);
	}

}
